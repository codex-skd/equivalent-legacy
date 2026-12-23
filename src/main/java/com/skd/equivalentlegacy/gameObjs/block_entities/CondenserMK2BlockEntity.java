package com.skd.equivalentlegacy.gameObjs.block_entities;

import com.skd.equivalentlegacy.api.proxy.IEMCProxy;
import com.skd.equivalentlegacy.gameObjs.container.CondenserMK2Container;
import com.skd.equivalentlegacy.gameObjs.container.slots.SlotPredicates;
import com.skd.equivalentlegacy.gameObjs.registries.PEBlockEntityTypes;
import com.skd.equivalentlegacy.gameObjs.registries.PEBlocks;
import com.skd.equivalentlegacy.utils.text.TextComponentUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.NotNull;

public class CondenserMK2BlockEntity extends CondenserBlockEntity {

	public CondenserMK2BlockEntity(BlockPos pos, BlockState state) {
		super(PEBlockEntityTypes.CONDENSER_MK2, pos, state);
	}

	@NotNull
	@Override
	protected ResourceHandler<ItemResource> createAutomationInventory() {
		ResourceHandler<ItemResource> automationInput = new WrappedItemHandler(getInput(), WrappedItemHandler.WriteMode.IN) {
			@Override
			public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
				ItemStack stack = resource.toStack(amount);
				return SlotPredicates.HAS_EMC.test(stack) && !isStackEqualToLock(stack) ? super.insert(index, resource, amount, transaction) : 0;
			}
		};
		ResourceHandler<ItemResource> automationOutput = new WrappedItemHandler(getOutput(), WrappedItemHandler.WriteMode.OUT);
		return new CombinedResourceHandler<>(automationInput, automationOutput);
	}

	@Override
	protected ItemStacksResourceHandler createInput() {
		return new StackHandler(42);
	}

	@Override
	protected ItemStacksResourceHandler createOutput() {
		return new StackHandler(42);
	}

	@Override
	protected void condense() {
		while (this.hasSpace() && this.getStoredEmc() >= requiredEmc) {
			pushStack();
			forceExtractEmc(requiredEmc, EmcAction.EXECUTE);
		}
		if (this.hasSpace()) {
			for (int i = 0, slots = getInput().size(); i < slots; i++) {
				ItemStack stack = ItemUtil.getStack(getInput(), i);
				if (!stack.isEmpty()) {
					forceInsertEmc(IEMCProxy.INSTANCE.getSellValue(stack) * stack.getCount(), EmcAction.EXECUTE);
					getInput().set(i, ItemResource.EMPTY, 0);
					break;
				}
			}
		}
	}

	@Override
	public void loadAdditional(@NotNull ValueInput input) {
		super.loadAdditional(input);
		getOutput().deserialize(input.childOrEmpty("output"));
	}

	@Override
	protected void saveAdditional(@NotNull ValueOutput output) {
		super.saveAdditional(output);
		getOutput().serialize(output.child("output"));
	}

	@Override
	public AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInv, @NotNull Player player) {
		return new CondenserMK2Container(windowId, playerInv, this);
	}

	@NotNull
	@Override
	public Component getDisplayName() {
		return TextComponentUtil.build(PEBlocks.CONDENSER_MK2);
	}
}