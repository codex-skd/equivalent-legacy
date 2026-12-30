package com.skd.equivalentlegacy.integration.wthit;

import com.skd.equivalentlegacy.api.block_entity.BaseEmcBlockEntity;
import com.skd.equivalentlegacy.gameObjs.block_entities.EmcPipeBlockEntity;
import mcp.mobius.waila.api.IRegistrar;
import mcp.mobius.waila.api.IWailaPlugin;
import mcp.mobius.waila.api.TooltipPosition;
import net.minecraft.world.level.block.Block;

@SuppressWarnings("unused")
public class PEWTHITPlugin implements IWailaPlugin {

	@Override
	public void register(IRegistrar registrar) {
		registrar.addComponent(WTHITDataProvider.INSTANCE, TooltipPosition.BODY, Block.class);
		registrar.addBlockData(EmcStoredServerProvider.INSTANCE, BaseEmcBlockEntity.class);
		registrar.addBlockData(EmcPipeServerProvider.INSTANCE, EmcPipeBlockEntity.class);
		registrar.addComponent(EmcStoredComponentProvider.INSTANCE, TooltipPosition.BODY, Block.class);
		registrar.addComponent(EmcPipeFaceComponentProvider.INSTANCE, TooltipPosition.BODY, Block.class);
	}
}