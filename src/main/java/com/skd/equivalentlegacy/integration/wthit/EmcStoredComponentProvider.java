package com.skd.equivalentlegacy.integration.wthit;

import com.skd.equivalentlegacy.utils.EMCHelper;
import com.skd.equivalentlegacy.utils.text.PELang;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;

public class EmcStoredComponentProvider implements IBlockComponentProvider {

	static final EmcStoredComponentProvider INSTANCE = new EmcStoredComponentProvider();

	@Override
	public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
		CompoundTag data = accessor.getData().raw();
		if (data.contains(PEWTHITConstants.STORED_EMC_KEY) && data.contains(PEWTHITConstants.MAX_EMC_KEY)) {
			long stored = data.getLong(PEWTHITConstants.STORED_EMC_KEY);
			long max = data.getLong(PEWTHITConstants.MAX_EMC_KEY);
			if (max > 0) {
				tooltip.addLine(PELang.WTHIT_EMC_STORED.translateColored(ChatFormatting.YELLOW, ChatFormatting.WHITE, EMCHelper.formatEmc(stored), EMCHelper.formatEmc(max)));
			}
		}
	}
}
