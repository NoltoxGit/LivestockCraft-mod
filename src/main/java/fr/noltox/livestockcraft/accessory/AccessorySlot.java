package fr.noltox.livestockcraft.accessory;

import java.util.List;
import java.util.Optional;

/**
 * Equipment slots available on a tamed adult bovine, in container order.
 */
public enum AccessorySlot {
	HEAD("head", 0),
	BODY("body", 1);

	/** All slots by index, avoiding per-call array copies from {@link #values()}. */
	public static final List<AccessorySlot> VALUES = List.of(values());
	public static final int COUNT = VALUES.size();

	private final String translationKey;
	// Saved in entity NBT as the container slot: fixed here so reordering the constants cannot move items.
	private final int index;

	AccessorySlot(String id, int index) {
		this.index = index;
		this.translationKey = "livestockcraft.accessory.slot." + id;
	}

	/** Index of this slot in the bovine's accessory container. */
	public int index() {
		return index;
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
