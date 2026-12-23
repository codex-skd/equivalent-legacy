package com.skd.equivalentlegacy.gameObjs.block_entities;

import com.skd.equivalentlegacy.api.capabilities.PECapabilities;
import com.skd.equivalentlegacy.api.capabilities.item.IAlchChestItem;
import com.skd.equivalentlegacy.gameObjs.container.AlchChestContainer;
import com.skd.equivalentlegacy.gameObjs.registries.PEBlockEntityTypes;
import com.skd.equivalentlegacy.gameObjs.registries.PEBlocks;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import com.skd.equivalentlegacy.utils.LegacyItemHandlerResourceHandler;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AlchBlockEntityChest extends EmcChestBlockEntity {

	public static final ICapabilityProvider<AlchBlockEntityChest, @Nullable Direction, ResourceHandler<ItemResource>> INVENTORY_PROVIDER = (chest, side) -> LegacyItemHandlerResourceHandler.of(chest.inventory);

	private final StackHandler inventory = new StackHandler(104) {
		@Override
		public void onContentsChanged(int slot) {
			super.onContentsChanged(slot);
			if (level != null && !level.isClientSide()) {
				inventoryChanged = true;
			}
		}
	};
	private boolean inventoryChanged;

	public AlchBlockEntityChest(BlockPos pos, BlockState state) {
		super(PEBlockEntityTypes.ALCHEMICAL_CHEST, pos, state, 1_000);
	}

	@Override
	public void loadAdditional(@NotNull ValueInput input) {
		super.loadAdditional(input);
		inventory.deserialize(input);
	}

	@Override
	protected void saveAdditional(@NotNull ValueOutput output) {
		super.saveAdditional(output);
		inventory.serialize(output);
	}

	public static void tickClient(Level level, BlockPos pos, BlockState state, AlchBlockEntityChest alchChest) {
		for (int i = 0, slots = alchChest.inventory.size(); i < slots; i++) {
			ItemStack stack = ItemUtil.getStack(alchChest.inventory, i);
			IAlchChestItem alchChestItem = stack.getCapability(PECapabilities.ALCH_CHEST_ITEM_CAPABILITY);
			if (alchChestItem != null) {
				alchChestItem.updateInAlchChest(level, pos, stack);
			}
		}
		EmcChestBlockEntity.lidAnimateTick(level, pos, state, alchChest);
	}

	public static void tickServer(Level level, BlockPos pos, BlockState state, AlchBlockEntityChest alchChest) {
		StackHandler inventory = alchChest.inventory;
		for (int i = 0, slots = inventory.size(); i < slots; i++) {
			ItemStack stack = ItemUtil.getStack(inventory, i);
			IAlchChestItem alchChestItem = stack.getCapability(PECapabilities.ALCH_CHEST_ITEM_CAPABILITY);
			if (alchChestItem != null && alchChestItem.updateInAlchChest(level, pos, stack)) {
				inventory.onContentsChanged(i);
			}
		}
		if (alchChest.inventoryChanged) {
			//If the inventory changed, resync so that the client can tick things properly
			alchChest.inventoryChanged = false;
			level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
		}
		alchChest.updateComparators(level, pos);
	}

	public ItemStacksResourceHandler getInventory() {
		return inventory;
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

	@NotNull
	@Override
	public AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInventory, @NotNull Player playerIn) {
		return new AlchChestContainer(windowId, playerInventory, this);
	}

	@NotNull
	@Override
	public Component getDisplayName() {
		return TextComponentUtil.build(PEBlocks.ALCHEMICAL_CHEST);
	}
}