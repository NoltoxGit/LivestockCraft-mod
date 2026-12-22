package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.entity.bovine.RodeoRideTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.function.Supplier;

/** Advancement criteria that vanilla has no trigger for. */
public final class ModCriteria {

	/** A rodeo ended with the rider bucked off. */
	public static final Supplier<RodeoRideTrigger> RODEO_RIDE = LivestockCraft.xplat().register(
		BuiltInRegistries.TRIGGER_TYPES, "rodeo_ride", RodeoRideTrigger::new);

	/** A bovine started dancing to a jukebox next to the player. */
	public static final Supplier<PlayerTrigger> BOVINE_DANCE = LivestockCraft.xplat().register(
		BuiltInRegistries.TRIGGER_TYPES, "bovine_dance", PlayerTrigger::new);

	private ModCriteria() {
	}

	/** Loads this class, which registers its criteria. */
	public static void init() {
		// Registration happens in the static initializers above.
	}
}
