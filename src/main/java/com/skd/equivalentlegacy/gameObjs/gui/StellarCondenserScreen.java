package com.skd.equivalentlegacy.gameObjs.gui;

import com.skd.equivalentlegacy.gameObjs.StellarCondenserBalance;
import com.skd.equivalentlegacy.gameObjs.container.StellarCondenserContainer;
import com.skd.equivalentlegacy.utils.EMCHelper;
import com.skd.equivalentlegacy.utils.text.PELang;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class StellarCondenserScreen extends PEContainerScreen<StellarCondenserContainer> {

	private static final int PANEL_WIDTH = 260;
	private static final int PANEL_HEIGHT = 108;
	private static final int BAR_X = 8;
	private static final int BAR_Y = 20;
	private static final int BAR_WIDTH = 160;
	private static final int BAR_HEIGHT = 10;
	private static final int MINUTE_BAR_Y = 82;
	private static final int MINUTE_BAR_HEIGHT = 6;

	public StellarCondenserScreen(StellarCondenserContainer container, Inventory invPlayer, Component title) {
		super(container, invPlayer, title, PANEL_WIDTH, PANEL_HEIGHT);
	}

	@Override
	protected void extractLabels(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		peExtractLabels(graphics, mouseX, mouseY);
	}

	@Override
	protected void peExtractBackground(@NotNull GuiGraphicsExtractor graphics, float partialTicks, int mouseX, int mouseY) {
		PEGuiGraphics.drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);

		double emcRatio = PEGuiGraphics.ratio(menu.emc.get(), menu.condenser.getMaximumEmc());
		PEGuiGraphics.drawBar(graphics, leftPos + BAR_X, topPos + BAR_Y, BAR_WIDTH, BAR_HEIGHT, emcRatio, PEGuiGraphics.BAR_FILL_GOLD);

		double minuteRatio = PEGuiGraphics.ratio(menu.emcThisMinute.get(), menu.softCapPerMinute.get());
		PEGuiGraphics.drawBar(graphics, leftPos + BAR_X, topPos + MINUTE_BAR_Y, BAR_WIDTH, MINUTE_BAR_HEIGHT, minuteRatio,
				PEGuiGraphics.BAR_FILL_BLUE);
	}

	@Override
	protected void peExtractLabels(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		graphics.text(font, title, (imageWidth - font.width(title)) / 2, 6, PEGuiGraphics.LABEL_COLOR, false);
		graphics.text(font, PELang.GUI_EMC_STORED_MAX.translate(EMCHelper.formatEmc(menu.emc.get()),
				EMCHelper.formatEmc(menu.condenser.getMaximumEmc())), BAR_X, BAR_Y + BAR_HEIGHT + 2, PEGuiGraphics.LABEL_COLOR, false);
		graphics.text(font, PELang.GUI_OWNER.translate(getOwnerDisplayName(menu.ownerMost.get(), menu.ownerLeast.get())),
				8, 46, PEGuiGraphics.LABEL_COLOR, false);
		graphics.text(font, PELang.GUI_CAPTURE_RADIUS.translate(StellarCondenserBalance.RADIUS),
				8, 58, PEGuiGraphics.LABEL_COLOR, false);
		graphics.text(font, PELang.GUI_LAST_MINUTE.translate(EMCHelper.formatEmc(menu.emcThisMinute.get()),
				EMCHelper.formatEmc(menu.softCapPerMinute.get())), 8, 70, PEGuiGraphics.LABEL_COLOR, false);
	}
}
