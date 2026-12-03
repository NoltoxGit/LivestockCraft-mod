package fr.noltox.livestockcraft.client.render;

import fr.noltox.livestockcraft.LivestockCraft;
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
 * Bovine model: the calf, the wild aurochs, or the tamed look of its domestication stage. Each look has its own model
 * and textures for open and closed eyes. The tamed aurochs reuses the wild aurochs animations, while later stages
 * and calves have their own. The head bone follows the look direction, except while grazing (the graze animation
 * then drives the head alone) and during a strike (the look is added on top of it).
 */
public class BovineModel extends DefaultedEntityGeoModel<BovineEntity> {

	private final Look wild = look("aurochs", "aurochs");
	private final Look baby = look("aurochs_baby", "aurochs_baby");
	private final Look tamed = look("aurochs_tame", "aurochs");
	/**
	 * Tamed adult look per stage. A tamed bovine below the stage 2 threshold uses the tamed aurochs. Stages past the
	 * end of the list use its last look until they get a model of their own.
	 */
	private final List<Look> tamedByStage = List.of(tamed, tamed, look("aurochs_stage_2", "aurochs_stage_2"));

	public BovineModel() {
		super(LivestockCraft.id("aurochs"), "head");
	}

	private Look look(String name, String animation) {
		return new Look(buildFormattedModelPath(LivestockCraft.id(name)),
			buildFormattedTexturePath(LivestockCraft.id(name)),
			buildFormattedTexturePath(LivestockCraft.id(name + "_eyes_full_closed")),
			buildFormattedAnimationPath(LivestockCraft.id(animation)));
	}

	private Look lookOf(BovineEntity animatable) {
		if (animatable.isBaby()) {
			return baby;
		}
		if (animatable.isWild()) {
			return wild;
		}
		return tamedByStage.get(Math.min(animatable.getStage(), tamedByStage.size() - 1));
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
