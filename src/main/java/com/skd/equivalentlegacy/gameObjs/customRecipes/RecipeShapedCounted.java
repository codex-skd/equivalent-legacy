package com.skd.equivalentlegacy.gameObjs.customRecipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.skd.equivalentlegacy.gameObjs.registries.PERecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RecipeShapedCounted implements CraftingRecipe {

	public static final MapCodec<RecipeShapedCounted> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.STRING.optionalFieldOf("group", "").forGetter(RecipeShapedCounted::getGroup),
			CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC).forGetter(RecipeShapedCounted::category),
			Codec.unboundedMap(Codec.STRING.xmap(value -> value.charAt(0), String::valueOf), CountedIngredient.CODEC)
					.fieldOf("key").forGetter(RecipeShapedCounted::key),
			Codec.STRING.listOf().fieldOf("pattern").forGetter(RecipeShapedCounted::patternStrings),
			ItemStack.CODEC.fieldOf("result").forGetter(RecipeShapedCounted::result),
			Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(RecipeShapedCounted::showNotification)
	).apply(instance, RecipeShapedCounted::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, RecipeShapedCounted> STREAM_CODEC = new StreamCodec<>() {
		@Override
		public RecipeShapedCounted decode(RegistryFriendlyByteBuf buffer) {
			String group = buffer.readUtf();
			CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
			int keySize = buffer.readVarInt();
			Map<Character, CountedIngredient> key = new HashMap<>();
			for (int i = 0; i < keySize; i++) {
				char symbol = buffer.readChar();
				Ingredient ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
				key.put(symbol, new CountedIngredient(ingredient, buffer.readVarInt()));
			}
			List<String> patternStrings = new ArrayList<>();
			int patternSize = buffer.readVarInt();
			for (int i = 0; i < patternSize; i++) {
				patternStrings.add(buffer.readUtf());
			}
			ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
			boolean showNotification = buffer.readBoolean();
			return new RecipeShapedCounted(group, category, key, patternStrings, result, showNotification);
		}

		@Override
		public void encode(RegistryFriendlyByteBuf buffer, RecipeShapedCounted recipe) {
			buffer.writeUtf(recipe.getGroup());
			buffer.writeEnum(recipe.category());
			buffer.writeVarInt(recipe.key.size());
			for (Map.Entry<Character, CountedIngredient> entry : recipe.key.entrySet()) {
				buffer.writeChar(entry.getKey());
				Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, entry.getValue().ingredient());
				buffer.writeVarInt(entry.getValue().count());
			}
			buffer.writeVarInt(recipe.patternStrings.size());
			for (String pattern : recipe.patternStrings) {
				buffer.writeUtf(pattern);
			}
			ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
			buffer.writeBoolean(recipe.showNotification);
		}
	};

	private final ShapedRecipe internal;
	private final Map<Character, CountedIngredient> key;
	private final List<String> patternStrings;
	private final ItemStack result;
	private final boolean showNotification;
	private final List<CountedIngredient> grid;
	private final int patternWidth;
	private final int patternHeight;

	private RecipeShapedCounted(String group, CraftingBookCategory category, Map<Character, CountedIngredient> key, List<String> patternStrings,
			ItemStack result, boolean showNotification) {
		this.key = key;
		this.patternStrings = patternStrings;
		this.result = result;
		this.showNotification = showNotification;
		this.patternWidth = patternStrings.get(0).length();
		this.patternHeight = patternStrings.size();
		this.grid = buildGrid(key, patternStrings);
		Map<Character, Ingredient> keyIngredients = new HashMap<>();
		for (Map.Entry<Character, CountedIngredient> entry : key.entrySet()) {
			keyIngredients.put(entry.getKey(), entry.getValue().ingredient());
		}
		this.internal = new ShapedRecipe(group, category, ShapedRecipePattern.of(keyIngredients, patternStrings), result, showNotification);
	}

	public Map<Character, CountedIngredient> key() {
		return key;
	}

	public List<String> patternStrings() {
		return patternStrings;
	}

	public ItemStack result() {
		return result;
	}

	private static List<CountedIngredient> buildGrid(Map<Character, CountedIngredient> key, List<String> patternStrings) {
		int width = patternStrings.get(0).length();
		List<CountedIngredient> grid = new ArrayList<>(width * patternStrings.size());
		for (String row : patternStrings) {
			for (int x = 0; x < width; x++) {
				char symbol = x < row.length() ? row.charAt(x) : ' ';
				grid.add(symbol == ' ' ? null : key.get(symbol));
			}
		}
		return grid;
	}

	@Override
	public boolean matches(@NotNull CraftingInput input, @NotNull Level level) {
		return findMatch(input) != null;
	}

	@Nullable
	private int[] findMatch(CraftingInput input) {
		int width = input.width();
		int height = input.height();
		if (width < patternWidth || height < patternHeight) {
			return null;
		}
		for (int offsetY = 0; offsetY <= height - patternHeight; offsetY++) {
			for (int offsetX = 0; offsetX <= width - patternWidth; offsetX++) {
				if (matchesAt(input, offsetX, offsetY)) {
					return new int[]{offsetX, offsetY};
				}
			}
		}
		return null;
	}

	private boolean matchesAt(CraftingInput input, int offsetX, int offsetY) {
		int width = input.width();
		for (int y = 0; y < patternHeight; y++) {
			for (int x = 0; x < patternWidth; x++) {
				CountedIngredient counted = grid.get(y * patternWidth + x);
				ItemStack stack = input.items().get((offsetY + y) * width + offsetX + x);
				if (counted == null) {
					if (!stack.isEmpty()) {
						return false;
					}
				} else if (stack.getCount() < counted.count() || !counted.ingredient().test(stack)) {
					return false;
				}
			}
		}
		return true;
	}

	@NotNull
	@Override
	public NonNullList<ItemStack> getRemainingItems(@NotNull CraftingInput input) {
		NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
		int[] match = findMatch(input);
		if (match == null) {
			return remaining;
		}
		int width = input.width();
		for (int y = 0; y < patternHeight; y++) {
			for (int x = 0; x < patternWidth; x++) {
				CountedIngredient counted = grid.get(y * patternWidth + x);
				if (counted == null) {
					continue;
				}
				int index = (match[1] + y) * width + match[0] + x;
				ItemStack stack = input.items().get(index);
				int required = counted.count();
				int originalCount = stack.getCount();
				// Vanilla's ResultSlot removes exactly one item from each slot after this method returns.
				// Remaining items can only add items back, so shrink the live stack by (required - 1) here
				// as a side effect; the final removeItem(slot, 1) then consumes exactly `required` items.
				if (required > 1) {
					stack.shrink(required - 1);
				}
				// Only leave a real crafting remainder when the slot is fully consumed by this craft.
				if (originalCount == required) {
					ItemStack remainder = stack.getItem().getCraftingRemainingItem(stack);
					if (!remainder.isEmpty()) {
						remaining.set(index, remainder.copy());
					}
				}
			}
		}
		return remaining;
	}

	@NotNull
	@Override
	public ItemStack assemble(@NotNull CraftingInput input, @NotNull HolderLookup.Provider registryAccess) {
		return internal.assemble(input, registryAccess);
	}

	@NotNull
	@Override
	public CraftingBookCategory category() {
		return internal.category();
	}

	@NotNull
	@Override
	public String getGroup() {
		return internal.getGroup();
	}

	@Override
	public boolean isSpecial() {
		return internal.isSpecial();
	}

	@Override
	public boolean showNotification() {
		return showNotification;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return internal.canCraftInDimensions(width, height);
	}

	@NotNull
	@Override
	public ItemStack getResultItem(@NotNull HolderLookup.Provider registryAccess) {
		return internal.getResultItem(registryAccess);
	}

	@NotNull
	@Override
	public NonNullList<Ingredient> getIngredients() {
		return internal.getIngredients();
	}

	@NotNull
	@Override
	public ItemStack getToastSymbol() {
		return internal.getToastSymbol();
	}

	@Override
	public boolean isIncomplete() {
		return internal.isIncomplete();
	}

	@NotNull
	@Override
	public RecipeSerializer<? extends CraftingRecipe> getSerializer() {
		return PERecipeSerializers.SHAPED_COUNTED.get();
	}

	public record CountedIngredient(Ingredient ingredient, int count) {

		public static final Codec<CountedIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Ingredient.CODEC.fieldOf("ingredient").forGetter(CountedIngredient::ingredient),
				Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(CountedIngredient::count)
		).apply(instance, CountedIngredient::new));
	}
}
