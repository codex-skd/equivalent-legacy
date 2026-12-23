package com.skd.equivalentlegacy.emc.mappers;

import java.util.HashSet;
import java.util.Set;
import com.skd.equivalentlegacy.ELCore;
import com.skd.equivalentlegacy.api.mapper.EMCMapper;
import com.skd.equivalentlegacy.api.mapper.IEMCMapper;
import com.skd.equivalentlegacy.api.mapper.collector.IMappingCollector;
import com.skd.equivalentlegacy.api.nss.NSSFluid;
import com.skd.equivalentlegacy.api.nss.NSSItem;
import com.skd.equivalentlegacy.api.nss.NormalizedSimpleStack;
import com.skd.equivalentlegacy.config.PEConfigTranslations;
import com.skd.equivalentlegacy.emc.MappingHelper;
import com.skd.equivalentlegacy.utils.EMCHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidType;

@EMCMapper
public class BrewingMapper implements IEMCMapper<NormalizedSimpleStack, Long> {

	@Override
	public void addMappings(IMappingCollector<NormalizedSimpleStack, Long> mapper, ReloadableServerResources serverResources,
			HolderLookup.Provider registryAccess, ResourceManager resourceManager) {
		//Add conversion for empty bottle + water to water bottle
		mapper.addConversion(1, NSSItem.createItem(PotionContents.createItemStack(Items.POTION, Potions.WATER)), EMCHelper.intMapOf(
				NSSItem.createItem(Items.GLASS_BOTTLE), 1,
				NSSFluid.createTag(FluidTags.WATER), FluidType.BUCKET_VOLUME / 3
		));

		int recipeCount = 0;
		//26.3 moved brewing to a vanilla recipe type (RecipeType.BREWING) instead of the removed PotionBrewing class
		for (RecipeHolder<?> holder : serverResources.getRecipeManager().getRecipes()) {
			if (!(holder.value() instanceof BrewingRecipe brewingRecipe)) {
				continue;
			}
			ItemStack[] validInputs = getMatchingStacks(brewingRecipe.getInput().ingredient());
			ItemStack[] validReagents = getMatchingStacks(brewingRecipe.getReagent().ingredient());
			if (validInputs == null || validReagents == null) {
				//Skip brewing recipes that we are not able to process such as ones using tags,
				// as tags don't exist when the brewing recipe is being defined
				continue;
			}
			ItemStack output = brewingRecipe.getOutput().create();
			NormalizedSimpleStack nssOut = NSSItem.createItem(output);
			for (ItemStack validInput : validInputs) {
				NormalizedSimpleStack nssInput = NSSItem.createItem(validInput);
				for (ItemStack validReagent : validReagents) {
					//Add the conversion, 3 input + x reagent = 3 y output as strictly speaking the only one of the three parts
					// in the recipe that are required to be one in stack size is the input
					mapper.addConversion(3 * output.getCount(), nssOut, EMCHelper.intMapOf(
							nssInput, 3,
							NSSItem.createItem(validReagent), validReagent.getCount()
					));
					recipeCount++;
				}
			}
		}

		ELCore.debugLog("{} Statistics:", getName());
		ELCore.debugLog("Found {} Brewing Recipes", recipeCount);
	}

	@Override
	public String getName() {
		return PEConfigTranslations.MAPPING_BREWING_MAPPER.title();
	}

	@Override
	public String getTranslationKey() {
		return PEConfigTranslations.MAPPING_BREWING_MAPPER.getTranslationKey();
	}

	@Override
	public String getDescription() {
		return PEConfigTranslations.MAPPING_BREWING_MAPPER.tooltip();
	}

	private static ItemStack[] getMatchingStacks(Ingredient ingredient) {
		return MappingHelper.getMatchingStacks(ingredient, Identifier.withDefaultNamespace("brewing"));
	}
}
