package com.skd.equivalentlegacy.gameObjs.container.slots;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.NotNull;

/**
 * Slot backed by a {@link ResourceHandler} of {@link ItemResource}.
 * Mirrors the old {@code SlotItemHandler} surface so existing slot subclasses keep their overrides.
 */
public class InventoryContainerSlot extends Slot implements IInventoryContainerSlot {

	private static final SimpleContainer EMPTY_CONTAINER = new SimpleContainer(0);

	private final ResourceHandler<ItemResource> handler;

	public InventoryContainerSlot(ResourceHandler<ItemResource> itemHandler, int index, int x, int y) {
		super(EMPTY_CONTAINER, index, x, y);
		this.handler = itemHandler;
	}

	protected ResourceHandler<ItemResource> getHandler() {
		return handler;
	}

	@NotNull
	@Override
	public ItemStack getItem() {
		return ItemUtil.getStack(handler, getSlotIndex());
	}

	@Override
	public boolean hasItem() {
		return !handler.getResource(getSlotIndex()).isEmpty() && handler.getAmountAsInt(getSlotIndex()) > 0;
	}

	@Override
	public void set(@NotNull ItemStack stack) {
		setStack(handler, getSlotIndex(), stack);
	}

	@Override
	public void setChanged() {
		//Writes go through the handler, which notifies the block entity itself
	}

	@NotNull
	@Override
	public ItemStack remove(int amount) {
		ItemStack current = getItem();
		if (current.isEmpty() || amount <= 0) {
			return ItemStack.EMPTY;
		}
		int removed = Math.min(amount, current.getCount());
		ItemStack ret = current.copyWithCount(removed);
		setStack(handler, getSlotIndex(), current.copyWithCount(current.getCount() - removed));
		return ret;
	}

	@Override
	public boolean mayPlace(@NotNull ItemStack stack) {
		return !stack.isEmpty() && handler.isValid(getSlotIndex(), ItemResource.of(stack));
	}

	@Override
	public boolean mayPickup(@NotNull Player player) {
		ItemResource resource = handler.getResource(getSlotIndex());
		if (resource.isEmpty()) {
			return false;
		}
		try (Transaction tx = Transaction.openRoot()) {
			return handler.extract(getSlotIndex(), resource, 1, tx) == 1;
		}
	}

	@Override
	public int getMaxStackSize() {
		return handler.getCapacityAsInt(getSlotIndex(), ItemResource.EMPTY);
	}

	@Override
	public int getMaxStackSize(@NotNull ItemStack stack) {
		return Math.min(getMaxStackSize(), stack.getMaxStackSize());
	}

	@Override
	public boolean isSameInventory(@NotNull Slot other) {
		return other instanceof InventoryContainerSlot slot && slot.handler == this.handler;
	}

	protected static void setStack(ResourceHandler<ItemResource> handler, int index, ItemStack stack) {
		if (handler instanceof ItemStacksResourceHandler stacks) {
			stacks.set(index, ItemResource.of(stack), stack.getCount());
			return;
		}
		//Generic fallback for handlers that do not expose a direct set (for example ItemAccess backed handlers)
		try (Transaction tx = Transaction.openRoot()) {
			ItemResource current = handler.getResource(index);
			int currentAmount = handler.getAmountAsInt(index);
			if (!current.isEmpty() && currentAmount > 0) {
				handler.extract(index, current, currentAmount, tx);
			}
			if (!stack.isEmpty()) {
				handler.insert(index, ItemResource.of(stack), stack.getCount(), tx);
			}
			tx.commit();
		}
	}
}
