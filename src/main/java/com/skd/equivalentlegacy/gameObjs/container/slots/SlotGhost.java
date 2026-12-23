package com.skd.equivalentlegacy.gameObjs.container.slots;

import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.NotNull;

public class SlotGhost extends InventoryContainerSlot implements ISlotGhost {

	private final Predicate<ItemStack> validator;

	public SlotGhost(ResourceHandler<ItemResource> inv, int slotIndex, int xPos, int yPos, Predicate<ItemStack> validator) {
		super(inv, slotIndex, xPos, yPos);
		this.validator = validator;
	}

	@Override
	public boolean mayPlace(@NotNull ItemStack stack) {
		if (super.mayPlace(stack) && validator.test(stack)) {
			set(stack);
		}
		return false;
	}

	@Override
	public void set(@NotNull ItemStack stack) {
		super.set(stack.copyWithCount(1));
	}

	@Override
	public boolean mayPickup(@NotNull Player player) {
		return false;
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public int getMaxStackSize(@NotNull ItemStack stack) {
		return 1;
	}
}
