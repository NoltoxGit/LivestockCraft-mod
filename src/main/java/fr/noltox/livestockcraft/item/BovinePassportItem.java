package fr.noltox.livestockcraft.item;

import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/**
 * Right-click a bovine to open its passport: the bovine in 3D and its breed, domestication rate and age. Reads the
 * bovine's synced data on the client; nothing is stored in the item.
 */
public class BovinePassportItem extends Item {

	/** Opens the passport screen. Set by the client entrypoint; does nothing on a dedicated server. */
	private static Consumer<BovineEntity> screenOpener = bovine -> {
	};

	public BovinePassportItem(Properties properties) {
		super(properties);
	}

	/** Called once by the client setup: common code must not reference the client-only screen class. */
	public static void setScreenOpener(Consumer<BovineEntity> opener) {
		screenOpener = opener;
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
		if (!(target instanceof BovineEntity bovine)) {
			return InteractionResult.PASS;
		}
		if (player.level().isClientSide) {
			screenOpener.accept(bovine);
		}
		return InteractionResult.sidedSuccess(player.level().isClientSide);
	}
}
