package com.skd.equivalentlegacy.integration.jade;

import com.skd.equivalentlegacy.gameObjs.blocks.EmcPipe;
import com.skd.equivalentlegacy.gameObjs.blocks.EmcPipe.EmcPipeFaceMode;
import com.skd.equivalentlegacy.utils.text.PELang;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class EmcPipeFaceComponentProvider implements IBlockComponentProvider {

	static final EmcPipeFaceComponentProvider INSTANCE = new EmcPipeFaceComponentProvider();

	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		if (!(accessor.getBlock() instanceof EmcPipe)) {
			return;
		}
		CompoundTag data = accessor.getServerData();
		if (!data.contains(PEJadeConstants.PIPE_FACE_KEY) || !data.contains(PEJadeConstants.PIPE_MODE_KEY)) {
			return;
		}
		Direction face;
		EmcPipeFaceMode mode;
		try {
			face = Direction.valueOf(data.getStringOr(PEJadeConstants.PIPE_FACE_KEY, ""));
			mode = EmcPipeFaceMode.valueOf(data.getStringOr(PEJadeConstants.PIPE_MODE_KEY, ""));
		} catch (IllegalArgumentException e) {
			return;
		}
		tooltip.add(PELang.EMC_WRENCH_FACE_MODE.translate(faceName(face), modeName(mode)));
	}

	@Override
	public Identifier getUid() {
		return PEJadeConstants.EMC_PIPE_FACE;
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
}
