package fr.noltox.livestockcraft.accessory;

import java.util.List;
import java.util.Optional;

/**
 * Equipment slots available on a tamed adult bovine.
 */
public enum AccessorySlot {
	HEAD(0, "head", "bovine_head_accessories"),
	BODY(1, "body", "bovine_body_accessories"),
	LEGS(2, "legs", "bovine_legs_accessories");

	/** Ordered list of all slots by index, avoiding per-call array copies from {@link #values()}. */
	public static final List<AccessorySlot> VALUES = List.of(values());
	public static final int COUNT = VALUES.size();

	private final int index;
	private final String id;
	private final String tagPath;
	private final String translationKey;

	AccessorySlot(int index, String id, String tagPath) {
		this.index = index;
		this.id = id;
		this.tagPath = tagPath;
		this.translationKey = "livestockcraft.accessory.slot." + id;
	}

	public int index() {
		return index;
	}

	public String id() {
		return id;
	}

	public String tagPath() {
		return tagPath;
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

	public static Optional<AccessorySlot> byId(String id) {
		for (AccessorySlot slot : VALUES) {
			if (slot.id.equals(id)) {
				return Optional.of(slot);
			}
		}
		return Optional.empty();
	}
}
