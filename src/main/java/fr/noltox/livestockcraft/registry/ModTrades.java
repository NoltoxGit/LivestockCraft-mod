package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

import java.util.List;
import java.util.function.Supplier;

/** Wandering trader offers: the only survival source of the bovine accessories. */
public final class ModTrades {

	private static final int COMMON_PRICE = 5;
	private static final int COMMON_MAX_USES = 3;
	private static final int RARE_PRICE = 20;
	private static final int RARE_MAX_USES = 1;
	/** Same as the vanilla wandering trader offers. */
	private static final int TRADER_XP = 1;
	private static final float PRICE_MULTIPLIER = 0.05F;

	private static final List<Supplier<Item>> COMMON = List.of(ModItems.FLOWER_CROWN, ModItems.LEATHER_CATTLE_HALTER,
		ModItems.FLAT_NOSE_CATTLE_HALTER, ModItems.BULL_RING, ModItems.COWBELL, ModItems.CATTLE_BLANKET);
	private static final List<Supplier<Item>> RARE = List.of(ModItems.AWARD_ROSETTE, ModItems.TRICOLOR_SASH, ModItems.NECK_SASH);

	private ModTrades() {
	}

	public static void init() {
		// The rare pool is small, so the rare accessories share one entry: one each would make them more frequent than the
		// common ones.
		LivestockCraft.xplat().addWanderingTraderTrades(
			COMMON.stream().map(item -> offer(List.of(item), COMMON_PRICE, COMMON_MAX_USES)).toList(),
			List.of(offer(RARE, RARE_PRICE, RARE_MAX_USES)));
	}

	/** Sells one of {@code items}, picked at random for each trader. Items are resolved late: NeoForge registers them after init. */
	private static ItemListing offer(List<Supplier<Item>> items, int emeralds, int maxUses) {
		return (trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, emeralds),
			new ItemStack(items.get(random.nextInt(items.size())).get()), maxUses, TRADER_XP, PRICE_MULTIPLIER);
	}
}
