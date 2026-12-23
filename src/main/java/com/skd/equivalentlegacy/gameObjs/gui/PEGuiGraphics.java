package com.skd.equivalentlegacy.gameObjs.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public final class PEGuiGraphics {

	private static final int DEFAULT_TEXTURE_SIZE = 256;
	/** MC 26.1 requires non-zero alpha; {@code 0x404040} is invisible. */
	public static final int LABEL_COLOR = 0xFF404040;

	public static final int PANEL_BORDER_DARK = 0xFF373737;
	public static final int PANEL_BACKGROUND = 0xFFC6C6C6;
	public static final int PANEL_BEVEL_LIGHT = 0xFFFFFFFF;
	public static final int PANEL_BEVEL_DARK = 0xFF555555;
	public static final int SLOT_DARK = 0xFF373737;
	public static final int SLOT_LIGHT = 0xFFFFFFFF;
	public static final int SLOT_BACKGROUND = 0xFF8B8B8B;
	public static final int BAR_TROUGH = 0xFF1E1E1E;
	public static final int BAR_FILL_GOLD = 0xFFE8B93A;
	public static final int BAR_FILL_BLUE = 0xFF5AA9E6;

	private PEGuiGraphics() {
	}

	public static void blit(@NotNull GuiGraphicsExtractor graphics, @NotNull Identifier texture, int x, int y, int u, int v, int width, int height) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, DEFAULT_TEXTURE_SIZE, DEFAULT_TEXTURE_SIZE);
	}

	public static void blit(@NotNull GuiGraphicsExtractor graphics, @NotNull Identifier texture, int x, int y, int u, int v, int width, int height,
			int textureWidth, int textureHeight) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight);
	}

	public static void drawPanel(@NotNull GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
		if (width <= 0 || height <= 0) {
			return;
		}
		graphics.fill(x, y, x + width, y + height, PANEL_BORDER_DARK);
		if (width <= 2 || height <= 2) {
			return;
		}
		graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, PANEL_BACKGROUND);
		graphics.fill(x + 1, y + 1, x + width - 1, y + 2, PANEL_BEVEL_LIGHT);
		graphics.fill(x + 1, y + 1, x + 2, y + height - 1, PANEL_BEVEL_LIGHT);
		graphics.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, PANEL_BEVEL_DARK);
		graphics.fill(x + width - 2, y + 1, x + width - 1, y + height - 1, PANEL_BEVEL_DARK);
	}

	/** Draws an 18x18 sunken slot frame for a slot whose item coordinate is {@code slotX, slotY}. */
	public static void drawSlotFrame(@NotNull GuiGraphicsExtractor graphics, int slotX, int slotY) {
		graphics.fill(slotX - 1, slotY - 1, slotX + 17, slotY + 17, SLOT_DARK);
		graphics.fill(slotX, slotY, slotX + 16, slotY + 16, SLOT_BACKGROUND);
		graphics.fill(slotX - 1, slotY + 16, slotX + 17, slotY + 17, SLOT_LIGHT);
		graphics.fill(slotX + 16, slotY - 1, slotX + 17, slotY + 17, SLOT_LIGHT);
	}

	/** Draws the player inventory slot frames matching {@code PEContainer.addPlayerInventory(xStart, yStart)}. */
	public static void drawPlayerInventorySlots(@NotNull GuiGraphicsExtractor graphics, int xStart, int yStart) {
		int slotSize = 18;
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				drawSlotFrame(graphics, xStart + col * slotSize, yStart + row * slotSize);
			}
		}
		int hotbarY = yStart + slotSize * 3 + 4;
		for (int col = 0; col < 9; col++) {
			drawSlotFrame(graphics, xStart + col * slotSize, hotbarY);
		}
	}

	public static double ratio(long value, long max) {
		if (max <= 0 || value <= 0) {
			return 0.0D;
		}
		return Math.max(0.0D, Math.min(1.0D, (double) value / (double) max));
	}

	public static void drawBar(@NotNull GuiGraphicsExtractor graphics, int x, int y, int width, int height, double ratio, int fillColor) {
		if (width <= 0 || height <= 0) {
			return;
		}
		graphics.fill(x, y, x + width, y + height, PANEL_BORDER_DARK);
		if (width <= 2 || height <= 2) {
			return;
		}
		graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, BAR_TROUGH);
		double clamped = Double.isNaN(ratio) ? 0.0D : Math.max(0.0D, Math.min(1.0D, ratio));
		int filled = (int) Math.round((double) (width - 2) * clamped);
		if (filled > 0) {
			graphics.fill(x + 1, y + 1, x + 1 + filled, y + height - 1, fillColor);
		}
	}
}
