package fr.noltox.livestockcraft.domestication.bovine;

import fr.noltox.livestockcraft.domestication.Climate;
import java.util.List;

import org.jetbrains.annotations.Nullable;

/** Fixed domestication stages for bovines. */
public final class BovineDomestication {

	public static final List<Integer> STAGE_THRESHOLDS = List.of(0, 5, 25, 50, 75, 100);
	/** Number of stages, so of skins per breed path. */
	public static final int STAGE_COUNT = STAGE_THRESHOLDS.size();
	public static final int BOS_TAURUS_STAGE = 2;
	public static final int ABERDEENSHIRE_HUMMLIES_STAGE = 3;
	public static final int ANGUS_DODDIE_STAGE = 4;
	public static final int BLACK_ANGUS_STAGE = 5;

	private BovineDomestication() {
	}

	/**
	 * Skin id (model and texture stem) of an adult bovine: the wild or tamed Aurochs of its climate, then the skin of
	 * its breed path from {@link #BOS_TAURUS_STAGE} onward (clamped to the last stage).
	 */
	public static String skinId(Climate climate, @Nullable BreedPath path, boolean tamed, int stage) {
		if (tamed && path != null && stage >= BOS_TAURUS_STAGE) {
			return path.skinId(Math.min(stage, STAGE_THRESHOLDS.size() - 1));
		}
		return BuiltinPathRegistry.line(climate, false, false).skinId(tamed ? 1 : 0);
	}

	/** Skin id of the calf of an adult skin. A tamed Aurochs calf looks like a wild one. */
	public static String calfSkinId(String skinId) {
		return skinId.replace("_tame", "") + "_baby";
	}

	/** Only the cold beef breeds, from the stage after Bos taurus, grow a coat that can be sheared. */
	public static boolean canBeSheared(@Nullable BreedPath path, int stage) {
		return BuiltinPathRegistry.SHORTHORN.equals(path) && stage > BOS_TAURUS_STAGE;
	}

	/**
	 * Spawn egg stage index for a bovine's tamed state and stage: {@code 0} for a wild Aurochs, {@code 1} for a
	 * tamed Aurochs, and {@code 2..5} for domesticated breeds (clamped to the last threshold).
	 */
	public static int spawnEggStage(boolean tamed, int stage) {
		if (!tamed) {
			return 0;
		}
		return Math.clamp(stage, 1, STAGE_THRESHOLDS.size() - 1);
	}
}
