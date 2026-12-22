package fr.noltox.livestockcraft.item;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Right-click a domesticated adult bovine to mount it and start the rodeo mini-game.
 */
public class BullRopeItem extends Item {

	public BullRopeItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
		if (!(target instanceof BovineEntity bovine) || !bovine.isAvailableForRodeo() || player.isPassenger()) {
			return InteractionResult.PASS;
		}
		if (!player.level().isClientSide) {
			if (!LivestockCraft.config().rodeo().enabled()) {
				player.displayClientMessage(Component.translatable("livestockcraft.rodeo.disabled"), true);
			} else if (!bovine.isTamed()) {
				player.displayClientMessage(Component.translatable("livestockcraft.rodeo.needTamed"), true);
			} else if (bovine.isBaby()) {
				player.displayClientMessage(Component.translatable("livestockcraft.rodeo.tooYoung"), true);
			} else if (player instanceof ServerPlayer serverPlayer) {
				bovine.startRodeo(serverPlayer);
			}
		}
		return InteractionResult.sidedSuccess(player.level().isClientSide);
	}
}
