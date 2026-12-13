package fr.noltox.livestockcraft.domestication;

import java.util.List;

/** Fixed domestication stages for bovines. */
public final class BovineDomestication {

	public static final List<Integer> STAGE_THRESHOLDS = List.of(0, 5, 25, 50, 75, 100);
	public static final int BOS_TAURUS_STAGE = 2;
	public static final int ABERDEENSHIRE_HUMMLIES_STAGE = 3;
	public static final int ANGUS_DODDIE_STAGE = 4;
	public static final int BLACK_ANGUS_STAGE = 5;
	/** Breed translation keys for domesticated stages from {@link #BOS_TAURUS_STAGE} onward. */
	public static final List<String> BREED_TRANSLATION_KEYS = List.of(
		"livestockcraft.breed.bos_taurus",
		"livestockcraft.breed.aberdeenshire_hummlies",
		"livestockcraft.breed.angus_doddie",
		"livestockcraft.breed.black_angus");

	private BovineDomestication() {
	}

	/**
	 * Index into {@link #BREED_TRANSLATION_KEYS} for a bovine's tamed state and stage, or {@code -1} when it still
	 * uses the base entity name (wild or tamed Aurochs).
	 */
	public static int breedIndex(boolean tamed, int stage) {
		int breed = stage - BOS_TAURUS_STAGE;
		if (!tamed || breed < 0) {
			return -1;
		}
		return Math.min(breed, BREED_TRANSLATION_KEYS.size() - 1);
	}
}
