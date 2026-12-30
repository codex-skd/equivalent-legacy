package com.skd.equivalentlegacy.integration.jade;

import com.skd.equivalentlegacy.gameObjs.block_entities.EmcPipeBlockEntity;
import com.skd.equivalentlegacy.gameObjs.blocks.EmcPipe;
import com.skd.equivalentlegacy.gameObjs.blocks.EmcPipe.EmcPipeFaceMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public class EmcPipeServerProvider implements IServerDataProvider<BlockAccessor> {

	static final EmcPipeServerProvider INSTANCE = new EmcPipeServerProvider();

	@Override
	public void appendServerData(CompoundTag data, BlockAccessor accessor) {
		if (accessor.getBlock() instanceof EmcPipe && accessor.getBlockEntity() instanceof EmcPipeBlockEntity pipe) {
			BlockPos pos = accessor.getPosition();
			Direction face = EmcPipe.targetFace(accessor.getHitResult().getLocation(), pos, accessor.getSide());
			EmcPipeFaceMode mode = EmcPipe.getFaceMode(accessor.getBlockState(), pipe, face);
			data.putString(PEJadeConstants.PIPE_FACE_KEY, face.name());
			data.putString(PEJadeConstants.PIPE_MODE_KEY, mode.name());
		}
	}

	@Override
	public Identifier getUid() {
		return PEJadeConstants.EMC_PIPE_SERVER;
	}
}
