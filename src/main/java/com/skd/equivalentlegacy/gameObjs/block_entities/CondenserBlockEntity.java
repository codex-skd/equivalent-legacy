package com.skd.equivalentlegacy.gameObjs.block_entities;

import com.skd.equivalentlegacy.api.ItemInfo;
import com.skd.equivalentlegacy.api.event.PlayerAttemptCondenserSetEvent;
import com.skd.equivalentlegacy.api.proxy.IEMCProxy;
import com.skd.equivalentlegacy.emc.EMCMappingHandler;
import com.skd.equivalentlegacy.gameObjs.container.CondenserContainer;
import com.skd.equivalentlegacy.gameObjs.container.slots.SlotPredicates;
import com.skd.equivalentlegacy.gameObjs.registration.impl.BlockEntityTypeRegistryObject;
import com.skd.equivalentlegacy.gameObjs.registries.PEBlockEntityTypes;
import com.skd.equivalentlegacy.gameObjs.registries.PEBlocks;
import com.skd.equivalentlegacy.utils.BalanceHelper;
import com.skd.equivalentlegacy.utils.WorldHelper;
import com.skd.equivalentlegacy.utils.text.TextComponentUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import com.skd.equivalentlegacy.utils.LegacyItemHandlerResourceHandler;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CondenserBlockEntity extends EmcChestBlockEntity {

	public static final ICapabilityProvider<CondenserBlockEntity, @Nullable Direction, ResourceHandler<ItemResource>> INVENTORY_PROVIDER = (condenser, side) -> LegacyItemHandlerResourceHandler.of(condenser.automationInventory);

	protected final ItemStacksResourceHandler inputInventory = createInput();
	private final ItemStacksResourceHandler outputInventory = createOutput();
	@Nullable
	private ItemInfo lockInfo;
	private boolean isAcceptingEmc;
	public long displayEmc;
	public long requiredEmc;
	//Start at one less than actual just to ensure we run initially after loading
	private int loadIndex = EMCMappingHandler.getLoadIndex() - 1;
	private final ResourceHandler<ItemResource> automationInventory;

	public CondenserBlockEntity(BlockPos pos, BlockState state) {
		this(PEBlockEntityTypes.CONDENSER, pos, state);
	}

	protected CondenserBlockEntity(BlockEntityTypeRegistryObject<? extends CondenserBlockEntity> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		this.automationInventory = createAutomationInventory();
	}

	@Override
	protected boolean canAcceptEmc() {
		return isAcceptingEmc;
	}

	@Override
	protected boolean canProvideEmc() {
		return false;
	}

	@Nullable
	public final ItemInfo getLockInfo() {
		if (requiredEmc == 0) {
			if (level == null || !level.isClientSide()) {
				//If the lock doesn't have EMC don't tell the client it is there
				return null;
			}
		}
		return lockInfo;
	}

	public ItemStacksResourceHandler getInput() {
		return inputInventory;
	}

	public ItemStacksResourceHandler getOutput() {
		return outputInventory;
	}

	protected ItemStacksResourceHandler createInput() {
		return new StackHandler(91);
	}

	protected ItemStacksResourceHandler createOutput() {
		return inputInventory;
	}

	@Override
	public void preRemoveSideEffects(@NotNull BlockPos pos, @NotNull BlockState state) {
		//Called while the block entity is still valid, unlike Block#onBlockStateChange which by the time it
		// fires has already had this block entity removed from the level by LevelChunk#setBlockState, so a
		// drop attempted from there always finds an empty/missing block entity and silently loses the contents.
		super.preRemoveSideEffects(pos, state);
		if (level != null) {
			WorldHelper.dropInventory(inputInventory, level, pos);
			//MK1 uses the same handler instance for input and output (see createOutput()); only drop it once
			if (outputInventory != inputInventory) {
				WorldHelper.dropInventory(outputInventory, level, pos);
			}
		}
	}

	@NotNull
	protected ResourceHandler<ItemResource> createAutomationInventory() {
		return new WrappedItemHandler(inputInventory, WrappedItemHandler.WriteMode.IN_OUT) {
			@Override
			public int insert(int index, ItemResource resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
				ItemStack stack = resource.toStack(amount);
				return SlotPredicates.HAS_EMC.test(stack) && !isStackEqualToLock(stack) ? super.insert(index, resource, amount, transaction) : 0;
			}

			@Override
			public int extract(int index, ItemResource resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
				return isStackEqualToLock(getResource(index).toStack(getAmountAsInt(index))) ? super.extract(index, resource, amount, transaction) : 0;
			}
		};
	}

	public static void tickServer(Level level, BlockPos pos, BlockState state, CondenserBlockEntity condenser) {
		condenser.checkLockAndUpdate(false);
		condenser.displayEmc = condenser.getStoredEmc();
		if (BalanceHelper.emcEnabled() && condenser.getLockInfo() != null) {
			condenser.condense();
		}
		condenser.updateComparators(level, pos);
	}

	private void checkLockAndUpdate(boolean force) {
		if (!force && loadIndex == EMCMappingHandler.getLoadIndex()) {
			//Only update if we are forcing it or are on a different load index
			return;
		}
		loadIndex = EMCMappingHandler.getLoadIndex();
		if (lockInfo != null) {
			long lockEmc = IEMCProxy.INSTANCE.getValue(lockInfo);
			if (lockEmc > 0) {
				//Condensers may require more than the target's EMC value (balance.emc.condenserCostMultiplier)
				long required = (long) (lockEmc * BalanceHelper.condenserCostMultiplier());
				if (required < 0) {
					required = Long.MAX_VALUE;
				}
				if (requiredEmc != required) {
					requiredEmc = required;
					this.isAcceptingEmc = true;
				}
				return;
			}
			//Don't reset the lockInfo just because it has no EMC, as if a reload makes it have EMC again
			// then we want to allow it to happen again
		}
		displayEmc = 0;
		requiredEmc = 0;
		this.isAcceptingEmc = false;
	}

	protected void condense() {
		for (int i = 0, slots = inputInventory.size(); i < slots; i++) {
			ItemStack stack = ItemUtil.getStack(inputInventory, i);
			if (!stack.isEmpty() && !isStackEqualToLock(stack)) {
				ItemResource resource = inputInventory.getResource(i);
				try (Transaction tx = Transaction.openRoot()) {
					inputInventory.extract(i, resource, 1, tx);
					tx.commit();
				}
				forceInsertEmc(IEMCProxy.INSTANCE.getSellValue(stack), EmcAction.EXECUTE);
				break;
			}
		}
		if (this.getStoredEmc() >= requiredEmc && this.hasSpace()) {
			forceExtractEmc(requiredEmc, EmcAction.EXECUTE);
			pushStack();
		}
	}

	protected final void pushStack() {
		ItemInfo lockInfo = getLockInfo();
		if (lockInfo != null) {
			ItemUtil.insertItemReturnRemaining(outputInventory, lockInfo.createStack(), false, null);
		}
	}

	protected boolean hasSpace() {
		for (int i = 0, slots = outputInventory.size(); i < slots; i++) {
			ItemStack stack = ItemUtil.getStack(outputInventory, i);
			if (stack.isEmpty() || (isStackEqualToLock(stack) && stack.getCount() < stack.getMaxStackSize())) {
				return true;
			}
		}
		return false;
	}

	public boolean isStackEqualToLock(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		ItemInfo lockInfo = getLockInfo();
		if (lockInfo == null) {
			return false;
		}
		//Compare our lock to the persistent item that the stack would have
		return lockInfo.equals(IEMCProxy.INSTANCE.getPersistentInfo(ItemInfo.fromStack(stack)));
	}

	public void setLockInfoFromPacket(@Nullable ItemInfo lockInfo) {
		this.lockInfo = lockInfo;
	}

	public boolean attemptCondenserSet(Player player) {
		return level != null && attemptCondenserSet(level, worldPosition, player);
	}

	private boolean attemptCondenserSet(@NotNull Level level, @NotNull BlockPos pos, Player player) {
		if (level.isClientSide()) {
			return false;
		}
		if (getLockInfo() == null) {
			ItemStack stack = player.containerMenu.getCarried();
			if (!stack.isEmpty()) {
				ItemInfo sourceInfo = ItemInfo.fromStack(stack);
				ItemInfo reducedInfo = IEMCProxy.INSTANCE.getPersistentInfo(sourceInfo);
				if (!NeoForge.EVENT_BUS.post(new PlayerAttemptCondenserSetEvent(player, sourceInfo, reducedInfo)).isCanceled()) {
					lockInfo = reducedInfo;
					checkLockAndUpdate(true);
					markDirty(level, pos, false);
					return true;
				}
				return false;
			}
			//If the lock item is actually null and the player didn't carry anything don't do anything
			// otherwise just fall through as we need to update it to actually being empty
			if (lockInfo == null) {
				return false;
			}
		}
		lockInfo = null;
		checkLockAndUpdate(true);
		markDirty(level, pos, false);
		return true;
	}

	@Override
	public void loadAdditional(@NotNull ValueInput input) {
		super.loadAdditional(input);
		inputInventory.deserialize(input.childOrEmpty("input"));
		lockInfo = input.read("lock", ItemInfo.CODEC).orElse(null);
	}

	@Override
	protected void saveAdditional(@NotNull ValueOutput output) {
		super.saveAdditional(output);
		inputInventory.serialize(output.child("input"));
		if (lockInfo != null) {
			output.store("lock", ItemInfo.CODEC, lockInfo);
		}
	}

	@Override
	public AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInventory, @NotNull Player playerIn) {
		return new CondenserContainer(windowId, playerInventory, this);
	}

	@NotNull
	@Override
	public Component getDisplayName() {
		return TextComponentUtil.build(PEBlocks.CONDENSER);
	}
}