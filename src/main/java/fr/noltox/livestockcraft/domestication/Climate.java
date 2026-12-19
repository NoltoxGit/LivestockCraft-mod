package fr.noltox.livestockcraft.domestication;

import java.util.Locale;
import java.util.Optional;

/** Climate of an animal, fixed at spawn from its biome and inherited by its calves. */
public enum Climate {
	/** Default climate: the original Aurochs line. */
	TEMPERATE,
	/** Warm biomes, including deserts and badlands. */
	WARM,
	/** Cold and mountain biomes. */
	COLD;

	private static final Climate[] VALUES = values();

	private final String id = name().toLowerCase(Locale.ROOT);

	/** Lowercase id used in saved data and resource names. */
	public String id() {
		return id;
	}

	public static Optional<Climate> byId(String id) {
		for (Climate climate : VALUES) {
			if (climate.id().equals(id)) {
				return Optional.of(climate);
			}
		}
		return Optional.empty();
	}

	/** Climate of a saved animal. Unknown or missing ids load as {@link #TEMPERATE}. */
	public static Climate fromSaved(String id) {
		return byId(id).orElse(TEMPERATE);
	}
}
