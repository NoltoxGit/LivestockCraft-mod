package fr.noltox.livestockcraft.client.render.pig;

import fr.noltox.livestockcraft.client.render.DomesticAnimalModel;
import fr.noltox.livestockcraft.entity.pig.PigEntity;
import java.util.List;

public class PigModel extends DomesticAnimalModel<PigEntity> {
	private final List<Look> adults;
	private final List<Look> babies;
	public PigModel() {
		super("pig");
		adults = PigEntity.SKINS.stream().map(skin -> look("wild_boar_wild".equals(skin) ? "wild_boar" : skin, skin)).toList();
		babies = PigEntity.SKINS.stream().skip(1).map(skin -> skin + "_baby").map(skin -> look(skin, skin)).toList();
	}

	@Override
	protected Look lookOf(PigEntity pig) {
		return pig.isBaby() ? babies.get(Math.max(0, pig.getStage() - 1)) : adults.get(pig.getStage());
	}

	@Override
	protected boolean addsLookToAnimation(PigEntity pig) {
		// Piglet idle has no head keyframes. Adding the look every frame would accumulate yaw and pitch.
		return !pig.isBaby();
	}
}
