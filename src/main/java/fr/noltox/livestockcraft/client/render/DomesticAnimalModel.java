package fr.noltox.livestockcraft.client.render;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.entity.DomesticAnimal;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/**
 * Models and textures of one species, all in its {@code <species>/} asset folders. Every adult shares
 * {@code <species>_adult.animation.json} and every baby {@code <species>_baby.animation.json}. The head follows the look
 * direction, except while an animation drives it alone (see {@link DomesticAnimal#getHeadBlend}).
 */
public abstract class DomesticAnimalModel<T extends DomesticAnimal> extends DefaultedEntityGeoModel<T> {

	private final String species;
	private final ResourceLocation babyAnimation;

	/** The {@code <species>/<species>_adult} id makes it GeckoLib's default animation file. */
	protected DomesticAnimalModel(String species) {
		super(LivestockCraft.id(species + "/" + species + "_adult"), "head");
		this.species = species;
		this.babyAnimation = LivestockCraft.id("animations/entity/" + species + "/" + species + "_baby.animation.json");
	}

	/** Looks are built once by the species, so rendering never builds resource paths. */
	protected abstract Look lookOf(T animatable);

	/** Whether the look direction is added on top of the head animation instead of replacing it. */
	protected boolean addsLookToAnimation(T animatable) {
		return false;
	}

	protected final ResourceLocation asset(String name) {
		return LivestockCraft.id(species + "/" + name);
	}

	/** Look of a {@code model} with its {@code texture}, both named without folder or extension. */
	protected final Look look(String model, String texture) {
		ResourceLocation openEyes = buildFormattedTexturePath(asset(texture));
		ResourceLocation closedEyes = buildFormattedTexturePath(asset(texture + "_eyes_full_closed"));
		// No PNG behind this id: the closed-eye texture is generated from the open one.
		Minecraft.getInstance().getTextureManager().register(closedEyes, new EyelidTexture(openEyes, species, texture));
		return new Look(buildFormattedModelPath(asset(model)), openEyes, closedEyes);
	}

	@Override
	public ResourceLocation getModelResource(T animatable) {
		return lookOf(animatable).model();
	}

	@Override
	public ResourceLocation getTextureResource(T animatable) {
		Look look = lookOf(animatable);
		return animatable.areEyesClosed() ? look.closedEyesTexture() : look.openEyesTexture();
	}

	@Override
	public ResourceLocation getAnimationResource(T animatable) {
		return animatable.isBaby() ? babyAnimation : super.getAnimationResource(animatable);
	}

	@Override
	public void setCustomAnimations(T animatable, long instanceId, AnimationState<T> animationState) {
		GeoBone head = getAnimationProcessor().getBone(headBone);
		if (head == null) {
			return;
		}
		// Weight of the look direction against the animated head rotation, faded in and out of an animation.
		float look = 1.0F - animatable.getHeadBlend(animationState.getPartialTick());
		if (look <= 0.0F) {
			return;
		}
		EntityModelData data = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
		if (data == null) {
			return;
		}
		float pitch = data.headPitch() * Mth.DEG_TO_RAD;
		float yaw = data.netHeadYaw() * Mth.DEG_TO_RAD;
		if (addsLookToAnimation(animatable)) {
			head.setRotX(head.getRotX() + look * pitch);
			head.setRotY(head.getRotY() + look * yaw);
		} else {
			head.setRotX(Mth.lerp(look, head.getRotX(), pitch));
			head.setRotY(Mth.lerp(look, head.getRotY(), yaw));
		}
	}

	/** Resources of one look of an animal. */
	public record Look(ResourceLocation model, ResourceLocation openEyesTexture, ResourceLocation closedEyesTexture) {
	}
}
