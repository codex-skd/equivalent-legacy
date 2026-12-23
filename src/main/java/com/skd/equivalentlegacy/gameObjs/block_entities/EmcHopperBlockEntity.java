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
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

public class EmcHopperBlockEntity extends RandomizableContainerBlockEntity implements Hopper {

	public static final int MOVE_ITEM_SPEED = 8;
	public static final int HOPPER_CONTAINER_SIZE = 5;
	private static final int NO_COOLDOWN_TIME = -1;
	private static final Component DEFAULT_NAME = Component.translatable("block.equivalent_legacy.emc_hopper");

	public static final ICapabilityProvider<EmcHopperBlockEntity, @Nullable Direction, ResourceHandler<ItemResource>> INVENTORY_PROVIDER =
			(hopper, side) -> LegacyItemHandlerResourceHandler.of(hopper.itemHandler);

	private NonNullList<ItemStack> items = NonNullList.withSize(HOPPER_CONTAINER_SIZE, ItemStack.EMPTY);
	private int cooldownTime = NO_COOLDOWN_TIME;
	private long tickedGameTime;
	private Direction facing;

	private final IItemHandler itemHandler = new IItemHandler() {
		@Override
		public int getSlots() {
			return getContainerSize();
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			return getItem(slot);
		}

		@Override
		public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
			if (stack.isEmpty() || slot < 0 || slot >= getContainerSize() || !canPlaceItem(slot, stack)) {
				return stack;
			}
			ItemStack current = getItem(slot);
			if (current.isEmpty()) {
				if (!simulate) {
					setItem(slot, stack.copy());
				}
				return ItemStack.EMPTY;
			}
			if (!ItemStack.isSameItemSameComponents(current, stack)) {
				return stack;
			}
			int limit = Math.min(current.getMaxStackSize(), getMaxStackSize(stack));
			int space = limit - current.getCount();
			if (space <= 0) {
				return stack;
			}
			int moved = Math.min(space, stack.getCount());
			if (!simulate) {
				current.grow(moved);
				setChanged();
			}
			return moved >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
		}

		@Override
		public ItemStack extractItem(int slot, int amount, boolean simulate) {
			if (amount <= 0 || slot < 0 || slot >= getContainerSize()) {
				return ItemStack.EMPTY;
			}
			if (simulate) {
				ItemStack stack = getItem(slot);
				return stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(Math.min(amount, stack.getCount()));
			}
			return removeItem(slot, amount);
		}

		@Override
		public int getSlotLimit(int slot) {
			return 64;
		}

		@Override
		public boolean isItemValid(int slot, ItemStack stack) {
			return canPlaceItem(slot, stack);
		}
	};

	public EmcHopperBlockEntity(BlockPos pos, BlockState state) {
		super(PEBlockEntityTypes.EMC_HOPPER.get(), pos, state);
		this.facing = state.getValue(EmcHopperBlock.FACING);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		if (!this.tryLoadLootTable(input)) {
			ContainerHelper.loadAllItems(input, this.items);
		}
		this.cooldownTime = input.getIntOr("TransferCooldown", NO_COOLDOWN_TIME);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		if (!this.trySaveLootTable(output)) {
			ContainerHelper.saveAllItems(output, this.items);
		}
		output.putInt("TransferCooldown", this.cooldownTime);
	}

	@Override
	public int getContainerSize() {
		return this.items.size();
	}

	@Override
	public ItemStack removeItem(int slot, int count) {
		this.unpackLootTable(null);
		return ContainerHelper.removeItem(this.getItems(), slot, count);
	}

	@Override
	public void setItem(int slot, ItemStack itemStack) {
		this.unpackLootTable(null);
		this.getItems().set(slot, itemStack);
		itemStack.limitSize(this.getMaxStackSize(itemStack));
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
		for (ItemStack itemStack : this.items) {
			if (itemStack.isEmpty() || itemStack.getCount() != itemStack.getMaxStackSize()) {
				return false;
			}
		}
		return true;
	}

	private static boolean ejectItems(Level level, BlockPos blockPos, EmcHopperBlockEntity hopper) {
		BlockPos targetPos = blockPos.relative(hopper.facing);
		Container container = HopperBlockEntity.getContainerAt(level, targetPos);
		if (container != null) {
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

	private static boolean ejectToCapability(Level level, BlockPos targetPos, Direction targetSide, EmcHopperBlockEntity hopper) {
		IItemHandler handler = WorldHelper.getItemHandler(level, targetPos, targetSide);
		if (handler == null) {
			return false;
		}
		for (int slot = 0; slot < hopper.getContainerSize(); slot++) {
			ItemStack stack = hopper.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			ItemStack remainder = ItemHandlerHelper.insertItemStacked(handler, stack.copyWithCount(1), false);
			if (remainder.isEmpty()) {
				hopper.removeItem(slot, 1);
				hopper.setChanged();
				return true;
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
		return this.items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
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
