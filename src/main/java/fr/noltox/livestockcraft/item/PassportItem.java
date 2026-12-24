package fr.noltox.livestockcraft.item;

import fr.noltox.livestockcraft.entity.DomesticAnimal;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/**
 * Right-click a LivestockCraft animal to open its passport: the animal in 3D and its breed, domestication rate and age. Reads the
 * animal's synced data on the client; nothing is stored in the item.
 */
public class PassportItem extends Item {

	/** Opens the passport screen. Set by the client entrypoint; does nothing on a dedicated server. */
	private static Consumer<DomesticAnimal> screenOpener = animal -> {
	};

	public PassportItem(Properties properties) {
		super(properties);
	}

	/** Called once by the client setup: common code must not reference the client-only screen class. */
	public static void setScreenOpener(Consumer<DomesticAnimal> opener) {
		screenOpener = opener;
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
		if (!(target instanceof DomesticAnimal animal)) {
			return InteractionResult.PASS;
		}
		if (player.level().isClientSide) {
			screenOpener.accept(animal);
		}
		return InteractionResult.sidedSuccess(player.level().isClientSide);
	}
}
