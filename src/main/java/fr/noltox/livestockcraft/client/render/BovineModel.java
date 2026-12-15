package fr.noltox.livestockcraft.client.render;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.domestication.BovineDomestication;
import fr.noltox.livestockcraft.entity.BovineEntity;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/**
 * Models and textures for bovine adults and calves across both temperate lines.
 * Every adult shares {@code bovine_adult.animation.json} and every calf {@code bovine_baby.animation.json}. The head follows
 * the look direction, except while grazing (the graze animation then drives the head alone) and during a strike (the
 * look is added on top).
 */
public class BovineModel extends DefaultedEntityGeoModel<BovineEntity> {

	private final ResourceLocation calfAnimation = buildFormattedAnimationPath(LivestockCraft.id("bovine/bovine_baby"));
	/** Extra adult animations missing from {@code bovine_adult}: the Prim'Holstein dance. */
	private final ResourceLocation[] adultFallbacks = {buildFormattedAnimationPath(LivestockCraft.id("bovine/custom/prim_holstein_dance"))};
	private final Look wild = look("aurochs");
	private final Look baby = look("aurochs_baby");
	private final Look tamed = look("aurochs_tame");
	/** Adult looks for the common stages and the beef line. */
	private final List<Look> tamedAdults = List.of(tamed, tamed,
		look("bos_taurus"),
		look("aberdeenshire_hummlies"),
		look("angus_doddie"),
		look("black_angus"));
	/** Calf looks for the common stages and the beef line. */
	private final List<Look> tamedCalves = List.of(baby, baby,
		look("bos_taurus_baby"),
		look("aberdeenshire_hummlies_baby"),
		look("angus_doddie_baby"),
		look("black_angus_baby"));
	private final List<Look> dairyAdults = List.of(look("black_pie"), look("holstein"), look("prim_holstein"));
	private final List<Look> dairyCalves = List.of(look("black_pie_baby"), look("holstein_baby"), look("prim_holstein_baby"));

	/** The {@code bovine/bovine_adult} id makes GeckoLib's default animation file {@code bovine/bovine_adult.animation.json}. */
	public BovineModel() {
		super(LivestockCraft.id("bovine/bovine_adult"), "head");
	}

	private Look look(String name) {
		ResourceLocation openEyes = buildFormattedTexturePath(LivestockCraft.id("bovine/" + name));
		ResourceLocation closedEyes = buildFormattedTexturePath(LivestockCraft.id("bovine/" + name + "_eyes_full_closed"));
		return new Look(buildFormattedModelPath(LivestockCraft.id("bovine/" + name)), openEyes, closedEyes);
	}

	private Look lookOf(BovineEntity animatable) {
		boolean calf = animatable.isBaby();
		if (animatable.isWild()) {
			return calf ? baby : wild;
		}
		List<Look> looks = calf ? tamedCalves : tamedAdults;
		// Clamp the server-synced stage to the available models.
		int stage = Math.clamp(animatable.getStage(), 0, looks.size() - 1);
		if (stage > BovineDomestication.BOS_TAURUS_STAGE && animatable.isDairy()) {
			List<Look> dairyLooks = calf ? dairyCalves : dairyAdults;
			return dairyLooks.get(stage - BovineDomestication.BOS_TAURUS_STAGE - 1);
		}
		return looks.get(stage);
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
