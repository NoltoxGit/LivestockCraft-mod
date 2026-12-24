package fr.noltox.livestockcraft.domestication.chicken;

import fr.noltox.livestockcraft.domestication.Climate;

import java.util.List;

/** Fixed domestication stages for chickens. Each climate has a single line: each stage is one breed. */
public final class ChickenDomestication {

	/** A tamed junglefowl (5%) keeps its wild look until the second stage. */
	public static final List<Integer> STAGE_THRESHOLDS = List.of(0, 25, 50, 75, 100);
	private static final List<String> TEMPERATE_SKIN_IDS =
		List.of("red_junglefowl_wild", "red_junglefowl", "brahma", "dorking", "sussex");
	private static final List<String> COLD_SKIN_IDS =
		List.of("red_junglefowl_feathered_wild", "red_junglefowl_feathered", "houdan", "cochin", "faverolles");
	private static final List<String> WARM_SKIN_IDS =
		List.of("red_junglefowl_naked_neck_wild", "red_junglefowl_naked_neck", "naked_neck", "malay_game", "leghorn");

	private ChickenDomestication() {
	}

	/** Skin id (model and hen texture stem) of an adult at each stage. */
	public static List<String> skinIds(Climate climate) {
		return switch (climate) {
			case TEMPERATE -> TEMPERATE_SKIN_IDS;
			case COLD -> COLD_SKIN_IDS;
			case WARM -> WARM_SKIN_IDS;
		};
	}

	/** Breed name key of an adult skin: wild and tamed Red Junglefowl are the same breed. */
	public static String breedKey(String skinId) {
		return "livestockcraft.breed." + skinId.replace("_wild", "");
	}

	/** Texture of the rooster of an adult skin; it shares the model of the hen. */
	public static String roosterTexture(String skinId) {
		return skinId + "_rooster";
	}

	/** Skin id of the chick of an adult skin. A wild chick looks like a tamed one, and both sexes look the same. */
	public static String chickSkinId(String skinId) {
		return skinId.replace("_wild", "") + "_baby";
	}
}
