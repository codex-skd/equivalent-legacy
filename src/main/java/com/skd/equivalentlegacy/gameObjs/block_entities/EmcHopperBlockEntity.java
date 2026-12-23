package com.skd.equivalentlegacy.gameObjs.block_entities;

import java.util.function.BooleanSupplier;
import com.skd.equivalentlegacy.gameObjs.blocks.EmcHopperBlock;
import com.skd.equivalentlegacy.gameObjs.container.slots.SlotPredicates;
import com.skd.equivalentlegacy.gameObjs.registries.PEBlockEntityTypes;
import com.skd.equivalentlegacy.utils.LegacyItemHandlerResourceHandler;
import com.skd.equivalentlegacy.utils.WorldHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ContainerOrHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

/**
 * A vanilla hopper which only accepts items that have an EMC value.
 *
 * <p>The filtering happens in {@link #canPlaceItem(int, ItemStack)}, which vanilla consults on every insertion path
 * (container above, item entities, other hoppers and droppers), and in {@link HopperInventory#isValid(int, ItemResource)},
 * which is the equivalent check for the item capability exposed to pipes and other automation.
 */
public class EmcHopperBlockEntity extends RandomizableContainerBlockEntity implements Hopper {

	public static final int MOVE_ITEM_SPEED = 8;
	public static final int HOPPER_CONTAINER_SIZE = 5;
	private static final int NO_COOLDOWN_TIME = -1;
	private static final Component DEFAULT_NAME = Component.translatable("block.equivalent_legacy.emc_hopper");

	public static final ICapabilityProvider<EmcHopperBlockEntity, @Nullable Direction, ResourceHandler<ItemResource>> INVENTORY_PROVIDER =
			(hopper, side) -> LegacyItemHandlerResourceHandler.of(hopper.inventory);

	private final HopperInventory inventory = new HopperInventory();
	private int cooldownTime = NO_COOLDOWN_TIME;
	private long tickedGameTime;
	private Direction facing;

	public EmcHopperBlockEntity(BlockPos pos, BlockState state) {
		super(PEBlockEntityTypes.EMC_HOPPER.get(), pos, state);
		this.facing = state.getValue(EmcHopperBlock.FACING);
	}

	/**
	 * The hopper's contents, backed by the 26.3 transfer API so that insertions done through the item capability are
	 * properly transactional and can be rolled back.
	 */
	private final class HopperInventory extends ItemStacksResourceHandler {

		HopperInventory() {
			super(HOPPER_CONTAINER_SIZE);
		}

		NonNullList<ItemStack> items() {
			return stacks;
		}

		void items(NonNullList<ItemStack> items) {
			setStacks(items);
		}

		@Override
		public boolean isValid(int index, ItemResource resource) {
			//Only items with an EMC value are allowed in the hopper
			return !resource.isEmpty() && SlotPredicates.HAS_EMC.test(resource.toStack(1)) && super.isValid(index, resource);
		}

		@Override
		protected void onContentsChanged(int index, ItemStack previousContents) {
			EmcHopperBlockEntity.this.setChanged();
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.inventory.items(NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY));
		if (!this.tryLoadLootTable(input)) {
			ContainerHelper.loadAllItems(input, this.inventory.items());
		}
		this.cooldownTime = input.getIntOr("TransferCooldown", NO_COOLDOWN_TIME);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		if (!this.trySaveLootTable(output)) {
			ContainerHelper.saveAllItems(output, this.inventory.items());
		}
		output.putInt("TransferCooldown", this.cooldownTime);
	}

	@Override
	public int getContainerSize() {
		return this.inventory.size();
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return !stack.isEmpty() && SlotPredicates.HAS_EMC.test(stack);
	}

	@Override
	public void setBlockState(BlockState blockState) {
		super.setBlockState(blockState);
		this.facing = blockState.getValue(EmcHopperBlock.FACING);
	}

	@Override
	protected Component getDefaultName() {
		return DEFAULT_NAME;
	}

	public static void pushItemsTick(Level level, BlockPos pos, BlockState state, EmcHopperBlockEntity hopper) {
		hopper.cooldownTime--;
		hopper.tickedGameTime = level.getGameTime();
		if (!hopper.isOnCooldown()) {
			hopper.setCooldown(0);
			tryMoveItems(level, pos, state, hopper, () -> HopperBlockEntity.suckInItems(level, hopper));
		}
	}

	private static boolean tryMoveItems(Level level, BlockPos pos, BlockState state, EmcHopperBlockEntity hopper, BooleanSupplier action) {
		if (level.isClientSide()) {
			return false;
		}
		if (!hopper.isOnCooldown() && state.getValue(EmcHopperBlock.ENABLED)) {
			boolean changed = false;
			if (!hopper.isEmpty()) {
				changed = ejectItems(level, pos, hopper);
			}
			if (!hopper.inventoryFull()) {
				changed |= action.getAsBoolean();
			}
			if (changed) {
				hopper.setCooldown(MOVE_ITEM_SPEED);
				setChanged(level, pos, state);
				return true;
			}
		}
		return false;
	}

	private boolean inventoryFull() {
		for (int slot = 0; slot < this.inventory.size(); slot++) {
			ItemStack itemStack = ItemUtil.getStack(this.inventory, slot);
			if (itemStack.isEmpty() || itemStack.getCount() != itemStack.getMaxStackSize()) {
				return false;
			}
		}
		return true;
	}

	private static boolean ejectItems(Level level, BlockPos blockPos, EmcHopperBlockEntity hopper) {
		BlockPos targetPos = blockPos.relative(hopper.facing);
		ContainerOrHandler target = HopperBlockEntity.getContainerOrHandlerAt(level, targetPos, hopper.facing.getOpposite());
		if (target.isEmpty()) {
			return false;
		}
		if (target.container() != null) {
			Container container = target.container();
			Direction direction = hopper.facing.getOpposite();
			for (int slot = 0; slot < hopper.getContainerSize(); slot++) {
				ItemStack itemStack = hopper.getItem(slot);
				if (!itemStack.isEmpty()) {
					int originalCount = itemStack.getCount();
					ItemStack result = HopperBlockEntity.addItem(hopper, container, hopper.removeItem(slot, 1), direction);
					if (result.isEmpty()) {
						container.setChanged();
						return true;
					}
					itemStack.setCount(originalCount);
					if (originalCount == 1) {
						hopper.setItem(slot, itemStack);
					}
				}
			}
			return false;
		}
		return ejectToCapability(level, targetPos, hopper.facing.getOpposite(), hopper);
	}

	/**
	 * Ejects the hopper's contents into the item capability of the block below it, using the 26.3 transfer API.
	 */
	private static boolean ejectToCapability(Level level, BlockPos targetPos, Direction targetSide, EmcHopperBlockEntity hopper) {
		ResourceHandler<ItemResource> handler = WorldHelper.getItemHandler(level, targetPos, targetSide);
		if (handler == null) {
			return false;
		}
		for (int slot = 0; slot < hopper.getContainerSize(); slot++) {
			ItemStack stack = hopper.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			ItemResource resource = ItemResource.of(stack);
			try (Transaction tx = Transaction.openRoot()) {
				int inserted = ResourceHandlerUtil.insertStacking(handler, resource, 1, tx);
				if (inserted == 1 && hopper.inventory.extract(slot, resource, 1, tx) == 1) {
					tx.commit();
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public double getLevelX() {
		return this.worldPosition.getX() + 0.5;
	}

	@Override
	public double getLevelY() {
		return this.worldPosition.getY() + 0.5;
	}

	@Override
	public double getLevelZ() {
		return this.worldPosition.getZ() + 0.5;
	}

	@Override
	public boolean isGridAligned() {
		return true;
	}

	public void setCooldown(int time) {
		this.cooldownTime = time;
	}

	private boolean isOnCooldown() {
		return this.cooldownTime > 0;
	}

	public boolean isOnCustomCooldown() {
		return this.cooldownTime > MOVE_ITEM_SPEED;
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.inventory.items();
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.inventory.items(items);
	}

	public static void entityInside(Level level, BlockPos pos, BlockState blockState, Entity entity, EmcHopperBlockEntity hopper) {
		if (entity instanceof ItemEntity itemEntity
				&& !itemEntity.getItem().isEmpty()
				&& entity.getBoundingBox().move(-pos.getX(), -pos.getY(), -pos.getZ()).intersects(hopper.getSuckAabb())) {
			tryMoveItems(level, pos, blockState, hopper, () -> HopperBlockEntity.addItem(hopper, itemEntity));
		}
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new HopperMenu(containerId, inventory, this);
	}

	public long getLastUpdateTime() {
		return this.tickedGameTime;
	}
}
