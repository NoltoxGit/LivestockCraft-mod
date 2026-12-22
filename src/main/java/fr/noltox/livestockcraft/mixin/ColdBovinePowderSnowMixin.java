package fr.noltox.livestockcraft.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cold bovines walk on powder snow like goats. The vanilla tag works per entity type, and the
 * climate is per animal, so the check is patched here. Climate is synced, so the client agrees.
 */
@Mixin(PowderSnowBlock.class)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
@SuppressWarnings("PMD.UnusedPrivateMethod")
public class ColdBovinePowderSnowMixin {

	@Inject(method = "canEntityWalkOnPowderSnow", at = @At("HEAD"), cancellable = true)
	private static void livestockcraft$coldBovineWalksOnSnow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (entity instanceof BovineEntity bovine && bovine.getClimate() == Climate.COLD) {
			cir.setReturnValue(true);
		}
	}
}
