package com.skd.equivalentlegacy.integration.jade;

import com.skd.equivalentlegacy.utils.EMCHelper;
import com.skd.equivalentlegacy.utils.text.PELang;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class EmcStoredComponentProvider implements IBlockComponentProvider {

	static final EmcStoredComponentProvider INSTANCE = new EmcStoredComponentProvider();

	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		CompoundTag data = accessor.getServerData();
		if (data.contains(PEJadeConstants.STORED_EMC_KEY) && data.contains(PEJadeConstants.MAX_EMC_KEY)) {
			long stored = data.getLongOr(PEJadeConstants.STORED_EMC_KEY, 0L);
			long max = data.getLongOr(PEJadeConstants.MAX_EMC_KEY, 0L);
			if (max > 0) {
				tooltip.add(PELang.JADE_EMC_STORED.translateColored(ChatFormatting.YELLOW, ChatFormatting.WHITE, EMCHelper.formatEmc(stored), EMCHelper.formatEmc(max)));
			}
		}
	}

	@Override
	public Identifier getUid() {
		return PEJadeConstants.EMC_STORED;
	}
}
