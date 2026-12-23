package com.skd.equivalentlegacy.gameObjs.container.inventory;

import java.util.Set;
import com.skd.equivalentlegacy.components.GemData;
import com.skd.equivalentlegacy.gameObjs.registries.PEDataComponentTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import org.jetbrains.annotations.NotNull;

public class EternalDensityInventory extends ItemStacksResourceHandler {

	private final ItemStack invItem;
	private final boolean remote;

	public EternalDensityInventory(ItemStack stack, boolean remote) {
		super(9);
		this.invItem = stack;
		this.remote = remote;
		int slot = 0;
		for (ItemStack whitelisted : invItem.getOrDefault(PEDataComponentTypes.GEM_DATA, GemData.EMPTY).whitelist()) {
			if (!whitelisted.isEmpty()) {
				//Note: We copy it so that it doesn't mutate our gem data's stack
				stacks.set(slot++, whitelisted.copy());
				if (slot >= size()) {
					break;
				}
			}
		}
	}

	@Override
	public boolean isValid(int slot, @NotNull ItemResource resource) {
		ItemStack stack = resource.toStack(1);
		if (stack.isEmpty()) {
			return true;
		}
		for (int i = 0, slots = size(); i < slots; i++) {
			if (ItemStack.isSameItemSameComponents(stack, ItemUtil.getStack(this, i))) {
				//Only allow duplicates if it is the same slot as it is already stored in
				return i == slot;
			}
		}
		return true;
	}

	@Override
	public void set(int slot, @NotNull ItemResource resource, int amount) {
		if (isValid(slot, resource)) {//Ensure the stack is valid before setting it
			super.set(slot, resource, amount);
		}
	}

	@Override
	protected int getCapacity(int index, ItemResource resource) {
		return 1;
	}

	@Override
	protected void onContentsChanged(int index, ItemStack previousContents) {
		onContentsChanged(index);
	}

	protected void onContentsChanged(int slot) {//TODO: Make use of the slot parameter somehow?
		if (remote) {//Skip updating the item on teh client as we already sync the data the client cares about
			return;
		}
		Set<ItemStack> targets = ItemStackLinkedSet.createTypeAndComponentsSet();
		for (int i = 0, slots = size(); i < slots; ++i) {
			ItemStack stackInSlot = ItemUtil.getStack(this, i);
			if (!stackInSlot.isEmpty()) {
				targets.add(stackInSlot.copyWithCount(1));
			}
		}
		invItem.update(PEDataComponentTypes.GEM_DATA, GemData.EMPTY, targets, GemData::withWhitelistSafe);
	}
}
