package fr.noltox.livestockcraft.compat.ali;

import java.util.List;

/** Lang keys of the breed names shown for a list of skin ids. */
final class BreedNameKeys {

	private BreedNameKeys() {
	}

	/** Without repeats: a tamed Aurochs has the name of its wild form. */
	static List<String> of(List<String> skinIds) {
		return skinIds.stream().map(skin -> skin.replace("_tame", ""))
			// The temperate Aurochs keeps the entity name.
			.map(skin -> "aurochs".equals(skin) ? "entity.livestockcraft.bovine" : "livestockcraft.breed." + skin)
			.distinct().toList();
	}
}
