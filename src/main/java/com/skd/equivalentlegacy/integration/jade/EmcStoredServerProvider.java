package com.skd.equivalentlegacy.integration.jade;

import com.skd.equivalentlegacy.gameObjs.block_entities.EmcBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public class EmcStoredServerProvider implements IServerDataProvider<BlockAccessor> {

	static final EmcStoredServerProvider INSTANCE = new EmcStoredServerProvider();

	@Override
	public void appendServerData(CompoundTag data, BlockAccessor accessor) {
		if (accessor.getBlockEntity() instanceof EmcBlockEntity emcBlock) {
			data.putLong(PEJadeConstants.STORED_EMC_KEY, emcBlock.getStoredEmc());
			data.putLong(PEJadeConstants.MAX_EMC_KEY, emcBlock.getMaximumEmc());
		}
	}

	@Override
	public Identifier getUid() {
		return PEJadeConstants.EMC_STORED_SERVER;
	}
}
