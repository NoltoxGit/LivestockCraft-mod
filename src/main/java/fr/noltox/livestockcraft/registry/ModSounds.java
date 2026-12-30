package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

import java.util.function.Supplier;

/**
 * Mod sound events. Their sound files and subtitles are set in {@code assets/livestockcraft/sounds.json}, so
 * resource packs can replace them.
 */
public final class ModSounds {

	/** The deep breath of a sleeping bovine, played on the client as it breathes out. */
	public static final Supplier<SoundEvent> BOVINE_SLEEP = register("entity.bovine.sleep");

	/** The soft purr of a sleeping chicken. */
	public static final Supplier<SoundEvent> CHICKEN_SLEEP = register("entity.chicken.sleep");

	/** The snore of a sleeping pig, played on the client as it breathes out. */
	public static final Supplier<SoundEvent> PIG_SLEEP = register("entity.pig.sleep");

	/** A rooster's crow at dawn, one of two recordings at random. */
	public static final Supplier<SoundEvent> ROOSTER_CROW = register("entity.chicken.crow");

	public static final Supplier<SoundEvent> BOVINE_HORN_FIRST = register("item.bovine_horn.call_1");
	public static final Supplier<SoundEvent> BOVINE_HORN_SECOND = register("item.bovine_horn.call_2");

	/** Cranking sound played while the Meat Grinder is processing meat. */
	public static final Supplier<SoundEvent> MEAT_GRINDER_GRIND = register("block.meat_grinder.grind");

	private ModSounds() {
	}

	private static Supplier<SoundEvent> register(String name) {
		return LivestockCraft.xplat().register(BuiltInRegistries.SOUND_EVENT, name,
			() -> SoundEvent.createVariableRangeEvent(LivestockCraft.id(name)));
	}

	/** Loads this class, which registers its sound events. */
	public static void init() {
		// Registration happens in the static initializers above.
	}
}
