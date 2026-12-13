package fr.noltox.livestockcraft.rodeo;

import org.jetbrains.annotations.Nullable;

/**
 * Movement input requested by a rodeo QTE prompt, mapped on the client to the player's own keybindings.
 */
public enum RodeoPrompt {
	LEFT(0, "←"),
	RIGHT(1, "→"),
	FORWARD(2, "↑"),
	BACK(3, "↓"),
	JUMP(4, "⇑");

	private static final RodeoPrompt[] VALUES = values();

	private final byte id;
	private final String symbol;

	RodeoPrompt(int id, String symbol) {
		this.id = (byte) id;
		this.symbol = symbol;
	}

	/** Wire identifier for network serialization. */
	public byte id() {
		return id;
	}

	/** Directional arrow glyph displayed next to the key name in the action bar. */
	public String symbol() {
		return symbol;
	}

	/** Number of prompt kinds. */
	public static int count() {
		return VALUES.length;
	}

	/** Returns a prompt in declaration order without copying the array on each client tick. */
	public static RodeoPrompt atIndex(int index) {
		return VALUES[index];
	}

	/** Resolves an id received over the network, or {@code null} if out of range. */
	public static @Nullable RodeoPrompt fromId(int id) {
		for (RodeoPrompt prompt : VALUES) {
			if (prompt.id == id) {
				return prompt;
			}
		}
		return null;
	}
}
