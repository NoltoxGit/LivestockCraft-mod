package fr.noltox.livestockcraft.accessory;

import java.util.List;
import java.util.Optional;

/**
 * Equipment slots available on a tamed adult bovine, in container order.
 */
public enum AccessorySlot {
	HEAD("head"),
	BODY("body"),
	LEGS("legs");

	/** All slots by index, avoiding per-call array copies from {@link #values()}. */
	public static final List<AccessorySlot> VALUES = List.of(values());
	public static final int COUNT = VALUES.size();

	private final String translationKey;

	AccessorySlot(String id) {
		this.translationKey = "livestockcraft.accessory.slot." + id;
	}

	/** Index of this slot in the bovine's accessory container. */
	public int index() {
		return ordinal();
	}

	public String translationKey() {
		return translationKey;
	}

	public static Optional<AccessorySlot> byIndex(int index) {
		if (index < 0 || index >= COUNT) {
			return Optional.empty();
		}
		return Optional.of(VALUES.get(index));
	}
}
