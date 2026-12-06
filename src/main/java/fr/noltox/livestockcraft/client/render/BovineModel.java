package fr.noltox.livestockcraft.client.render;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.entity.BovineEntity;
import fr.noltox.livestockcraft.entity.EyePhase;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/**
 * Bovine model: the calf, the wild aurochs, or the tamed aurochs once fed. Adults share the aurochs animations, the
 * calf has its own. Each has a texture per {@link EyePhase}, to close the eyes while asleep. The head bone
 * follows the look direction, except while grazing (the graze animation then drives the head alone) and during a
 * strike (the look is added on top of it).
 */
public class BovineModel extends DefaultedEntityGeoModel<BovineEntity> {

	private final ResourceLocation tamedModel = buildFormattedModelPath(LivestockCraft.id("aurochs_tame"));
	private final ResourceLocation babyModel = buildFormattedModelPath(LivestockCraft.id("aurochs_baby"));
	private final ResourceLocation babyAnimation = buildFormattedAnimationPath(LivestockCraft.id("aurochs_baby"));
	private final EyeTextures wildTextures = eyeTextures("aurochs");
	private final EyeTextures tamedTextures = eyeTextures("aurochs_tame");
	private final EyeTextures babyTextures = eyeTextures("aurochs_baby");

	public BovineModel() {
		super(LivestockCraft.id("aurochs"), "head");
	}

	@Override
	public ResourceLocation getModelResource(BovineEntity animatable) {
		if (animatable.isBaby()) {
			return babyModel;
		}
		return animatable.isTamed() ? tamedModel : super.getModelResource(animatable);
	}

	@Override
	public ResourceLocation getTextureResource(BovineEntity animatable) {
		EyeTextures textures = animatable.isBaby() ? babyTextures : animatable.isTamed() ? tamedTextures : wildTextures;
		return textures.get(animatable.getEyePhase());
	}

	/** {@code <name>}, {@code <name>_eyes_half_closed} and {@code <name>_eyes_full_closed}. */
	private EyeTextures eyeTextures(String name) {
		return new EyeTextures(buildFormattedTexturePath(LivestockCraft.id(name)),
			buildFormattedTexturePath(LivestockCraft.id(name + "_eyes_half_closed")),
			buildFormattedTexturePath(LivestockCraft.id(name + "_eyes_full_closed")));
	}

	/** The textures of one bovine variant, one per {@link EyePhase}. */
	private record EyeTextures(ResourceLocation open, ResourceLocation halfClosed, ResourceLocation fullClosed) {
		ResourceLocation get(EyePhase phase) {
			return switch (phase) {
				case OPEN -> open;
				case HALF_CLOSED -> halfClosed;
				case FULL_CLOSED -> fullClosed;
			};
		}
	}

	@Override
	public ResourceLocation getAnimationResource(BovineEntity animatable) {
		return animatable.isBaby() ? babyAnimation : super.getAnimationResource(animatable);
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
}
