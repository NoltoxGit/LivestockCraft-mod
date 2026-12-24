package fr.noltox.livestockcraft.domestication.bovine;

import java.util.Locale;
import java.util.Optional;

/** Breeding goal chosen by the food used for breeding. */
public enum Family {
	/** Beef line, selected with an Excellence Pouch for each parent. */
	BEEF,
	/** Dairy line, selected by default or with wheat. Retains the saved {@code yield} id. */
	YIELD;

	private static final Family[] VALUES = values();

	private final String id = name().toLowerCase(Locale.ROOT);

	/** Lowercase id used in saved data and resource names. */
	public String id() {
		return id;
	}

	public static Optional<Family> byId(String id) {
		for (Family family : VALUES) {
			if (family.id().equals(id)) {
				return Optional.of(family);
			}
		}
		return Optional.empty();
	}
}
