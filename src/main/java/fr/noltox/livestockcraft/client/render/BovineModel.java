package fr.noltox.livestockcraft.client.render;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.domestication.BovineDomestication;
import fr.noltox.livestockcraft.domestication.BuiltinPathRegistry;
import fr.noltox.livestockcraft.entity.BovineEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/**
 * Models and textures for bovine adults and calves of every breed path.
 * Every adult shares {@code bovine_adult.animation.json} and every calf {@code bovine_baby.animation.json}. The head follows
 * the look direction, except while grazing (the graze animation then drives the head alone) and during a strike (the
 * look is added on top).
 */
public class BovineModel extends DefaultedEntityGeoModel<BovineEntity> {

	private final ResourceLocation calfAnimation = buildFormattedAnimationPath(LivestockCraft.id("bovine/bovine_baby"));
	/** Extra adult animations missing from {@code bovine_adult}: the Prim'Holstein dance. */
	private final ResourceLocation[] adultFallbacks = {buildFormattedAnimationPath(LivestockCraft.id("bovine/custom/prim_holstein_dance"))};
	/** Adult and calf looks by adult skin id, built once so rendering never builds resource paths. */
	private final Map<String, Look> adults = looks(false);
	private final Map<String, Look> calves = looks(true);
	/** Shaved adult looks of the shearable skins: the shaved model with the normal textures. */
	private final Map<String, Look> sheared = shavedLooks();
	/** Look of a skin no path knows (e.g. a path from a removed datapack): the wild Aurochs. */
	private final Look fallback = adults.getOrDefault("aurochs", look("aurochs"));

	/** The {@code bovine/bovine_adult} id makes GeckoLib's default animation file {@code bovine/bovine_adult.animation.json}. */
	public BovineModel() {
		super(LivestockCraft.id("bovine/bovine_adult"), "head");
	}

	private Map<String, Look> looks(boolean calf) {
		Set<String> skins = new HashSet<>(List.of("aurochs", "aurochs_tame", "aurochs_cold", "aurochs_tame_cold"));
		BuiltinPathRegistry.INSTANCE.all().forEach(path -> skins.addAll(path.skinIds()));
		Map<String, Look> looks = new HashMap<>();
		for (String skin : skins) {
			looks.put(skin, look(calf ? BovineDomestication.calfSkinId(skin) : skin));
		}
		return Map.copyOf(looks);
	}

	private Map<String, Look> shavedLooks() {
		Map<String, Look> looks = new HashMap<>();
		for (String skin : BuiltinPathRegistry.SHORTHORN.skinIds().subList(BovineDomestication.BOS_TAURUS_STAGE + 1,
			BovineDomestication.STAGE_THRESHOLDS.size())) {
			Look normal = Objects.requireNonNull(adults.get(skin));
			looks.put(skin, new Look(buildFormattedModelPath(LivestockCraft.id("bovine/" + skin + "_shave")),
				normal.openEyesTexture(), normal.closedEyesTexture()));
		}
		return Map.copyOf(looks);
	}

	private Look look(String name) {
		ResourceLocation openEyes = buildFormattedTexturePath(LivestockCraft.id("bovine/" + name));
		ResourceLocation closedEyes = buildFormattedTexturePath(LivestockCraft.id("bovine/" + name + "_eyes_full_closed"));
		// No PNG behind this id: the closed-eye texture is generated from the open one.
		Minecraft.getInstance().getTextureManager().register(closedEyes, new EyelidTexture(openEyes, name));
		return new Look(buildFormattedModelPath(LivestockCraft.id("bovine/" + name)), openEyes, closedEyes);
	}

	private Look lookOf(BovineEntity animatable) {
		if (animatable.isBaby()) {
			return calves.getOrDefault(animatable.getSkinId(), fallback);
		}
		Look look = adults.getOrDefault(animatable.getSkinId(), fallback);
		return animatable.isSheared() ? sheared.getOrDefault(animatable.getSkinId(), look) : look;
	}

	@Override
	public ResourceLocation getModelResource(BovineEntity animatable) {
		return lookOf(animatable).model();
	}

	@Override
	public ResourceLocation getTextureResource(BovineEntity animatable) {
		Look look = lookOf(animatable);
		return animatable.areEyesClosed() ? look.closedEyesTexture() : look.openEyesTexture();
	}

	@Override
	public ResourceLocation getAnimationResource(BovineEntity animatable) {
		return animatable.isBaby() ? calfAnimation : super.getAnimationResource(animatable);
	}

	// Constant array: GeckoLib reads it on each animation lookup.
	@Override
	@SuppressWarnings("PMD.MethodReturnsInternalArray")
	public ResourceLocation[] getAnimationResourceFallbacks(BovineEntity animatable) {
		return adultFallbacks;
	}

	@Override
	public void setCustomAnimations(BovineEntity animatable, long instanceId, AnimationState<BovineEntity> animationState) {
		GeoBone head = getAnimationProcessor().getBone(headBone);
		if (head == null) {
			return;
		}
		// Weight of the look direction against the animated head rotation, faded in and out of a graze.
		float look = 1.0F - animatable.getGrazeBlend(animationState.getPartialTick());
		if (look <= 0.0F) {
			return;
		}
		EntityModelData data = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
		if (data == null) {
			return;
		}
		float pitch = data.headPitch() * Mth.DEG_TO_RAD;
		float yaw = data.netHeadYaw() * Mth.DEG_TO_RAD;
		if (animatable.isStriking()) {
			// The strike is a head swing: add the look on top of it, so the headbutt aims at the target. The strike
			// starts and ends at rest, so the head joins the plain look direction without a jump.
			head.setRotX(head.getRotX() + look * pitch);
			head.setRotY(head.getRotY() + look * yaw);
		} else {
			head.setRotX(Mth.lerp(look, head.getRotX(), pitch));
			head.setRotY(Mth.lerp(look, head.getRotY(), yaw));
		}
	}

	/** Resources of one look of the bovine. */
	private record Look(ResourceLocation model, ResourceLocation openEyesTexture, ResourceLocation closedEyesTexture) {
	}
}
