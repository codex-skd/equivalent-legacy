package com.skd.equivalentlegacy.integration.wthit;

import com.skd.equivalentlegacy.gameObjs.blocks.EmcPipe;
import com.skd.equivalentlegacy.gameObjs.blocks.EmcPipe.EmcPipeFaceMode;
import com.skd.equivalentlegacy.utils.text.PELang;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class EmcPipeFaceComponentProvider implements IBlockComponentProvider {

	static final EmcPipeFaceComponentProvider INSTANCE = new EmcPipeFaceComponentProvider();

	@Override
	public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
		if (!(accessor.getBlock() instanceof EmcPipe)) {
			return;
		}
		CompoundTag data = accessor.getData().raw();
		if (!data.contains(PEWTHITConstants.PIPE_FACE_KEY) || !data.contains(PEWTHITConstants.PIPE_MODE_KEY)) {
			return;
		}
		Direction face;
		EmcPipeFaceMode mode;
		try {
			face = Direction.valueOf(data.getString(PEWTHITConstants.PIPE_FACE_KEY));
			mode = EmcPipeFaceMode.valueOf(data.getString(PEWTHITConstants.PIPE_MODE_KEY));
		} catch (IllegalArgumentException e) {
			return;
		}
		tooltip.addLine(PELang.EMC_WRENCH_FACE_MODE.translate(faceName(face).translate(), modeName(mode).translate()));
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
