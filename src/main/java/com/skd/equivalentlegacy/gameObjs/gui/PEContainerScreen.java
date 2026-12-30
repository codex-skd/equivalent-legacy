package com.skd.equivalentlegacy.gameObjs.gui;

import java.util.UUID;
import com.skd.equivalentlegacy.utils.text.PELang;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.NotNull;

public abstract class PEContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {

	public boolean switchingToJEI;

	public PEContainerScreen(T container, Inventory invPlayer, Component title) {
		super(container, invPlayer, title);
	}

	public PEContainerScreen(T container, Inventory invPlayer, Component title, int imageWidth, int imageHeight) {
		super(container, invPlayer, title);
		this.imageWidth = imageWidth;
		this.imageHeight = imageHeight;
	}

	@Override
	public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		super.render(graphics, mouseX, mouseY, partialTicks);
		this.renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderBg(@NotNull GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
		peExtractBackground(graphics, partialTicks, mouseX, mouseY);
	}

	protected void peExtractBackground(@NotNull GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
	}

	@Override
	protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
		peExtractLabels(graphics, mouseX, mouseY);
	}

	protected void peExtractLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
	}

	@Override
	public void removed() {
		if (!switchingToJEI) {
			super.removed();
		}
	}

	@Override
	public void init() {
		switchingToJEI = false;
		super.init();
	}

	protected static Component getOwnerDisplayName(long mostSignificantBits, long leastSignificantBits) {
		if (mostSignificantBits == 0 && leastSignificantBits == 0) {
			return PELang.GUI_OWNER_UNKNOWN.translate();
		}
		UUID owner = new UUID(mostSignificantBits, leastSignificantBits);
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level != null) {
			Player player = minecraft.level.getPlayerByUUID(owner);
			if (player != null) {
				return Component.literal(player.getGameProfile().getName());
			}
		}
		if (minecraft.getConnection() != null) {
			PlayerInfo info = minecraft.getConnection().getPlayerInfo(owner);
			if (info != null) {
				return Component.literal(info.getProfile().getName());
			}
		}
		return PELang.GUI_OWNER_UNKNOWN.translate();
	}
}
