package com.skd.equivalentlegacy.integration.wthit;

import com.skd.equivalentlegacy.api.block_entity.BaseEmcBlockEntity;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;

public class EmcStoredServerProvider implements IDataProvider<BaseEmcBlockEntity> {

	static final EmcStoredServerProvider INSTANCE = new EmcStoredServerProvider();

	@Override
	public void appendData(IDataWriter writer, IServerAccessor<BaseEmcBlockEntity> accessor, IPluginConfig config) {
		BaseEmcBlockEntity emcBlock = accessor.getTarget();
		if (emcBlock != null) {
			writer.raw().putLong(PEWTHITConstants.STORED_EMC_KEY, emcBlock.getStoredEmc());
			writer.raw().putLong(PEWTHITConstants.MAX_EMC_KEY, emcBlock.getMaximumEmc());
		}
	}
}
