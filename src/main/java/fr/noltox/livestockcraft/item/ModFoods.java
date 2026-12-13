package fr.noltox.livestockcraft.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;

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

	public static final FoodProperties TOUGH_BEEF = fromSpec(FoodSpec.TOUGH_BEEF);
	public static final FoodProperties COOKED_TOUGH_BEEF = fromSpec(FoodSpec.COOKED_TOUGH_BEEF);
	public static final FoodProperties BEEF_PATTY = fromSpec(FoodSpec.BEEF_PATTY);
	public static final FoodProperties COOKED_BEEF_PATTY = fromSpec(FoodSpec.COOKED_BEEF_PATTY);
	public static final FoodProperties PRIME_BEEF = fromSpec(FoodSpec.PRIME_BEEF);
	public static final FoodProperties COOKED_PRIME_BEEF = fromSpec(FoodSpec.COOKED_PRIME_BEEF);

	private ModFoods() {
	}

	private static FoodProperties fromSpec(FoodSpec spec) {
		FoodProperties.Builder builder = new FoodProperties.Builder()
			.nutrition(spec.nutrition())
			.saturationModifier(spec.saturationModifier());
		if (spec.regenerationTicks() > 0) {
			//? if fabric {
			builder.effect(new MobEffectInstance(MobEffects.REGENERATION, spec.regenerationTicks()), 1.0F);
			//?} elif neoforge {
			/*builder.effect(() -> new MobEffectInstance(MobEffects.REGENERATION, spec.regenerationTicks()), 1.0F);
			 *///?}
		}
		FoodProperties built = builder.build();
		return new FoodProperties(
			built.nutrition(),
			built.saturation(),
			built.canAlwaysEat(),
			spec.eatSeconds(),
			built.usingConvertsTo(),
			built.effects()
		);
	}
}
