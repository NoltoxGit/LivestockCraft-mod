package fr.noltox.livestockcraft.client.render;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.domestication.BovineDomestication;
import fr.noltox.livestockcraft.entity.BovineEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/**
 * Models and textures for aurochs, Bos taurus, Aberdeenshire Hummlies, Angus Doddie and Black Angus adults and calves.
 * The head follows the look direction, except while grazing (the graze animation then drives the head alone) and during
 * a strike (the look is added on top).
 */
public class BovineModel extends DefaultedEntityGeoModel<BovineEntity> {

	private final Look wild = look("aurochs", "aurochs");
	private final Look baby = look("aurochs_baby", "aurochs_baby");
	private final Look tamed = look("aurochs_tame", "aurochs");
	private final Look bosTaurus = look("bos_taurus", "bos_taurus");
	private final Look bosTaurusBaby = look("bos_taurus_baby", "aurochs_baby");
	private final Look aberdeenshireHummlies = look("aberdeenshire_hummlies", "aurochs");
	private final Look aberdeenshireHummliesBaby = look("aberdeenshire_hummlies_baby", "aurochs_baby");
	private final Look angusDoddie = look("angus_doddie", "aurochs");
	private final Look angusDoddieBaby = look("angus_doddie_baby", "aurochs_baby");
	private final Look blackAngus = look("black_angus", "aurochs");
	private final Look blackAngusBaby = look("black_angus_baby", "aurochs_baby");

	public BovineModel() {
		super(LivestockCraft.id("aurochs"), "head");
	}

	private Look look(String name, String animation) {
		ResourceLocation openEyes = buildFormattedTexturePath(LivestockCraft.id(name));
		ResourceLocation closedEyes = buildFormattedTexturePath(LivestockCraft.id(name + "_eyes_full_closed"));
		return new Look(buildFormattedModelPath(LivestockCraft.id(name)), openEyes, closedEyes,
			buildFormattedAnimationPath(LivestockCraft.id(animation)));
	}

	private Look lookOf(BovineEntity animatable) {
		boolean calf = animatable.isBaby();
		if (animatable.isWild()) {
			return calf ? baby : wild;
		}
		int stage = animatable.getStage();
		if (stage >= BovineDomestication.BLACK_ANGUS_STAGE) {
			return calf ? blackAngusBaby : blackAngus;
		}
		if (stage == BovineDomestication.ANGUS_DODDIE_STAGE) {
			return calf ? angusDoddieBaby : angusDoddie;
		}
		if (stage == BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE) {
			return calf ? aberdeenshireHummliesBaby : aberdeenshireHummlies;
		}
		if (stage == BovineDomestication.BOS_TAURUS_STAGE) {
			return calf ? bosTaurusBaby : bosTaurus;
		}
		return calf ? baby : tamed;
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
		return lookOf(animatable).animation();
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
	private record Look(ResourceLocation model, ResourceLocation openEyesTexture, ResourceLocation closedEyesTexture,
		ResourceLocation animation) {
	}
}
