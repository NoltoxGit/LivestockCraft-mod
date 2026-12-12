package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.accessory.AccessorySlot;
import fr.noltox.livestockcraft.domestication.BovineDomestication;
import fr.noltox.livestockcraft.domestication.DomesticationMath;
import fr.noltox.livestockcraft.entity.BovineEntity;
import fr.noltox.livestockcraft.item.BovineAccessoryItem;
import fr.noltox.livestockcraft.item.BovinePassportItem;
import fr.noltox.livestockcraft.item.BullRopeItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

import java.util.function.Supplier;

public final class ModItems {

	/** Spawns a wild Aurochs. White colors: the egg has its own texture, so the vanilla tint must be neutral. */
	public static final Supplier<Item> AUROCHS_SPAWN_EGG = LivestockCraft.xplat().register(
		BuiltInRegistries.ITEM, "aurochs_spawn_egg",
		() -> LivestockCraft.xplat().createSpawnEgg(ModEntities.BOVINE, 0xFFFFFF, 0xFFFFFF, new Item.Properties())
	);

	/** Right-click a bovine to read its passport. */
	public static final Supplier<Item> BOVINE_PASSPORT = LivestockCraft.xplat().register(
		BuiltInRegistries.ITEM, "bovine_passport",
		() -> new BovinePassportItem(new Item.Properties().stacksTo(1))
	);

	/** Big bag of selected grain. No use yet: it will steer breeding towards the beef family. */
	public static final Supplier<Item> EXCELLENCE_POUCH = LivestockCraft.xplat().register(
		BuiltInRegistries.ITEM, "excellence_pouch", () -> new Item(new Item.Properties())
	);

	/** Dropped by adult bovines. No use yet. */
	public static final Supplier<Item> BOVINE_HORN = LivestockCraft.xplat().register(
		BuiltInRegistries.ITEM, "bovine_horn", () -> new Item(new Item.Properties())
	);

	/** Right-click a domesticated adult bovine to mount it for a rodeo mini-game. */
	public static final Supplier<Item> BULL_ROPE = LivestockCraft.xplat().register(
		BuiltInRegistries.ITEM, "bull_rope", () -> new BullRopeItem(new Item.Properties().stacksTo(1))
	);

	/** Head accessories for tamed adult bovines. */
	public static final Supplier<Item> FLOWER_CROWN = accessory("flower_crown", AccessorySlot.HEAD);
	public static final Supplier<Item> LEATHER_HALTER = accessory("leather_halter", AccessorySlot.HEAD);
	public static final Supplier<Item> FLAT_NOSE_HALTER = accessory("flat_nose_halter", AccessorySlot.HEAD);
	public static final Supplier<Item> NOSE_RING = accessory("nose_ring", AccessorySlot.HEAD);
	public static final Supplier<Item> COWBELL = accessory("cowbell", AccessorySlot.HEAD);
	public static final Supplier<Item> AWARD_ROSETTE = accessory("award_rosette", AccessorySlot.HEAD);

	/** Body accessories for tamed adult bovines. */
	public static final Supplier<Item> TRICOLOR_SASH = accessory("tricolor_sash", AccessorySlot.BODY);
	public static final Supplier<Item> NECK_SASH = accessory("neck_sash", AccessorySlot.BODY);
	public static final Supplier<Item> CATTLE_BLANKET = accessory("cattle_blanket", AccessorySlot.BODY);

	/** Legs accessories for tamed adult bovines. */
	public static final Supplier<Item> LEG_BRACELETS = accessory("leg_bracelets", AccessorySlot.LEGS);

	public static final Supplier<CreativeModeTab> TAB = LivestockCraft.xplat().register(
		BuiltInRegistries.CREATIVE_MODE_TAB, "main",
		() -> LivestockCraft.xplat().creativeTabBuilder()
			.title(Component.translatable("itemGroup.livestockcraft"))
			.icon(() -> new ItemStack(AUROCHS_SPAWN_EGG.get()))
			.displayItems((parameters, output) -> {
				output.acceptAll(bovineSpawnEggs());
				output.accept(BOVINE_PASSPORT.get());
				output.accept(EXCELLENCE_POUCH.get());
				output.accept(BOVINE_HORN.get());
				output.accept(BULL_ROPE.get());
				output.accept(FLOWER_CROWN.get());
				output.accept(LEATHER_HALTER.get());
				output.accept(FLAT_NOSE_HALTER.get());
				output.accept(NOSE_RING.get());
				output.accept(COWBELL.get());
				output.accept(AWARD_ROSETTE.get());
				output.accept(TRICOLOR_SASH.get());
				output.accept(NECK_SASH.get());
				output.accept(CATTLE_BLANKET.get());
				output.accept(LEG_BRACELETS.get());
			})
			.build()
	);

	private ModItems() {
	}

	public static void init() {
		LivestockCraft.xplat().addToCreativeTab(CreativeModeTabs.SPAWN_EGGS, ModItems::bovineSpawnEggs);
	}

	private static List<ItemStack> bovineSpawnEggs() {
		int tamedRate = BovineDomestication.STAGE_THRESHOLDS.get(1);
		int bosTaurusRate = BovineDomestication.STAGE_THRESHOLDS.get(BovineDomestication.BOS_TAURUS_STAGE);
		int aberdeenshireHummliesRate = BovineDomestication.STAGE_THRESHOLDS.get(BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE);
		int angusDoddieRate = BovineDomestication.STAGE_THRESHOLDS.get(BovineDomestication.ANGUS_DODDIE_STAGE);
		int blackAngusRate = BovineDomestication.STAGE_THRESHOLDS.get(BovineDomestication.BLACK_ANGUS_STAGE);
		return List.of(
			new ItemStack(AUROCHS_SPAWN_EGG.get()),
			bovineSpawnEgg("aurochs_calf", DomesticationMath.MIN_RATE, true),
			bovineSpawnEgg("tamed_aurochs", tamedRate, false),
			bovineSpawnEgg("tamed_aurochs_calf", tamedRate, true),
			bovineSpawnEgg("bos_taurus", bosTaurusRate, false),
			bovineSpawnEgg("bos_taurus_calf", bosTaurusRate, true),
			bovineSpawnEgg("aberdeenshire_hummlies", aberdeenshireHummliesRate, false),
			bovineSpawnEgg("aberdeenshire_hummlies_calf", aberdeenshireHummliesRate, true),
			bovineSpawnEgg("angus_doddie", angusDoddieRate, false),
			bovineSpawnEgg("angus_doddie_calf", angusDoddieRate, true),
			bovineSpawnEgg("black_angus", blackAngusRate, false),
			bovineSpawnEgg("black_angus_calf", blackAngusRate, true)
		);
	}

	private static Supplier<Item> accessory(String name, AccessorySlot slot) {
		return LivestockCraft.xplat().register(
			BuiltInRegistries.ITEM, name,
			() -> new BovineAccessoryItem(slot, name, new Item.Properties().stacksTo(1))
		);
	}

	private static ItemStack bovineSpawnEgg(String variant, int rate, boolean calf) {
		ItemStack stack = new ItemStack(AUROCHS_SPAWN_EGG.get());
		stack.set(DataComponents.ITEM_NAME, Component.translatable("item.livestockcraft." + variant + "_spawn_egg"));
		stack.set(DataComponents.ENTITY_DATA, CustomData.of(BovineEntity.createSpawnEggData(rate, calf)));
		return stack;
	}
}
