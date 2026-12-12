package fr.noltox.livestockcraft.recipe;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.noltox.livestockcraft.registry.ModBlocks;
import fr.noltox.livestockcraft.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Data-driven recipe processed by the Meat Grinder block.
 *
 * @param ingredient   input item or tag accepted by the grinder
 * @param result       output stack produced per operation
 * @param grindingTime processing duration in ticks (20 ticks = 1 second)
 */
public record GrindingRecipe(Ingredient ingredient, ItemStack result, int grindingTime) implements Recipe<SingleRecipeInput> {

	/** Default grinding duration: 1.5 seconds (30 ticks). */
	public static final int DEFAULT_GRINDING_TIME = 30;

	// No recipe book category for this type: without this, the client logs "Unknown recipe category" per recipe.
	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public boolean matches(SingleRecipeInput input, Level level) {
		return ingredient.test(input.item());
	}

	@Override
	public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
		return result.copy();
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return true;
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider registries) {
		return result.copy();
	}

	@Override
	public NonNullList<Ingredient> getIngredients() {
		return NonNullList.of(Ingredient.EMPTY, ingredient);
	}

	@Override
	public ItemStack getToastSymbol() {
		return new ItemStack(ModBlocks.MEAT_GRINDER.get());
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return ModRecipes.GRINDING_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType() {
		return ModRecipes.GRINDING_TYPE.get();
	}

	/** Codec and network stream codec for {@link GrindingRecipe}. */
	public static final class Serializer implements RecipeSerializer<GrindingRecipe> {

		public static final MapCodec<GrindingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(GrindingRecipe::ingredient),
			// The grinder's slots hold one item, so a larger result would never fit and the grinder would stall.
			ItemStack.STRICT_CODEC.validate(stack -> stack.getCount() == 1
					? DataResult.success(stack)
					: DataResult.error(() -> "Grinding result count must be 1, got " + stack.getCount()))
				.fieldOf("result").forGetter(GrindingRecipe::result),
			ExtraCodecs.POSITIVE_INT.optionalFieldOf("grinding_time", DEFAULT_GRINDING_TIME)
				.forGetter(GrindingRecipe::grindingTime)
		).apply(instance, GrindingRecipe::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, GrindingRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC,
			GrindingRecipe::ingredient,
			ItemStack.STREAM_CODEC,
			GrindingRecipe::result,
			ByteBufCodecs.VAR_INT,
			GrindingRecipe::grindingTime,
			GrindingRecipe::new
		);

		@Override
		public MapCodec<GrindingRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, GrindingRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
