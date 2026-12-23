package com.skd.equivalentlegacy.utils;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * Helpers for Inventories, ItemStacks, Items, and the Ore Dictionary Notice: Please try to keep methods tidy and alphabetically ordered. Thanks!
 */
public final class ItemHelper {

	/**
	 * Gets an ActionResult based on a type
	 */
	public static InteractionResult actionResultFromType(InteractionResult type, ItemStack stack) {
		if (type instanceof InteractionResult.Success success) {
			return success.heldItemTransformedTo(stack);
		}
		return type;
	}

	/**
	 * Compacts an inventory and returns if the inventory is/was empty.
	 *
	 * @return True if the inventory was empty.
	 */
	public static boolean compactInventory(ResourceHandler<ItemResource> inventory) {
		List<ItemStack> temp = new ArrayList<>();
		try (Transaction tx = Transaction.openRoot()) {
			for (int i = 0, slots = inventory.size(); i < slots; i++) {
				ItemResource resource = inventory.getResource(i);
				if (!resource.isEmpty()) {
					int extracted = inventory.extract(i, resource, inventory.getAmountAsInt(i), tx);
					if (extracted > 0) {
						temp.add(resource.toStack(extracted));
					}
				}
			}
			tx.commit();
		}
		for (ItemStack s : temp) {
			ResourceHandlerUtil.insertStacking(inventory, ItemResource.of(s), s.getCount(), null);
		}
		return temp.isEmpty();
	}

	public static ResourceHandler<ItemResource> immutableCopy(ResourceHandler<ItemResource> toCopy) {
		int slots = toCopy.size();
		final List<ItemStack> list = new ArrayList<>(slots);
		for (int i = 0; i < slots; i++) {
			list.add(ItemUtil.getStack(toCopy, i).copy());
		}
		return new ResourceHandler<>() {
			@Override
			public int size() {
				return list.size();
			}

			@Override
			public ItemResource getResource(int index) {
				return ItemResource.of(list.get(index));
			}

			@Override
			public long getAmountAsLong(int index) {
				return list.get(index).getCount();
			}

			@Override
			public long getCapacityAsLong(int index, ItemResource resource) {
				return list.get(index).getMaxStackSize();
			}

			@Override
			public boolean isValid(int index, ItemResource resource) {
				return true;
			}

			@Override
			public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
				return 0;
			}

			@Override
			public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
				return 0;
			}
		};
	}

	/**
	 * Extracts up to {@code amount} of the resource stored at {@code slot}, returning the extracted stack.
	 * Mimics the old {@code IItemHandler.extractItem}.
	 */
	public static ItemStack extractItem(ResourceHandler<ItemResource> handler, int slot, int amount, boolean simulate) {
		ItemResource resource = handler.getResource(slot);
		if (resource.isEmpty() || amount <= 0) {
			return ItemStack.EMPTY;
		}
		try (Transaction tx = Transaction.openRoot()) {
			int extracted = handler.extract(slot, resource, amount, tx);
			if (extracted <= 0) {
				return ItemStack.EMPTY;
			}
			if (!simulate) {
				tx.commit();
			}
			return resource.toStack(extracted);
		}
	}

	/**
	 * Inserts a stack with stacking semantics, returning the leftover. Mimics the old {@code ItemHandlerHelper.insertItemStacked}.
	 */
	public static ItemStack insertItemStacked(ResourceHandler<ItemResource> handler, ItemStack stack, boolean simulate) {
		if (stack.isEmpty()) {
			return ItemStack.EMPTY;
		}
		try (Transaction tx = Transaction.openRoot()) {
			int inserted = ResourceHandlerUtil.insertStacking(handler, ItemResource.of(stack), stack.getCount(), tx);
			if (!simulate) {
				tx.commit();
			}
			return inserted >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - inserted);
		}
	}

	public static boolean isRepairableDamagedItem(ItemStack stack) {
		return stack.isDamageableItem() && stack.getDamageValue() > 0;
	}

	public static NonNullList<ItemStack> getInventoryStacks(Inventory inventory) {
		NonNullList<ItemStack> stacks = NonNullList.withSize(inventory.getContainerSize(), ItemStack.EMPTY);
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			stacks.set(i, inventory.getItem(i));
		}
		return stacks;
	}

	/**
	 * @return The amount of the given stack that could not fit. If it all fit, zero is returned
	 */
	public static int simulateFit(NonNullList<ItemStack> inv, ItemStack stack) {
		int remainder = stack.getCount();
		for (ItemStack invStack : inv) {
			if (invStack.isEmpty()) {
				//Slot is empty, just put it all there
				return 0;
			}
			if (ItemStack.isSameItemSameComponents(stack, invStack)) {
				int amountSlotNeeds = invStack.getMaxStackSize() - invStack.getCount();
				//Double check we don't have an over sized stack
				if (amountSlotNeeds > 0) {
					if (remainder <= amountSlotNeeds) {
						//If the slot can accept it all, return it all fit
						return 0;
					}
					//Otherwise take that many items out and
					remainder -= amountSlotNeeds;
				}
			}
		}
		return remainder;
	}

	public static ItemStack size(ItemStack stack, int size) {
		if (size <= 0 || stack.isEmpty()) {
			return ItemStack.EMPTY;
		}
		return stack.copyWithCount(size);
	}

	public static BlockState stackToState(ItemStack stack, @Nullable BlockPlaceContext context) {
		if (stack.getItem() instanceof BlockItem blockItem) {
			if (context == null) {
				return blockItem.getBlock().defaultBlockState();
			}
			return blockItem.getBlock().getStateForPlacement(context);
		}
		return null;
	}
}
