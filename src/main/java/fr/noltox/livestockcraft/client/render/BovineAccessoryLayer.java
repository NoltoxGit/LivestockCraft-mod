package fr.noltox.livestockcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.noltox.livestockcraft.accessory.AccessorySlot;
import fr.noltox.livestockcraft.entity.BovineEntity;
import fr.noltox.livestockcraft.item.BovineAccessoryItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.List;

/**
 * Renders equipped cosmetic accessories on top of a tamed adult bovine, copying bone transforms from the animated
 * bovine model so each accessory follows the head, body and legs.
 */
public class BovineAccessoryLayer extends GeoRenderLayer<BovineEntity> {

	public BovineAccessoryLayer(GeoRenderer<BovineEntity> renderer) {
		super(renderer);
	}

	@Override
	public void render(PoseStack poseStack, BovineEntity animatable, BakedGeoModel bakedModel,
		@Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer,
		float partialTick, int packedLight, int packedOverlay) {
		if (buffer == null || !animatable.canWearAccessories()) {
			return;
		}
		for (AccessorySlot slot : AccessorySlot.VALUES) {
			ItemStack stack = animatable.getAccessory(slot);
			if (stack.isEmpty() || !(stack.getItem() instanceof BovineAccessoryItem item)) {
				continue;
			}
			BakedGeoModel accessoryModel = GeckoLibCache.getBakedModels().get(item.modelLocation());
			if (accessoryModel == null) {
				continue;
			}
			syncModelBones(bakedModel, accessoryModel);
			RenderType accessoryType = RenderType.entityCutoutNoCull(item.textureLocation());
			getRenderer().reRender(accessoryModel, poseStack, bufferSource, animatable, accessoryType,
				bufferSource.getBuffer(accessoryType), partialTick, packedLight, packedOverlay, 0xFFFFFFFF);
		}
	}

	private static void syncModelBones(BakedGeoModel sourceModel, BakedGeoModel targetModel) {
		List<GeoBone> sourceRoots = sourceModel.topLevelBones();
		List<GeoBone> targetRoots = targetModel.topLevelBones();
		boolean singleRootFallback = sourceRoots.size() == 1 && targetRoots.size() == 1;
		for (GeoBone targetRoot : targetRoots) {
			GeoBone sourceRoot = findBone(sourceRoots, targetRoot.getName());
			if (sourceRoot == null && singleRootFallback) {
				sourceRoot = sourceRoots.get(0);
			}
			syncBoneRecursive(sourceRoots, targetRoot, sourceRoot);
		}
	}

	private static void syncBoneRecursive(List<GeoBone> sourceRoots, GeoBone targetBone, @Nullable GeoBone sourceBone) {
		if (sourceBone != null) {
			targetBone.updateRotation(sourceBone.getRotX(), sourceBone.getRotY(), sourceBone.getRotZ());
			targetBone.updatePosition(sourceBone.getPosX(), sourceBone.getPosY(), sourceBone.getPosZ());
			targetBone.updateScale(sourceBone.getScaleX(), sourceBone.getScaleY(), sourceBone.getScaleZ());
		}
		for (GeoBone child : targetBone.getChildBones()) {
			syncBoneRecursive(sourceRoots, child, findBone(sourceRoots, child.getName()));
		}
	}

	@Nullable
	private static GeoBone findBone(List<GeoBone> bones, String name) {
		for (GeoBone bone : bones) {
			if (bone.getName().equals(name)) {
				return bone;
			}
			GeoBone found = findBone(bone.getChildBones(), name);
			if (found != null) {
				return found;
			}
		}
		return null;
	}
}
