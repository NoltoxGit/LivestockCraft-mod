package fr.noltox.livestockcraft.client.render.bovine;

import fr.noltox.livestockcraft.client.render.DomesticAnimalModel;
import fr.noltox.livestockcraft.domestication.bovine.BovineDomestication;
import fr.noltox.livestockcraft.domestication.bovine.BuiltinPathRegistry;
import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/** Models and textures for bovine adults and calves of every breed path. */
public class BovineModel extends DomesticAnimalModel<BovineEntity> {

	/** Extra adult animations missing from {@code bovine_adult}: the Prim'Holstein dance. */
	private final ResourceLocation[] adultFallbacks = {buildFormattedAnimationPath(asset("custom/prim_holstein_dance"))};
	/** Adult and calf looks by adult skin id. */
	private final Map<String, Look> adults = looks(false);
	private final Map<String, Look> calves = looks(true);
	/** Shaved adult looks of the shearable skins: the shaved model with the normal textures. */
	private final Map<String, Look> sheared = shavedLooks();
	/** Look of a skin no path knows (e.g. a path from a removed datapack): the wild Aurochs. */
	private final Look fallback = adults.getOrDefault("aurochs", look("aurochs", "aurochs"));

	public BovineModel() {
		super("bovine");
	}

	private Map<String, Look> looks(boolean calf) {
		Set<String> skins = new HashSet<>(List.of("aurochs", "aurochs_tame", "aurochs_cold", "aurochs_tame_cold"));
		BuiltinPathRegistry.INSTANCE.all().forEach(path -> skins.addAll(path.skinIds()));
		Map<String, Look> looks = new HashMap<>();
		for (String skin : skins) {
			String name = calf ? BovineDomestication.calfSkinId(skin) : skin;
			looks.put(skin, look(name, name));
		}
		return Map.copyOf(looks);
	}

	private Map<String, Look> shavedLooks() {
		Map<String, Look> looks = new HashMap<>();
		for (String skin : BuiltinPathRegistry.SHORTHORN.skinIds().subList(BovineDomestication.BOS_TAURUS_STAGE + 1,
			BovineDomestication.STAGE_COUNT)) {
			Look normal = Objects.requireNonNull(adults.get(skin));
			looks.put(skin, new Look(buildFormattedModelPath(asset(skin + "_shave")),
				normal.openEyesTexture(), normal.closedEyesTexture()));
		}
		return Map.copyOf(looks);
	}

	@Override
	protected Look lookOf(BovineEntity animatable) {
		if (animatable.isBaby()) {
			return calves.getOrDefault(animatable.getSkinId(), fallback);
		}
		Look look = adults.getOrDefault(animatable.getSkinId(), fallback);
		return animatable.isSheared() ? sheared.getOrDefault(animatable.getSkinId(), look) : look;
	}

	// Constant array: GeckoLib reads it on each animation lookup.
	@Override
	@SuppressWarnings("PMD.MethodReturnsInternalArray")
	public ResourceLocation[] getAnimationResourceFallbacks(BovineEntity animatable) {
		return adultFallbacks;
	}

	/**
	 * The strike is a head swing: with the look on top of it, the headbutt aims at the target. The strike starts and ends
	 * at rest, so the head joins the plain look direction without a jump.
	 */
	@Override
	protected boolean addsLookToAnimation(BovineEntity animatable) {
		return animatable.isStriking();
	}
}
