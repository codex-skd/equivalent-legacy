package com.skd.equivalentlegacy.utils;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntMaps;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import com.skd.equivalentlegacy.api.capabilities.PECapabilities;
import com.skd.equivalentlegacy.api.capabilities.block_entity.IEmcStorage.EmcAction;
import com.skd.equivalentlegacy.api.capabilities.item.IItemEmcHolder;
import com.skd.equivalentlegacy.api.proxy.IEMCProxy;
import com.skd.equivalentlegacy.config.EquivalentLegacyConfig;
import com.skd.equivalentlegacy.emc.FuelMapper;
import com.skd.equivalentlegacy.gameObjs.registries.PEDataComponentTypes;
import com.skd.equivalentlegacy.integration.IntegrationHelper;
import com.skd.equivalentlegacy.utils.text.ILangEntry;
import com.skd.equivalentlegacy.utils.text.PELang;
import net.minecraft.ChatFormatting;
import net.minecraft.util.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

/**
 * Helper class for EMC. Notice: Please try to keep methods tidy and alphabetically ordered. Thanks!
 */
public final class EMCHelper {

	//Only ever use a single decimal point for our formatter, because the majority of the time we are a whole number except for when we are abbreviating
	private static final NumberFormat EMC_FORMATTER = Util.make(NumberFormat.getInstance(), formatter -> formatter.setMaximumFractionDigits(1));

	public static <K> Object2IntMap<K> intMapOf(final K key, int value) {
		return Object2IntMaps.singleton(key, value);
	}

	public static <K> Object2IntMap<K> intMapOf(final K key, int value, final K key2, int value2) {
		Object2IntMap<K> intMap = new Object2IntArrayMap<>(2);
		intMap.put(key, value);
		intMap.put(key2, value2);
		return intMap;
	}

	public static <K> Object2IntMap<K> intMapOf(final K key, int value, final K key2, int value2, final K key3, int value3) {
		Object2IntMap<K> intMap = new Object2IntArrayMap<>(3);
		intMap.put(key, value);
		intMap.put(key2, value2);
		intMap.put(key3, value3);
		return intMap;
	}

	public static <K> Object2IntMap<K> intMapOf(final K key, int value, final K key2, int value2, final K key3, int value3, final K key4, int value4) {
		Object2IntMap<K> intMap = new Object2IntArrayMap<>(3);
		intMap.put(key, value);
		intMap.put(key2, value2);
		intMap.put(key3, value3);
		intMap.put(key4, value4);
		return intMap;
	}

	/**
	 * Consumes EMC from fuel items or Klein Stars Any extra EMC is discarded !!! To retain remainder EMC use ItemPE.consumeFuel()
	 *
	 * @implNote Order it tries to extract from is, Regalia Slots API, Offhand, main inventory
	 */
	public static long consumePlayerFuel(Player player, @Range(from = 0, to = Long.MAX_VALUE) long minFuel) {
		return consumePlayerFuel(player, minFuel, true);
	}

	public static long consumePlayerFuel(Player player, @Range(from = 0, to = Long.MAX_VALUE) long minFuel, boolean allowFuelItems) {
		if (player.isCreative() || minFuel == 0) {
			return minFuel;
		}
		ResourceHandler<ItemResource> curios = IntegrationHelper.getCurioItemHandler(player);
		if (curios != null) {
			for (int i = 0, slots = curios.size(); i < slots; i++) {
				long actualExtracted = tryExtract(ItemUtil.getStack(curios, i), minFuel);
				if (actualExtracted > 0) {
					player.containerMenu.broadcastChanges();
					return actualExtracted;
				}
			}
		}

		//Note: The implementation of this will iterate in the order: Main inventory, Armor, Offhand
		ResourceHandler<ItemResource> inv = ItemCapabilityHelper.getPlayerInventory(player);
		if (inv != null) {
			//Ensure that we have an item handler capability, because if for example the player is dead we will not
			Int2IntMap map = new Int2IntOpenHashMap();
			boolean metRequirement = false;
			long emcConsumed = 0;
			for (int i = 0, slots = inv.size(); i < slots; i++) {
				ItemStack stack = ItemUtil.getStack(inv, i);
				if (stack.isEmpty()) {
					continue;
				}
				long actualExtracted = tryExtract(stack, minFuel);
				if (actualExtracted > 0) { //Prioritize extracting from emc storage items
					player.containerMenu.broadcastChanges();
					return actualExtracted;
				} else if (allowFuelItems && !metRequirement && FuelMapper.isStackFuel(stack)) {
					//TODO: Should we be validating we simulate that we will be able to extract the stack and how much of it?
					long emc = IEMCProxy.INSTANCE.getValue(stack);
					int toRemove = Mth.ceil((double) (minFuel - emcConsumed) / emc);
					int actualRemoved = Math.min(stack.getCount(), toRemove);
					if (actualRemoved > 0) {
						map.put(i, actualRemoved);
						emcConsumed += emc * actualRemoved;
						metRequirement = emcConsumed >= minFuel;
					}
				}
			}
			if (metRequirement) {
				for (Iterator<Int2IntMap.Entry> iterator = Int2IntMaps.fastIterator(map); iterator.hasNext(); ) {
					Int2IntMap.Entry entry = iterator.next();
					//TODO: Should we be validating we were able to actually extract the items?
					ItemResource resource = inv.getResource(entry.getIntKey());
					try (Transaction tx = Transaction.openRoot()) {
						inv.extract(entry.getIntKey(), resource, entry.getIntValue(), tx);
						tx.commit();
					}
				}
				player.containerMenu.broadcastChanges();
				return emcConsumed;
			}
		}
		return -1;
	}

	private static long tryExtract(@NotNull ItemStack stack, long minFuel) {
		IItemEmcHolder emcHolder = stack.getCapability(PECapabilities.EMC_HOLDER_ITEM_CAPABILITY);
		if (emcHolder != null) {
			long simulatedExtraction = emcHolder.extractEmc(stack, minFuel, EmcAction.SIMULATE);
			if (simulatedExtraction >= minFuel) {
				return emcHolder.extractEmc(stack, simulatedExtraction, EmcAction.EXECUTE);
			}
		}
		return 0;
	}

	public static String formatEmc(Number emc) {
		return EMC_FORMATTER.format(emc);
	}

	public static String formatEmc(double emc) {
		return EMC_FORMATTER.format(emc);
	}

	public static String formatEmc(long emc) {
		return EMC_FORMATTER.format(emc);
	}

	@Range(from = 0, to = Long.MAX_VALUE)
	public static long getEmcSellValue(@Range(from = 0, to = Long.MAX_VALUE) long originalValue) {
		if (originalValue == 0) {
			return 0;
		}
		long emc = Mth.lfloor(originalValue * EquivalentLegacyConfig.server.difficulty.covalenceLoss.get());
		if (emc < 1) {
			if (EquivalentLegacyConfig.server.difficulty.covalenceLossRounding.get()) {
				emc = 1;
			} else {
				emc = 0;
			}
		}
		return emc;
	}

	public static Component getEmcTextComponent(long emc, int stackSize) {
		if (EquivalentLegacyConfig.server.difficulty.covalenceLoss.get() == 1.0) {
			ILangEntry prefix;
			String value;
			if (stackSize > 1) {
				prefix = PELang.EMC_STACK_TOOLTIP;
				value = formatEmc(BigInteger.valueOf(emc).multiply(BigInteger.valueOf(stackSize)));
			} else {
				prefix = PELang.EMC_TOOLTIP;
				value = formatEmc(emc);
			}
			return prefix.translateColored(ChatFormatting.YELLOW, ChatFormatting.WHITE, value);
		}
		//Sell enabled
		long emcSellValue = getEmcSellValue(emc);
		ILangEntry prefix;
		String value;
		String sell;
		if (stackSize > 1) {
			prefix = PELang.EMC_STACK_TOOLTIP_WITH_SELL;
			BigInteger bigIntStack = BigInteger.valueOf(stackSize);
			value = formatEmc(BigInteger.valueOf(emc).multiply(bigIntStack));
			sell = formatEmc(BigInteger.valueOf(emcSellValue).multiply(bigIntStack));
		} else {
			prefix = PELang.EMC_TOOLTIP_WITH_SELL;
			value = formatEmc(emc);
			sell = formatEmc(emcSellValue);
		}
		return prefix.translateColored(ChatFormatting.YELLOW, ChatFormatting.WHITE, value, ChatFormatting.BLUE, sell);
	}

	/**
	 * Builds the item tooltip lines: EMC, Fuel (only if a sell value exists), Condenser cost, and for stacks the totals of each.
	 */
	public static List<Component> getEmcTooltipLines(long emc, int stackSize) {
		boolean hasSell = EquivalentLegacyConfig.server.difficulty.covalenceLoss.get() != 1.0;
		long sellValue = getEmcSellValue(emc);
		List<Component> lines = new ArrayList<>(6);
		lines.add(PELang.EMC_TOOLTIP.translateColored(ChatFormatting.YELLOW, ChatFormatting.WHITE, formatEmc(emc)));
		if (hasSell) {
			lines.add(PELang.EMC_FUEL_TOOLTIP.translateColored(ChatFormatting.YELLOW, ChatFormatting.WHITE, formatEmc(sellValue)));
		}
		lines.add(PELang.EMC_CONDENSER_TOOLTIP.translateColored(ChatFormatting.YELLOW, ChatFormatting.WHITE, formatEmc(getCondenserCost(emc))));
		if (stackSize > 1) {
			BigInteger bigIntStack = BigInteger.valueOf(stackSize);
			lines.add(PELang.EMC_STACK_TOOLTIP.translateColored(ChatFormatting.YELLOW, ChatFormatting.WHITE, formatEmc(BigInteger.valueOf(emc).multiply(bigIntStack))));
			if (hasSell) {
				lines.add(PELang.EMC_STACK_FUEL_TOOLTIP.translateColored(ChatFormatting.YELLOW, ChatFormatting.WHITE, formatEmc(BigInteger.valueOf(sellValue).multiply(bigIntStack))));
			}
			lines.add(PELang.EMC_STACK_CONDENSER_TOOLTIP.translateColored(ChatFormatting.YELLOW, ChatFormatting.WHITE, formatEmc(getCondenserCostTotal(emc, stackSize))));
		}
		return lines;
	}

	/**
	 * EMC the Condenser needs to produce a single item. Same expression as CondenserBlockEntity.
	 */
	@Range(from = 0, to = Long.MAX_VALUE)
	public static long getCondenserCost(@Range(from = 0, to = Long.MAX_VALUE) long emc) {
		return (long) (emc * BalanceHelper.condenserCostMultiplier());
	}

	/**
	 * Total condenser cost of a stack, truncated the same way as the (long) cast in getCondenserCost.
	 */
	public static BigInteger getCondenserCostTotal(@Range(from = 0, to = Long.MAX_VALUE) long emc, int stackSize) {
		return BigDecimal.valueOf(emc).multiply(BigDecimal.valueOf(stackSize)).multiply(BigDecimal.valueOf(BalanceHelper.condenserCostMultiplier())).setScale(0, RoundingMode.DOWN).toBigInteger();
	}

	@Range(from = 0, to = Long.MAX_VALUE)
	public static long getEMCPerDurability(ItemStack stack) {
		if (stack.isEmpty()) {
			return 0;
		} else if (stack.isDamageableItem()) {
			ItemStack stackCopy = stack.copy();
			stackCopy.setDamageValue(0);
			long emc = (long) Math.ceil(IEMCProxy.INSTANCE.getValue(stackCopy) / (double) stack.getMaxDamage());
			return Math.max(emc, 1);
		}
		return 1;
	}

	/**
	 * Adds the given amount to the amount of unprocessed EMC the stack has. The amount returned should be used for figuring out how much EMC actually gets removed. While
	 * the remaining fractional EMC will be stored in UnprocessedEMC.
	 *
	 * @param stack  The stack to set the UnprocessedEMC tag to.
	 * @param amount The partial amount of EMC to add with the current UnprocessedEMC
	 *
	 * @return The amount of non fractional EMC no longer being stored in UnprocessedEMC.
	 */
	public static long removeFractionalEMC(ItemStack stack, double amount) {
		double unprocessedEMC = stack.getOrDefault(PEDataComponentTypes.UNPROCESSED_EMC, 0.0);
		unprocessedEMC += amount;
		long toRemove = (long) unprocessedEMC;
		unprocessedEMC -= toRemove;
		stack.set(PEDataComponentTypes.UNPROCESSED_EMC, unprocessedEMC);
		return toRemove;
	}
}