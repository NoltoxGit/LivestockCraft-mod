package fr.noltox.livestockcraft.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import fr.noltox.livestockcraft.client.RodeoClientState;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hides the vanilla XP bar and level number while the rodeo HUD replaces it with the grip gauge.
 */
@Mixin(Gui.class)
@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
@SuppressWarnings("PMD.UnusedPrivateMethod")
public class RodeoGuiMixin {

	@Inject(method = "isExperienceBarVisible", at = @At("HEAD"), cancellable = true)
	private void livestockcraft$hideExperienceBarDuringRodeo(CallbackInfoReturnable<Boolean> cir) {
		if (RodeoClientState.isActive()) {
			cir.setReturnValue(false);
		}
	}
}
