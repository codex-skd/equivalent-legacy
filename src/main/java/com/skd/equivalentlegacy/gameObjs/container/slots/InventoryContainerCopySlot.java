package com.skd.equivalentlegacy.gameObjs.container.slots;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.NotNull;

public class InventoryContainerCopySlot extends InventoryContainerSlot implements IInventoryContainerSlot {

    public InventoryContainerCopySlot(ResourceHandler<ItemResource> itemHandler, int index, int x, int y) {
        super(itemHandler, index, x, y);
    }

    @Override
    public int getMaxStackSize(@NotNull ItemStack stack) {
        return Math.min(getMaxStackSize(), stack.getMaxStackSize());
    }
}
