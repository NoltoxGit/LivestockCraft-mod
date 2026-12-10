package fr.noltox.livestockcraft.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import fr.noltox.livestockcraft.entity.BovineEntity;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cancels an active rodeo before {@link ServerPlayer#disconnect()} detaches/saves the player, so disconnecting
 * players always reconnect dismounted and never carry or remove the ridden bovine.
 */
@Mixin(ServerPlayer.class)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
@SuppressWarnings({"PMD.UnusedPrivateMethod", "PMD.UnusedFormalParameter"})
public class ServerPlayerDisconnectMixin {

	@Inject(method = "disconnect", at = @At("HEAD"))
	private void livestockcraft$cancelRodeoOnDisconnect(CallbackInfo ci) {
		ServerPlayer self = (ServerPlayer) (Object) this;
		if (self.getVehicle() instanceof BovineEntity bovine) {
			bovine.cancelRodeoForDisconnect(self);
		}
	}
}
