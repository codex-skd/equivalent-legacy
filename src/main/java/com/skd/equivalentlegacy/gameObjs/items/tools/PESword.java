package com.skd.equivalentlegacy.gameObjs.items.tools;

import java.util.List;
import java.util.function.Consumer;
import com.skd.equivalentlegacy.api.capabilities.item.IExtraFunction;
import com.skd.equivalentlegacy.api.capabilities.item.IItemCharge;
import com.skd.equivalentlegacy.gameObjs.IMatterType;
import com.skd.equivalentlegacy.gameObjs.PETags;
import com.skd.equivalentlegacy.gameObjs.items.IBarHelper;
import com.skd.equivalentlegacy.gameObjs.items.IHasConditionalAttributes;
import com.skd.equivalentlegacy.gameObjs.items.ItemPE;
import com.skd.equivalentlegacy.gameObjs.registries.PEDataComponentTypes;
import com.skd.equivalentlegacy.utils.BalanceHelper;
import com.skd.equivalentlegacy.utils.ClientKeyHelper;
import com.skd.equivalentlegacy.utils.PEKeybind;
import com.skd.equivalentlegacy.utils.PlayerHelper;
import com.skd.equivalentlegacy.utils.ToolHelper;
import com.skd.equivalentlegacy.utils.text.PELang;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import org.jetbrains.annotations.NotNull;

public class PESword extends ItemPE implements IExtraFunction, IItemCharge, IBarHelper, IHasConditionalAttributes {

	private final IMatterType matterType;
	private final int numCharges;

	public PESword(IMatterType matterType, int numCharges, int damage, Properties props) {
		super(props.attributes(PETool.createAttributes(matterType, damage, -2.4F))
				.component(DataComponents.TOOL, new Tool(List.of(
						Tool.Rule.deniesDrops(PETool.blockTag(matterType.getIncorrectBlocksForDrops())),
						Tool.Rule.minesAndDrops(PETool.blockTag(PETags.Blocks.MINEABLE_WITH_PE_SWORD), matterType.getSpeed()),
						Tool.Rule.overrideSpeed(PETool.blockTag(BlockTags.SWORD_EFFICIENT), 1.5F)
				), 1.0F, 2, true))
				.component(PEDataComponentTypes.CHARGE, 0)
				.component(PEDataComponentTypes.STORED_EMC, 0L)
				.enchantable(matterType.getEnchantmentValue())
		);
		this.matterType = matterType;
		this.numCharges = numCharges;
	}

	@Override
	public <T extends LivingEntity> int damageItem(@NotNull ItemStack stack, int amount, T entity, @NotNull Consumer<ItemStack> onBroken) {
		return BalanceHelper.infiniteDurability() ? 0 : amount;
	}

	@Override
	public boolean isBarVisible(@NotNull ItemStack stack) {
		return true;
	}

	@Override
	public float getWidthForBar(ItemStack stack) {
		return 1 - getChargePercent(stack);
	}

	@Override
	public int getBarWidth(@NotNull ItemStack stack) {
		return getScaledBarWidth(stack);
	}

	@Override
	public int getBarColor(@NotNull ItemStack stack) {
		return getColorForBar(stack);
	}

	@Override
	public float getDestroySpeed(@NotNull ItemStack stack, @NotNull BlockState state) {
		Tool tool = stack.get(DataComponents.TOOL);
		float base = tool != null ? tool.getMiningSpeed(state) : 1.0F;
		return ToolHelper.getDestroySpeed(base, matterType, getCharge(stack));
	}

	@Override
	public int getNumCharges(@NotNull ItemStack stack) {
		return numCharges;
	}

	@Override
	public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context, @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip, @NotNull TooltipFlag flags) {
		super.appendHoverText(stack, context, display, tooltip, flags);
		tooltip.accept(PELang.TOOLTIP_CHARGE.translate(ClientKeyHelper.getKeyName(PEKeybind.CHARGE)));
	}

	@Override
	public void hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity damaged, @NotNull LivingEntity damager) {
		ToolHelper.attackWithCharge(stack, damaged, damager, 1.0F);
	}

	@NotNull
	@Override
	public AABB getSweepHitBox(@NotNull ItemStack stack, @NotNull Player player, @NotNull Entity target) {
		int charge = getCharge(stack);
		return target.getBoundingBox().inflate(charge, charge / 4D, charge);
	}

	@Override
	public boolean doExtraFunction(@NotNull Player player, @NotNull ItemStack stack, InteractionHand hand) {
		if (player.getAttackStrengthScale(0F) == 1) {
			ToolHelper.attackAOE(stack, player, slayAll(stack), (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE), 0, hand);
			PlayerHelper.resetCooldown(player);
			return true;
		}
		return false;
	}

	protected boolean slayAll(@NotNull ItemStack stack) {
		return false;
	}

	@Override
	public void adjustAttributes(ItemAttributeModifierEvent event) {
		ToolHelper.applyChargeAttributes(event);
	}
}
