package fr.noltox.livestockcraft.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dismount before the player save can take the bovine out of the world as a root vehicle.
 * Closing a LAN world removes guests directly without calling ServerPlayer.disconnect first.
 */
@Mixin(PlayerList.class)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
@SuppressWarnings({"PMD.UnusedPrivateMethod", "PMD.UnusedFormalParameter"})
public class ServerPlayerDisconnectMixin {

	@Inject(method = "remove", at = @At("HEAD"))
	private void livestockcraft$cancelRodeoOnDisconnect(ServerPlayer player, CallbackInfo ci) {
		if (player.getVehicle() instanceof BovineEntity bovine) {
			bovine.cancelRodeoForDisconnect(player);
		}
	}
}
