package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.recipe.GrindingRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.function.Supplier;

/** Custom recipe types and serializers for LivestockCraft. */
public final class ModRecipes {

	public static final Supplier<RecipeType<GrindingRecipe>> GRINDING_TYPE = LivestockCraft.xplat().register(
		BuiltInRegistries.RECIPE_TYPE,
		"grinding",
		() -> new RecipeType<>() {
			@Override
			public String toString() {
				return LivestockCraft.id("grinding").toString();
			}
		}
	);

	public static final Supplier<RecipeSerializer<GrindingRecipe>> GRINDING_SERIALIZER = LivestockCraft.xplat().register(
		BuiltInRegistries.RECIPE_SERIALIZER,
		"grinding",
		GrindingRecipe.Serializer::new
	);

	private ModRecipes() {
	}

	/** Loads this class, which registers its recipe types and serializers. */
	public static void init() {
		// Registration happens in the static initializers above.
	}
}
