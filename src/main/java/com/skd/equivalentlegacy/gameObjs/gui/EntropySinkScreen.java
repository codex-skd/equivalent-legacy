package com.skd.equivalentlegacy.gameObjs.gui;

import com.skd.equivalentlegacy.gameObjs.container.EntropySinkContainer;
import com.skd.equivalentlegacy.utils.EMCHelper;
import com.skd.equivalentlegacy.utils.text.PELang;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class EntropySinkScreen extends PEContainerScreen<EntropySinkContainer> {

	private static final int PANEL_WIDTH = 260;
	private static final int PANEL_HEIGHT = 176;
	private static final int INFO_X = 88;
	private static final int INFO_START_Y = 30;
	private static final int INFO_ROW_HEIGHT = 12;
	private static final int BAR_X = 8;
	private static final int BAR_Y = 6;
	private static final int BAR_WIDTH = 160;
	private static final int BAR_HEIGHT = 10;

	public EntropySinkScreen(EntropySinkContainer container, Inventory invPlayer, Component title) {
		super(container, invPlayer, title, PANEL_WIDTH, PANEL_HEIGHT);
	}

	@Override
	protected void extractLabels(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		peExtractLabels(graphics, mouseX, mouseY);
	}

	@Override
	protected void peExtractBackground(@NotNull GuiGraphicsExtractor graphics, float partialTicks, int mouseX, int mouseY) {
		PEGuiGraphics.drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {
				PEGuiGraphics.drawSlotFrame(graphics, leftPos + 26 + col * 18, topPos + 20 + row * 18);
			}
		}
		PEGuiGraphics.drawPlayerInventorySlots(graphics, leftPos + 8, topPos + 95);

		double emcRatio = PEGuiGraphics.ratio(menu.emc.get(), menu.sink.getMaximumEmc());
		PEGuiGraphics.drawBar(graphics, leftPos + BAR_X, topPos + BAR_Y, BAR_WIDTH, BAR_HEIGHT, emcRatio, PEGuiGraphics.BAR_FILL_GOLD);
	}

	@Override
	protected void peExtractLabels(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Component tierName = switch (menu.sink.getTier()) {
			case BASIC -> PELang.GUI_ENTROPY_SINK.translate();
			case DARK -> PELang.GUI_ENTROPY_SINK_DARK.translate();
			case RED -> PELang.GUI_ENTROPY_SINK_RED.translate();
		};

		graphics.text(font, PELang.GUI_EMC_STORED_MAX.translate(EMCHelper.formatEmc(menu.emc.get()),
				EMCHelper.formatEmc(menu.sink.getMaximumEmc())), INFO_X, BAR_Y + BAR_HEIGHT + 2, PEGuiGraphics.LABEL_COLOR, false);

		int y = INFO_START_Y;
		graphics.text(font, PELang.GUI_TIER.translate(tierName), INFO_X, y, PEGuiGraphics.LABEL_COLOR, false);
		y += INFO_ROW_HEIGHT;
		graphics.text(font, PELang.GUI_OWNER.translate(getOwnerDisplayName(menu.ownerMost.get(), menu.ownerLeast.get())),
				INFO_X, y, PEGuiGraphics.LABEL_COLOR, false);
		y += INFO_ROW_HEIGHT;
		graphics.text(font, PELang.GUI_BURN_RATE.translate(EMCHelper.formatEmc(menu.burnRate.get())),
				INFO_X, y, PEGuiGraphics.LABEL_COLOR, false);
		y += INFO_ROW_HEIGHT;
		graphics.text(font, PELang.GUI_MAX_ITEMS_PER_BURN.translate(menu.sink.getTier().getMaxItemsPerBurn()),
				INFO_X, y, PEGuiGraphics.LABEL_COLOR, false);
		y += INFO_ROW_HEIGHT;
		graphics.text(font, PELang.GUI_BURN_INTERVAL.translate(menu.sink.getTier().getBurnIntervalTicks()),
				INFO_X, y, PEGuiGraphics.LABEL_COLOR, false);

		graphics.text(font, playerInventoryTitle, 8, 83, PEGuiGraphics.LABEL_COLOR, false);
	}
}
