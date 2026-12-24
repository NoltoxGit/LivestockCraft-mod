package fr.noltox.livestockcraft.client.render.chicken;

import fr.noltox.livestockcraft.client.render.DomesticAnimalModel;
import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.domestication.chicken.ChickenDomestication;
import fr.noltox.livestockcraft.entity.chicken.ChickenEntity;
import java.util.List;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

/** Models and textures for hens, roosters and chicks of every breed. A rooster is the hen model with its own texture. */
public class ChickenModel extends DomesticAnimalModel<ChickenEntity> {

	private final Looks temperate = looks(Climate.TEMPERATE);
	private final Looks cold = looks(Climate.COLD);
	private final Looks warm = looks(Climate.WARM);

	/** Looks of a climate, by stage. */
	private record Looks(List<Look> hens, List<Look> roosters, List<Look> chicks) {
	}

	public ChickenModel() {
		super("chicken");
	}

	private Looks looks(Climate climate) {
		List<String> skins = ChickenDomestication.skinIds(climate);
		return new Looks(
			skins.stream().map(skin -> look(skin, skin)).toList(),
			skins.stream().map(skin -> look(skin, ChickenDomestication.roosterTexture(skin))).toList(),
			skins.stream().map(ChickenDomestication::chickSkinId).map(skin -> look(skin, skin)).toList()
		);
	}

	@Override
	protected Look lookOf(ChickenEntity animatable) {
		Looks looks = switch (animatable.getClimate()) {
			case TEMPERATE -> temperate;
			case COLD -> cold;
			case WARM -> warm;
		};
		List<Look> byStage = animatable.isBaby() ? looks.chicks() : animatable.isRooster() ? looks.roosters() : looks.hens();
		return byStage.get(animatable.getStage());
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
