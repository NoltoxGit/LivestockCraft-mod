package fr.noltox.livestockcraft.domestication.bovine;

import java.util.List;
import java.util.regex.Pattern;

/**
 * A breed path: the skins an animal goes through, one per stage, from the wild form to the final breed.
 *
 * @param id      path id, lowercase ({@code [a-z0-9_]+}), e.g. {@code black_angus}
 * @param family  family this path belongs to
 * @param skinIds one skin id per stage, {@link BovineDomestication#STAGE_COUNT} entries
 */
public record BreedPath(String id, Family family, List<String> skinIds) {

	private static final Pattern ID = Pattern.compile("[a-z0-9_]+");

	public BreedPath {
		if (!ID.matcher(id).matches()) {
			throw new IllegalArgumentException("Invalid path id: " + id);
		}
		skinIds = List.copyOf(skinIds);
		if (skinIds.size() != BovineDomestication.STAGE_COUNT) {
			throw new IllegalArgumentException("Path " + id + " needs " + BovineDomestication.STAGE_COUNT + " skins, got " + skinIds);
		}
		for (String skinId : skinIds) {
			if (!ID.matcher(skinId).matches()) {
				throw new IllegalArgumentException("Path " + id + " has an invalid skin id: " + skinId);
			}
		}
	}

	public String skinId(int stage) {
		return skinIds.get(stage);
	}
}
