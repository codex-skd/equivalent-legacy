package com.skd.equivalentlegacy.gameObjs.items;

import java.util.function.Consumer;
import java.util.function.IntSupplier;
import com.skd.equivalentlegacy.config.EquivalentLegacyConfig;
import com.skd.equivalentlegacy.utils.BalanceHelper;
import com.skd.equivalentlegacy.utils.text.PELang;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.NotNull;

public class RepairTalisman extends AbstractRepairTalisman {

	public RepairTalisman(Properties props) {
		super(props);
	}

	@Override
	protected IntSupplier getPlayerCooldown() {
		return EquivalentLegacyConfig.server.cooldown.player.basicRepair;
	}

	@Override
	protected IntSupplier getPedestalCooldown() {
		return EquivalentLegacyConfig.server.cooldown.pedestal.basicRepair;
	}

	@Override
	protected long emcPerDurability() {
		return 0L;
	}

	@Override
	protected PELang getPedestalDescriptionLine() {
		return PELang.PEDESTAL_REPAIR_TALISMAN_1;
	}

	@Override
	public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context, @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip, @NotNull TooltipFlag flags) {
		super.appendHoverText(stack, context, display, tooltip, flags);
		tooltip.accept(PELang.TOOLTIP_REPAIR_1.translate());
		appendPlayerCooldownTooltip(context.tickRate(), tooltip);
		if (BalanceHelper.requireCurio()) {
			tooltip.accept(PELang.TOOLTIP_REPAIR_3.translate());
		}
	}
}
