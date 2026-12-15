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

	public static final BuiltinPathRegistry INSTANCE = new BuiltinPathRegistry();

	private static final List<BreedPath> PATHS = List.of(BLACK_ANGUS, PRIM_HOLSTEIN);

	private BuiltinPathRegistry() {
	}

	/** Both parents must enter love mode with an Excellence Pouch to select the beef line. */
	public static BreedPath temperateLine(boolean firstPouch, boolean secondPouch) {
		return firstPouch && secondPouch ? BLACK_ANGUS : PRIM_HOLSTEIN;
	}

	@Override
	public List<BreedPath> all() {
		return PATHS;
	}
}
