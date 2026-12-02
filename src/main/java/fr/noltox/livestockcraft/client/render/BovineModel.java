package fr.noltox.livestockcraft.client.render;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.entity.BovineEntity;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/**
 * One aurochs model and texture for every bovine. The head bone follows the look direction, except while
 * grazing: the graze animation then drives the head alone.
 */
public class BovineModel extends DefaultedEntityGeoModel<BovineEntity> {

	public BovineModel() {
		super(LivestockCraft.id("aurochs"), "head");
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
		head.setRotX(Mth.lerp(look, head.getRotX(), data.headPitch() * Mth.DEG_TO_RAD));
		head.setRotY(Mth.lerp(look, head.getRotY(), data.netHeadYaw() * Mth.DEG_TO_RAD));
	}
}
