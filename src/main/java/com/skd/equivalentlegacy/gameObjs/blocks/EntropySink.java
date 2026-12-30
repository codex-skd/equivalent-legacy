package com.skd.equivalentlegacy.gameObjs.blocks;

import java.util.List;
import com.skd.equivalentlegacy.config.EquivalentLegacyConfig;
import com.skd.equivalentlegacy.gameObjs.EnumEntropySinkTier;
import com.skd.equivalentlegacy.gameObjs.block_entities.EntropySinkBlockEntity;
import com.skd.equivalentlegacy.gameObjs.registration.impl.BlockEntityTypeRegistryObject;
import com.skd.equivalentlegacy.gameObjs.registries.PEBlockEntityTypes;
import com.skd.equivalentlegacy.utils.EMCHelper;
import com.skd.equivalentlegacy.utils.MathUtils;
import com.skd.equivalentlegacy.utils.WorldHelper;
import com.skd.equivalentlegacy.utils.text.PELang;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EntropySink extends BlockDirection implements PEEntityBlock<EntropySinkBlockEntity> {

	private final EnumEntropySinkTier tier;

	public EntropySink(EnumEntropySinkTier tier, Properties props) {
		super(props);
		this.tier = tier;
	}

	public EnumEntropySinkTier getTier() {
		return tier;
	}

	@NotNull
	@Override
	@Deprecated
	protected InteractionResult useWithoutItem(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull BlockHitResult rtr) {
		if (level.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		EntropySinkBlockEntity sink = WorldHelper.getBlockEntity(EntropySinkBlockEntity.class, level, pos, true);
		if (sink != null) {
			player.openMenu(sink, pos);
		}
		return InteractionResult.CONSUME;
	}

	@Override
	public void setPlacedBy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state,
			@Nullable LivingEntity placer, @NotNull ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (!level.isClientSide && placer instanceof Player player) {
			EntropySinkBlockEntity sink = WorldHelper.getBlockEntity(EntropySinkBlockEntity.class, level, pos, true);
			if (sink != null) {
				sink.setOwner(player.getUUID());
			}
		}
	}

	public void addTooltip(ItemStack stack, List<Component> tooltip) {
		if (EquivalentLegacyConfig.client.statToolTips.get()) {
			tooltip.add(PELang.EMC_MAX_STORAGE.translateColored(ChatFormatting.DARK_PURPLE, ChatFormatting.BLUE,
					EMCHelper.formatEmc(tier.getStorage())));
		}
	}

	@Nullable
	@Override
	public BlockEntityTypeRegistryObject<? extends EntropySinkBlockEntity> getType() {
		return switch (tier) {
			case BASIC -> PEBlockEntityTypes.ENTROPY_SINK;
			case DARK -> PEBlockEntityTypes.ENTROPY_SINK_DARK;
			case RED -> PEBlockEntityTypes.ENTROPY_SINK_RED;
		};
	}

	@Override
	@Deprecated
	public boolean triggerEvent(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, int id, int param) {
		super.triggerEvent(state, level, pos, id, param);
		return triggerBlockEntityEvent(state, level, pos, id, param);
	}

	@Override
	@Deprecated
	public boolean hasAnalogOutputSignal(@NotNull BlockState state) {
		return true;
	}

	@Deprecated
	public int getAnalogOutputSignal(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Direction direction) {
		EntropySinkBlockEntity sink = WorldHelper.getBlockEntity(EntropySinkBlockEntity.class, level, pos, true);
		if (sink == null) {
			return 0;
		}
		return MathUtils.scaleToRedstone(sink.getStoredEmc(), sink.getMaximumEmc());
	}

	//onBlockStateChange fires only after LevelChunk#setBlockState has already removed this block's block entity,
	// so a drop from there always finds it gone. Block#onRemove runs while the block entity is still present,
	// which is where 26.2 relied on EntropySinkBlockEntity#preRemoveSideEffects (a hook 1.21.1 does not have).
	@Override
	@Deprecated
	public void onRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState newState, boolean isMoving) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof EntropySinkBlockEntity sink) {
			sink.dropContentsOnRemoval(level, pos);
		}
		super.onRemove(state, level, pos, newState, isMoving);
	}
}
