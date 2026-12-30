package com.skd.equivalentlegacy.gameObjs.items;

import java.util.List;
import com.skd.equivalentlegacy.gameObjs.blocks.EmcPipe;
import com.skd.equivalentlegacy.gameObjs.blocks.EmcPipe.EmcPipeFaceMode;
import com.skd.equivalentlegacy.utils.WorldHelper;
import com.skd.equivalentlegacy.utils.text.PELang;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class EmcWrench extends ItemPE {

	public EmcWrench(Properties props) {
		super(props);
	}

	@NotNull
	@Override
	public InteractionResult useOn(@NotNull UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof EmcPipe)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide) {
			Player player = context.getPlayer();
			Direction face = EmcPipe.targetFace(context.getClickLocation(), pos, context.getClickedFace());
			boolean reverse = player != null && player.isShiftKeyDown();
			if (EmcPipe.cycleFaceMode(level, pos, state, face, reverse)) {
				if (player instanceof ServerPlayer serverPlayer) {
					EmcPipeFaceMode mode = EmcPipe.getFaceMode(level.getBlockState(pos), level, pos, face);
					serverPlayer.displayClientMessage(PELang.EMC_WRENCH_FACE_MODE.translate(faceName(face).translate(), modeName(mode).translate()), true);
				}
				level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.6F, 1.0F);
			} else if (player instanceof ServerPlayer serverPlayer) {
				serverPlayer.displayClientMessage(PELang.EMC_WRENCH_NOT_CONNECTED.translate(), true);
			}
		}
		return WorldHelper.sidedSuccess(level);
	}

	private static PELang faceName(Direction face) {
		return switch (face) {
			case DOWN -> PELang.EMC_PIPE_FACE_DOWN;
			case UP -> PELang.EMC_PIPE_FACE_UP;
			case NORTH -> PELang.EMC_PIPE_FACE_NORTH;
			case SOUTH -> PELang.EMC_PIPE_FACE_SOUTH;
			case WEST -> PELang.EMC_PIPE_FACE_WEST;
			case EAST -> PELang.EMC_PIPE_FACE_EAST;
		};
	}

	private static PELang modeName(EmcPipeFaceMode mode) {
		return switch (mode) {
			case NORMAL -> PELang.EMC_PIPE_MODE_NORMAL;
			case INPUT -> PELang.EMC_PIPE_MODE_INPUT;
			case OUTPUT -> PELang.EMC_PIPE_MODE_OUTPUT;
			case DISABLED -> PELang.EMC_PIPE_MODE_DISABLED;
		};
	}

	@Override
	public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flags) {
		super.appendHoverText(stack, context, tooltip, flags);
		tooltip.add(PELang.TOOLTIP_EMC_WRENCH_1.translate());
		tooltip.add(PELang.TOOLTIP_EMC_WRENCH_2.translate());
		tooltip.add(PELang.TOOLTIP_EMC_WRENCH_3.translate());
	}
}
