package fr.noltox.livestockcraft.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.noltox.livestockcraft.block.MeatGrinderBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

/**
 * Renders the 3D Meat Grinder block with its GeckoLib crank animation and any finished output stack resting in front of
 * the nozzle.
 */
public class MeatGrinderRenderer extends GeoBlockRenderer<MeatGrinderBlockEntity> {

	public MeatGrinderRenderer(BlockEntityRendererProvider.Context context) {
		super(new MeatGrinderModel());
	}

	@Override
	public void render(
		MeatGrinderBlockEntity animatable,
		float partialTick,
		PoseStack poseStack,
		MultiBufferSource bufferSource,
		int packedLight,
		int packedOverlay
	) {
		super.render(animatable, partialTick, poseStack, bufferSource, packedLight, packedOverlay);

		ItemStack output = animatable.getDisplayedOutput();
		if (output.isEmpty()) {
			return;
		}
		poseStack.pushPose();
		poseStack.translate(0.5, 0.16, 0.5);
		rotateBlock(getFacing(animatable), poseStack);
		poseStack.translate(0.0, 0.0, -0.34);
		poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
		poseStack.scale(0.35F, 0.35F, 0.35F);
		Minecraft.getInstance().getItemRenderer().renderStatic(
			output,
			ItemDisplayContext.FIXED,
			packedLight,
			packedOverlay,
			poseStack,
			bufferSource,
			animatable.getLevel(),
			0
		);
		poseStack.popPose();
	}
}
