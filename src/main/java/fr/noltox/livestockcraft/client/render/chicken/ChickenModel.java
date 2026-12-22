package fr.noltox.livestockcraft.client.render.chicken;

import fr.noltox.livestockcraft.client.render.DomesticAnimalModel;
import fr.noltox.livestockcraft.domestication.chicken.ChickenDomestication;
import fr.noltox.livestockcraft.entity.chicken.ChickenEntity;
import java.util.List;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

/** Models and textures for hens, roosters and chicks of every breed. A rooster is the hen model with its own texture. */
public class ChickenModel extends DomesticAnimalModel<ChickenEntity> {

	/** Looks by stage. */
	private final List<Look> hens = ChickenDomestication.SKIN_IDS.stream().map(skin -> look(skin, skin)).toList();
	private final List<Look> roosters = ChickenDomestication.SKIN_IDS.stream()
		.map(skin -> look(skin, ChickenDomestication.roosterTexture(skin))).toList();
	private final List<Look> chicks = ChickenDomestication.SKIN_IDS.stream().map(ChickenDomestication::chickSkinId)
		.map(skin -> look(skin, skin)).toList();

	public ChickenModel() {
		super("chicken");
	}

	@Override
	protected Look lookOf(ChickenEntity animatable) {
		List<Look> looks = animatable.isBaby() ? chicks : animatable.isRooster() ? roosters : hens;
		return looks.get(animatable.getStage());
	}

	@Override
	public void setCustomAnimations(ChickenEntity animatable, long instanceId, AnimationState<ChickenEntity> animationState) {
		super.setCustomAnimations(animatable, instanceId, animationState);
		float angle = animatable.getWingAngle(animationState.getPartialTick());
		if (angle > 0.0F) {
			raiseWing("left_wing", angle);
			raiseWing("right_wing", angle);
		}
	}

	/** Raises a wing outwards, on the side of the body its pivot is on: the chick models name them the other way round. */
	private void raiseWing(String name, float angle) {
		GeoBone wing = getAnimationProcessor().getBone(name);
		if (wing != null) {
			wing.setRotZ(wing.getRotZ() + Math.signum(wing.getPivotX()) * angle);
		}
	}
}
