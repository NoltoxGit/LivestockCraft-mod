package fr.noltox.livestockcraft.item;

import fr.noltox.livestockcraft.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/** Plays one of two bovine calls with the use timing and range of a vanilla goat horn. */
public class BovineHornItem extends Item {

	private static final int USE_DURATION = 7 * 20;
	private static final float HORN_VOLUME = 256.0F / 16.0F;

	public BovineHornItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.getCooldowns().isOnCooldown(this)) {
			return InteractionResultHolder.fail(stack);
		}
		player.startUsingItem(hand);
		player.getCooldowns().addCooldown(this, USE_DURATION);
		if (!level.isClientSide()) {
			SoundEvent call = level.random.nextBoolean() ? ModSounds.BOVINE_HORN_FIRST.get() : ModSounds.BOVINE_HORN_SECOND.get();
			level.playSound(null, player, call, SoundSource.RECORDS, HORN_VOLUME, 1.0F);
			level.gameEvent(player, GameEvent.INSTRUMENT_PLAY, player.position());
			player.awardStat(Stats.ITEM_USED.get(this));
		}
		return InteractionResultHolder.consume(stack);
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return USE_DURATION;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.TOOT_HORN;
	}
}
