package com.skd.equivalentlegacy.events;

import java.util.EnumSet;
import java.util.Set;
import com.skd.equivalentlegacy.ELCore;
import com.skd.equivalentlegacy.api.capabilities.IAlchBagProvider;
import com.skd.equivalentlegacy.api.capabilities.PECapabilities;
import com.skd.equivalentlegacy.api.capabilities.item.IAlchBagItem;
import com.skd.equivalentlegacy.gameObjs.container.AlchBagContainer;
import com.skd.equivalentlegacy.gameObjs.items.AlchemicalBag;
import com.skd.equivalentlegacy.gameObjs.items.IFireProtector;
import com.skd.equivalentlegacy.handlers.InternalAbilities;
import com.skd.equivalentlegacy.utils.BalanceHelper;
import com.skd.equivalentlegacy.utils.LevelHelper;
import com.skd.equivalentlegacy.utils.PlayerHelper;
import net.minecraft.server.level.ServerPlayer;
import com.skd.equivalentlegacy.utils.ItemHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

@EventBusSubscriber(modid = ELCore.MODID)
public class TickEvents {

	@SubscribeEvent
	public static void levelTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel level)) {
			return;
		}
		long time = level.getDefaultClockTime();
		if (time < 0 || time > Long.MAX_VALUE - 1000L) {
			LevelHelper.setDefaultClockTime(level, Math.floorMod(time, 24000L));
		}
	}

	@SubscribeEvent
	public static void playerTick(PlayerTickEvent.Post event) {
		Player player = event.getEntity();
		IAlchBagProvider provider = player.getCapability(PECapabilities.ALCH_BAG_CAPABILITY);
		if (provider != null) {
			Set<DyeColor> colorsChanged = EnumSet.noneOf(DyeColor.class);
			for (DyeColor color : getBagColorsPresent(player)) {
				ResourceHandler<ItemResource> inv = provider.getBag(color);
				for (int i = 0, slots = inv.size(); i < slots; i++) {
					ItemStack current = ItemUtil.getStack(inv, i);
					IAlchBagItem alchBagItem = current.getCapability(PECapabilities.ALCH_BAG_ITEM_CAPABILITY);
					if (alchBagItem != null && alchBagItem.updateInAlchBag(inv, player, current)) {
						colorsChanged.add(color);
					}
				}
			}

			if (player instanceof ServerPlayer serverPlayer) {
				//Only sync for when it ticks on the server
				if (serverPlayer.containerMenu instanceof AlchBagContainer container && serverPlayer.getItemInHand(container.hand).getItem() instanceof AlchemicalBag bag) {
					// Do not sync if this color is open, the container system does it for us and we'll stay out of its way.
					colorsChanged.remove(bag.color);
				}
				provider.sync(serverPlayer, colorsChanged);
			}
		}

		InternalAbilities.tick(player);
		if (!player.level().isClientSide()) {
			if (player.isOnFire() && shouldPlayerResistFire(player)) {
				player.clearFire();
			}
		}
	}

	public static boolean shouldPlayerResistFire(Player player) {
		if (!BalanceHelper.fireImmunityEnabled() || !BalanceHelper.isAbilityAllowed(player.level())) {
			return false;
		}
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			if (!slot.isArmor()) {
				continue;
			}
			ItemStack stack = player.getItemBySlot(slot);
			if (!stack.isEmpty() && stack.getItem() instanceof IFireProtector protector && protector.canProtectAgainstFire(stack, player)) {
				return true;
			}
		}
		return PlayerHelper.checkHotbarCurios(player, (p, stack) -> stack.getItem() instanceof IFireProtector protector && protector.canProtectAgainstFire(stack, p));
	}

	private static Set<DyeColor> getBagColorsPresent(Player player) {
		Set<DyeColor> bagsPresent = EnumSet.noneOf(DyeColor.class);
		for (ItemStack stack : ItemHelper.getInventoryStacks(player.getInventory())) {
			if (!stack.isEmpty() && stack.getItem() instanceof AlchemicalBag bag) {
				bagsPresent.add(bag.color);
			}
		}
		return bagsPresent;
	}
}