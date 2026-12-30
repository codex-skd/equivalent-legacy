package com.skd.equivalentlegacy.integration.wthit;

import com.skd.equivalentlegacy.gameObjs.block_entities.EmcPipeBlockEntity;
import com.skd.equivalentlegacy.gameObjs.blocks.EmcPipe;
import com.skd.equivalentlegacy.gameObjs.blocks.EmcPipe.EmcPipeFaceMode;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;

public class EmcPipeServerProvider implements IDataProvider<EmcPipeBlockEntity> {

	static final EmcPipeServerProvider INSTANCE = new EmcPipeServerProvider();

	@Override
	public void appendData(IDataWriter writer, IServerAccessor<EmcPipeBlockEntity> accessor, IPluginConfig config) {
		EmcPipeBlockEntity pipe = accessor.getTarget();
		if (pipe != null && pipe.getBlockState().getBlock() instanceof EmcPipe && accessor.getHitResult() instanceof BlockHitResult hit) {
			Direction face = EmcPipe.targetFace(hit.getLocation(), pipe.getBlockPos(), hit.getDirection());
			EmcPipeFaceMode mode = EmcPipe.getFaceMode(pipe.getBlockState(), pipe, face);
			writer.raw().putString(PEWTHITConstants.PIPE_FACE_KEY, face.name());
			writer.raw().putString(PEWTHITConstants.PIPE_MODE_KEY, mode.name());
		}
	}
}
