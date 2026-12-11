package fr.noltox.livestockcraft.accessory;

import fr.noltox.livestockcraft.registry.ModTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Bridges {@link AccessorySlot} with Minecraft item tags and stacks.
 */
public final class BovineAccessories {

	private BovineAccessories() {
	}

	public static TagKey<Item> tagOf(AccessorySlot slot) {
		return switch (slot) {
			case HEAD -> ModTags.BOVINE_HEAD_ACCESSORIES;
			case BODY -> ModTags.BOVINE_BODY_ACCESSORIES;
			case LEGS -> ModTags.BOVINE_LEGS_ACCESSORIES;
		};
	}

	/** Whether {@code stack} can be placed in {@code slot}. */
	public static boolean accepts(AccessorySlot slot, ItemStack stack) {
		return !stack.isEmpty() && stack.is(tagOf(slot));
	}

	/** Returns the first slot that accepts {@code stack}, or empty if none matches. */
	public static Optional<AccessorySlot> slotFor(ItemStack stack) {
		if (stack.isEmpty()) {
			return Optional.empty();
		}
		for (AccessorySlot slot : AccessorySlot.VALUES) {
			if (stack.is(tagOf(slot))) {
				return Optional.of(slot);
			}
		}
		return Optional.empty();
	}
}
