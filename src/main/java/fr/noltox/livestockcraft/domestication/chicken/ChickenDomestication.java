package fr.noltox.livestockcraft.domestication.chicken;

import java.util.List;

/** Fixed domestication stages for chickens. They have a single line: each stage is one breed. */
public final class ChickenDomestication {

	/** A tamed junglefowl (5%) keeps its wild look until the second stage. */
	public static final List<Integer> STAGE_THRESHOLDS = List.of(0, 25, 50, 75, 100);
	/** Skin id (model and hen texture stem) of an adult at each stage. */
	public static final List<String> SKIN_IDS = List.of("red_junglefowl_wild", "red_junglefowl", "brahma", "dorking", "sussex");

	private ChickenDomestication() {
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
