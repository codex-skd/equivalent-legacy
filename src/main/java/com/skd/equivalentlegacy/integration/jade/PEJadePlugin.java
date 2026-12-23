package com.skd.equivalentlegacy.integration.jade;

import com.skd.equivalentlegacy.gameObjs.block_entities.EmcBlockEntity;
import com.skd.equivalentlegacy.gameObjs.block_entities.EmcPipeBlockEntity;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class PEJadePlugin implements IWailaPlugin {

	@Override
	public void register(IWailaCommonRegistration registration) {
		registration.registerBlockDataProvider(EmcStoredServerProvider.INSTANCE, EmcBlockEntity.class);
		registration.registerBlockDataProvider(EmcPipeServerProvider.INSTANCE, EmcPipeBlockEntity.class);
	}

	@Override
	public void registerClient(IWailaClientRegistration registrar) {
		registrar.registerBlockComponent(JadeDataProvider.INSTANCE, Block.class);
		registrar.addConfig(PEJadeConstants.EMC_STORED, true);
		registrar.registerBlockComponent(EmcStoredComponentProvider.INSTANCE, Block.class);
		registrar.addConfig(PEJadeConstants.EMC_PIPE_FACE, true);
		registrar.registerBlockComponent(EmcPipeFaceComponentProvider.INSTANCE, Block.class);
	}
}
