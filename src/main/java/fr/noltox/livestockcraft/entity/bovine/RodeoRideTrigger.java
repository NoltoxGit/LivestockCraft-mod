package fr.noltox.livestockcraft.entity.bovine;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.noltox.livestockcraft.registry.ModCriteria;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * Criterion {@code livestockcraft:rodeo_ride}: a bovine bucked the player off after a ride of {@code seconds}. A rider
 * who gets off by themselves has no score, so it does not count.
 */
public class RodeoRideTrigger extends SimpleCriterionTrigger<RodeoRideTrigger.TriggerInstance> {

	@Override
	public Codec<TriggerInstance> codec() {
		return TriggerInstance.CODEC;
	}

	public void trigger(ServerPlayer player, int elapsedMs) {
		trigger(player, instance -> instance.seconds().matches(elapsedMs / 1000.0));
	}

	public record TriggerInstance(Optional<ContextAwarePredicate> player, MinMaxBounds.Doubles seconds)
		implements SimpleInstance {

		public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
			MinMaxBounds.Doubles.CODEC.optionalFieldOf("seconds", MinMaxBounds.Doubles.ANY).forGetter(TriggerInstance::seconds)
		).apply(instance, TriggerInstance::new));

		/** For datagen. */
		public static Criterion<TriggerInstance> lasted(MinMaxBounds.Doubles seconds) {
			return ModCriteria.RODEO_RIDE.get().createCriterion(new TriggerInstance(Optional.empty(), seconds));
		}
	}
}
