package com.skd.equivalentlegacy.gameObjs.block_entities;

import java.util.UUID;
import com.skd.equivalentlegacy.api.ItemInfo;
import com.skd.equivalentlegacy.api.capabilities.IKnowledgeProvider;
import com.skd.equivalentlegacy.api.capabilities.PECapabilities;
import com.skd.equivalentlegacy.api.capabilities.block_entity.IEmcStorage.EmcAction;
import com.skd.equivalentlegacy.api.event.PlayerAttemptLearnEvent;
import com.skd.equivalentlegacy.api.proxy.IEMCProxy;
import com.skd.equivalentlegacy.gameObjs.EnumEntropySinkTier;
import com.skd.equivalentlegacy.gameObjs.container.EntropySinkContainer;
import com.skd.equivalentlegacy.gameObjs.container.slots.SlotPredicates;
import com.skd.equivalentlegacy.gameObjs.registration.impl.BlockEntityTypeRegistryObject;
import com.skd.equivalentlegacy.gameObjs.registries.PEBlockEntityTypes;
import com.skd.equivalentlegacy.utils.BalanceHelper;
import com.skd.equivalentlegacy.utils.LegacyItemHandlerResourceHandler;
import com.skd.equivalentlegacy.utils.WorldHelper;
import com.skd.equivalentlegacy.utils.text.PELang;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Burns hopper/pipe-fed items into EMC with soft diminishing returns.
 *
 * <p>Efficiency formula (sliding ~1s window of granted EMC):
 * <pre>
 *   rateEmcPerSec = emcGrantedInLast20Ticks
 *   floor = balance.entropySinks.efficiencyFloor (0.25 when the balance system is disabled)
 *   if rate &lt;= 1000: efficiency = 1.0
 *   else: efficiency = max(floor, 1.0 - (1.0 - floor) * (rate - 1000) / 9000)
 *   // → 100% below 1k EMC/s, linearly down to floor at 10k EMC/s
 *   granted = floor(itemSellEmc * countBurned * efficiency * balance.emc.generationMultiplier)
 * </pre>
 */
public class EntropySinkBlockEntity extends EmcBlockEntity implements MenuProvider {

	public static final int INVENTORY_SIZE = 9;

	/** Full efficiency while sustained burn stays at or below this EMC/s. */
	public static final long FULL_EFFICIENCY_THRESHOLD_EMC_S = 1_000;
	/** Rate (EMC/s) at which efficiency reaches {@link #MIN_EFFICIENCY}. */
	public static final long MIN_EFFICIENCY_RATE_EMC_S = 10_000;
	public static final double MIN_EFFICIENCY = 0.25;
	private static final int RATE_WINDOW_TICKS = 20;

	public static final ICapabilityProvider<EntropySinkBlockEntity, @Nullable Direction, ResourceHandler<ItemResource>> INVENTORY_PROVIDER =
			(sink, side) -> LegacyItemHandlerResourceHandler.of(sink.automationInventory);

	private final EnumEntropySinkTier tier;
	private final ItemStackHandler inventory = new StackHandler(INVENTORY_SIZE) {
		@NotNull
		@Override
		public ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
			if (canBurn(stack)) {
				return super.insertItem(slot, stack, simulate);
			}
			if (!SlotPredicates.HAS_EMC.test(stack)) {
				return forwardToHopperBelow(stack, simulate);
			}
			return stack;
		}
	};
	private final IItemHandler automationInventory = new WrappedItemHandler(inventory, WrappedItemHandler.WriteMode.IN);

	private ItemStack forwardToHopperBelow(ItemStack stack, boolean simulate) {
		if (level == null || stack.isEmpty()) {
			return stack;
		}
		BlockPos belowPos = worldPosition.below();
		BlockState belowState = level.getBlockState(belowPos);
		if (!belowState.is(Blocks.HOPPER) || !(level.getBlockEntity(belowPos) instanceof HopperBlockEntity hopper)) {
			return stack;
		}
		//Insert straight into the vanilla hopper container: this can run inside a NeoForge transfer transaction
		// (hopper -> sink), so opening another root transaction through the item capability would crash.
		ItemStack remaining = stack.copy();
		for (int i = 0; i < hopper.getContainerSize() && !remaining.isEmpty(); i++) {
			if (!hopper.canPlaceItem(i, remaining)) {
				continue;
			}
			ItemStack current = hopper.getItem(i);
			int limit = Math.min(hopper.getMaxStackSize(), remaining.getMaxStackSize());
			if (current.isEmpty()) {
				int moved = Math.min(limit, remaining.getCount());
				if (!simulate) {
					hopper.setItem(i, remaining.copyWithCount(moved));
				}
				remaining.shrink(moved);
			} else if (ItemStack.isSameItemSameComponents(current, remaining) && current.getCount() < limit) {
				int moved = Math.min(limit - current.getCount(), remaining.getCount());
				if (!simulate) {
					current.grow(moved);
					hopper.setChanged();
				}
				remaining.shrink(moved);
			}
		}
		return remaining;
	}

	@Nullable
	private UUID owner;
	private int tickCounter;
	/** Ring buffer of EMC granted per tick over the last {@link #RATE_WINDOW_TICKS} ticks. */
	private final long[] recentGranted = new long[RATE_WINDOW_TICKS];
	private int recentIndex;
	private long recentSum;
	/** Fractional EMC that has not been granted yet because of {@code balance.emc.generationMultiplier}. */
	private double unprocessedGeneration;

	public EntropySinkBlockEntity(BlockPos pos, BlockState state) {
		this(PEBlockEntityTypes.ENTROPY_SINK, pos, state, EnumEntropySinkTier.BASIC);
	}

	protected EntropySinkBlockEntity(BlockEntityTypeRegistryObject<? extends EntropySinkBlockEntity> type, BlockPos pos,
			BlockState state, EnumEntropySinkTier tier) {
		super(type, pos, state, tier.getStorage());
		this.tier = tier;
	}

	public EnumEntropySinkTier getTier() {
		return tier;
	}

	public ItemStackHandler getInventory() {
		return inventory;
	}

	public long getRecentBurnRate() {
		return recentSum;
	}

	public void setOwner(@Nullable UUID owner) {
		this.owner = owner;
		setChanged();
	}

	@Override
	public void preRemoveSideEffects(@NotNull BlockPos pos, @NotNull BlockState state) {
		//Called while the block entity is still valid, unlike Block#onBlockStateChange which by the time it
		// fires has already had this block entity removed from the level by LevelChunk#setBlockState, so a
		// drop attempted from there always finds an empty/missing block entity and silently loses the contents.
		super.preRemoveSideEffects(pos, state);
		if (level != null) {
			WorldHelper.dropInventory(inventory, level, pos);
		}
	}

	@Nullable
	public UUID getOwner() {
		return owner;
	}

	@Override
	protected boolean canAcceptEmc() {
		return false;
	}

	@Override
	protected boolean canProvideEmc() {
		return true;
	}

	@Override
	protected boolean emcAffectsComparators() {
		return true;
	}

	public static void tickServer(Level level, BlockPos pos, BlockState state, EntropySinkBlockEntity sink) {
		sink.advanceRateWindow();
		if (!BalanceHelper.emcEnabled()) {
			//EMC economy disabled: stop burning items for EMC and stop sending it (inventory is kept)
			sink.updateComparators(level, pos);
			return;
		}
		sink.tickCounter++;
		if (sink.tickCounter >= sink.tier.getBurnIntervalTicks()) {
			sink.tickCounter = 0;
			sink.burnItems(level);
		}
		long stored = sink.getStoredEmc();
		if (stored > 0) {
			sink.sendToAllAcceptors(level, pos, stored);
		}
		sink.updateComparators(level, pos);
	}

	private void advanceRateWindow() {
		recentIndex = (recentIndex + 1) % RATE_WINDOW_TICKS;
		recentSum -= recentGranted[recentIndex];
		recentGranted[recentIndex] = 0;
	}

	private void recordGranted(long amount) {
		recentGranted[recentIndex] += amount;
		recentSum += amount;
	}

	/**
	 * Soft diminishing returns — see class javadoc for the formula.
	 *
	 * <p>The curve's lower bound (historically the hardcoded {@link #MIN_EFFICIENCY}) is now fed by
	 * {@code balance.entropySinks.efficiencyFloor}. When the balance system is disabled the accessor
	 * returns 0.0, so we explicitly fall back to the historical 0.25 to preserve the pre-balance
	 * behaviour exactly.
	 */
	private double currentEfficiency() {
		double floor = BalanceHelper.enabled() ? BalanceHelper.entropySinkEfficiencyFloor() : MIN_EFFICIENCY;
		// recentSum is EMC granted in the last ~20 ticks ≈ EMC/s
		long rate = recentSum;
		if (rate <= FULL_EFFICIENCY_THRESHOLD_EMC_S) {
			return 1.0;
		}
		double span = MIN_EFFICIENCY_RATE_EMC_S - FULL_EFFICIENCY_THRESHOLD_EMC_S;
		double t = (rate - FULL_EFFICIENCY_THRESHOLD_EMC_S) / span;
		return Math.max(floor, 1.0 - (1.0 - floor) * Math.min(1.0, t));
	}

	private void burnItems(Level level) {
		int remaining = tier.getMaxItemsPerBurn();
		double efficiency = currentEfficiency();
		ServerPlayer ownerPlayer = null;
		if (owner != null && level.getServer() != null) {
			ownerPlayer = level.getServer().getPlayerList().getPlayer(owner);
		}

		for (int slot = 0; slot < inventory.getSlots() && remaining > 0; slot++) {
			ItemStack stack = inventory.getStackInSlot(slot);
			if (!canBurn(stack)) {
				continue;
			}
			long sell = IEMCProxy.INSTANCE.getSellValue(stack);
			if (sell <= 0) {
				continue;
			}
			int toBurn = Math.min(remaining, stack.getCount());
			long raw;
			try {
				raw = Math.multiplyExact(sell, toBurn);
			} catch (ArithmeticException overflow) {
				raw = Long.MAX_VALUE;
			}
			//Apply balance.emc.generationMultiplier and carry the fractional remainder over to the next burn
			double produced = raw * efficiency * BalanceHelper.emcGenerationMultiplier() + unprocessedGeneration;
			long granted;
			if (produced >= (double) Long.MAX_VALUE) {
				granted = Long.MAX_VALUE;
				unprocessedGeneration = 0;
			} else {
				granted = Math.max(0L, (long) Math.floor(produced));
				unprocessedGeneration = produced - granted;
			}
			if (granted > 0) {
				long inserted = forceInsertEmc(granted, EmcAction.EXECUTE);
				recordGranted(inserted);
			}
			if (ownerPlayer != null) {
				tryLearn(ownerPlayer, stack);
			}
			inventory.extractItem(slot, toBurn, false);
			remaining -= toBurn;
		}
	}

	private static void tryLearn(ServerPlayer player, ItemStack stack) {
		IKnowledgeProvider knowledge = player.getCapability(PECapabilities.KNOWLEDGE_CAPABILITY);
		if (knowledge == null) {
			return;
		}
		ItemInfo info = ItemInfo.fromStack(stack);
		ItemInfo cleaned = IEMCProxy.INSTANCE.getPersistentInfo(info);
		if (!knowledge.hasKnowledge(cleaned)
				&& !NeoForge.EVENT_BUS.post(new PlayerAttemptLearnEvent(player, info, cleaned)).isCanceled()) {
			if (knowledge.addKnowledge(cleaned)) {
				knowledge.syncKnowledgeChange(player, cleaned, true);
			}
		}
	}

	public static boolean canBurn(ItemStack stack) {
		if (stack.isEmpty() || !SlotPredicates.HAS_EMC.test(stack)) {
			return false;
		}
		if (stack.get(DataComponents.CUSTOM_NAME) != null) {
			return false;
		}
		ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
		if ((contents != null && !contents.equals(ItemContainerContents.EMPTY)) || stack.get(DataComponents.CONTAINER_LOOT) != null) {
			return false;
		}
		if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) {
			return false;
		}
		return IEMCProxy.INSTANCE.getSellValue(stack) > 0;
	}

	@Override
	public void loadAdditional(@NotNull ValueInput input) {
		super.loadAdditional(input);
		inventory.deserialize(input.childOrEmpty("inventory"));
		owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
		tickCounter = input.getIntOr("tick_counter", 0);
		unprocessedGeneration = input.getDoubleOr("unprocessed_generation", 0);
	}

	@Override
	protected void saveAdditional(@NotNull ValueOutput output) {
		super.saveAdditional(output);
		inventory.serialize(output.child("inventory"));
		if (owner != null) {
			output.store("owner", UUIDUtil.CODEC, owner);
		}
		output.putInt("tick_counter", tickCounter);
		output.putDouble("unprocessed_generation", unprocessedGeneration);
	}

	@NotNull
	@Override
	public AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInventory, @NotNull Player player) {
		return new EntropySinkContainer(windowId, playerInventory, this);
	}

	@NotNull
	@Override
	public Component getDisplayName() {
		return switch (tier) {
			case BASIC -> PELang.GUI_ENTROPY_SINK.translate();
			case DARK -> PELang.GUI_ENTROPY_SINK_DARK.translate();
			case RED -> PELang.GUI_ENTROPY_SINK_RED.translate();
		};
	}
}
