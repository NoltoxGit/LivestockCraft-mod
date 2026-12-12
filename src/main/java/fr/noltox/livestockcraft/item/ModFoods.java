package fr.noltox.livestockcraft.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Food definitions for LivestockCraft meats.
 * <p>
 * {@link FoodSpec} values live separately from Minecraft's {@link FoodProperties} so pure unit tests can verify balance
 * invariants without bootstrapping registries.
 */
public final class ModFoods {

	/** Pure balance values for a food item, decoupled from Minecraft registries. */
	public record FoodSpec(int nutrition, float saturationModifier, float eatSeconds, int regenerationTicks) {
		public static final FoodSpec TOUGH_BEEF = new FoodSpec(2, 0.2F, 2.8F, 0);
		public static final FoodSpec COOKED_TOUGH_BEEF = new FoodSpec(4, 0.4F, 2.4F, 0);
		public static final FoodSpec BEEF_PATTY = new FoodSpec(3, 0.3F, 1.6F, 0);
		public static final FoodSpec COOKED_BEEF_PATTY = new FoodSpec(6, 0.6F, 1.6F, 0);
		public static final FoodSpec PRIME_BEEF = new FoodSpec(4, 0.4F, 1.3F, 0);
		/** 80 ticks = 4 seconds of Regeneration I, matching vanilla cooked steak hunger & saturation while eating faster. */
		public static final FoodSpec COOKED_PRIME_BEEF = new FoodSpec(8, 0.8F, 1.1F, 80);
	}

	public static final FoodProperties TOUGH_BEEF = fromSpec(FoodSpec.TOUGH_BEEF, null, 0.0F);
	public static final FoodProperties COOKED_TOUGH_BEEF = fromSpec(FoodSpec.COOKED_TOUGH_BEEF, null, 0.0F);
	public static final FoodProperties BEEF_PATTY = fromSpec(FoodSpec.BEEF_PATTY, null, 0.0F);
	public static final FoodProperties COOKED_BEEF_PATTY = fromSpec(FoodSpec.COOKED_BEEF_PATTY, null, 0.0F);
	public static final FoodProperties PRIME_BEEF = fromSpec(FoodSpec.PRIME_BEEF, null, 0.0F);
	public static final FoodProperties COOKED_PRIME_BEEF = fromSpec(
		FoodSpec.COOKED_PRIME_BEEF,
		() -> new MobEffectInstance(MobEffects.REGENERATION, FoodSpec.COOKED_PRIME_BEEF.regenerationTicks(), 0),
		1.0F
	);

	private ModFoods() {
	}

	private static FoodProperties fromSpec(
		FoodSpec spec,
		@Nullable Supplier<MobEffectInstance> effect,
		float effectProbability
	) {
		return createFood(spec.nutrition(), spec.saturationModifier(), spec.eatSeconds(), effect, effectProbability);
	}

	private static FoodProperties createFood(
		int nutrition,
		float saturationModifier,
		float eatSeconds,
		@Nullable Supplier<MobEffectInstance> effect,
		float effectProbability
	) {
		FoodProperties.Builder builder = new FoodProperties.Builder()
			.nutrition(nutrition)
			.saturationModifier(saturationModifier);
		if (effect != null) {
			//? if fabric {
			builder.effect(effect.get(), effectProbability);
			//?} elif neoforge {
			/*builder.effect(effect, effectProbability);
			 *///?}
		}
		FoodProperties built = builder.build();
		return new FoodProperties(
			built.nutrition(),
			built.saturation(),
			built.canAlwaysEat(),
			eatSeconds,
			built.usingConvertsTo(),
			built.effects()
		);
	}
}
