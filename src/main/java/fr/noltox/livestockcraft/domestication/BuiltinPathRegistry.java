package fr.noltox.livestockcraft.domestication;

import java.util.Collections;
import java.util.List;

/** Breed paths defined in code. */
public final class BuiltinPathRegistry implements PathRegistry {

	private static final List<Double> NEUTRAL_YIELDS = Collections.nCopies(DomesticationMath.STAGE_COUNT, 1.0);

	public static final BreedPath BLACK_ANGUS = new BreedPath(
		"black_angus",
		Family.BEEF,
		List.of("aurochs", "aurochs_tame", "bos_taurus", "aberdeenshire_hummlies", "angus_doddie", "black_angus"),
		NEUTRAL_YIELDS
	);

	public static final BreedPath PRIM_HOLSTEIN = new BreedPath(
		"prim_holstein",
		Family.YIELD,
		List.of("aurochs", "aurochs_tame", "bos_taurus", "black_pie", "holstein", "prim_holstein"),
		NEUTRAL_YIELDS
	);

	public static final BreedPath SHORTHORN = new BreedPath(
		"shorthorn",
		Family.BEEF,
		List.of("aurochs_cold", "aurochs_tame_cold", "bos_taurus_cold", "highland", "galloway", "shorthorn"),
		NEUTRAL_YIELDS
	);

	/** Mixed cold line: milked like the dairy line. */
	public static final BreedPath MONTBELIARDE = new BreedPath(
		"montbeliarde",
		Family.YIELD,
		List.of("aurochs_cold", "aurochs_tame_cold", "bos_taurus_cold", "vosgienne", "ferrandaise", "montbeliarde"),
		NEUTRAL_YIELDS
	);

	public static final BuiltinPathRegistry INSTANCE = new BuiltinPathRegistry();

	/** The temperate paths come first, so they stay the defaults of their family. */
	private static final List<BreedPath> PATHS = List.of(BLACK_ANGUS, PRIM_HOLSTEIN, SHORTHORN, MONTBELIARDE);

	private BuiltinPathRegistry() {
	}

	/** Line of a calf of {@code climate}: both parents must enter love mode with an Excellence Pouch to select beef. */
	public static BreedPath line(Climate climate, boolean firstPouch, boolean secondPouch) {
		boolean beef = firstPouch && secondPouch;
		if (climate == Climate.COLD) {
			return beef ? SHORTHORN : MONTBELIARDE;
		}
		return beef ? BLACK_ANGUS : PRIM_HOLSTEIN;
	}

	@Override
	public List<BreedPath> all() {
		return PATHS;
	}
}
