package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.accessory.AccessorySlot;
import fr.noltox.livestockcraft.domestication.BovineDomestication;
import fr.noltox.livestockcraft.entity.BovineEntity;
import fr.noltox.livestockcraft.item.BovineAccessoryItem;
import fr.noltox.livestockcraft.item.BovinePassportItem;
import fr.noltox.livestockcraft.item.BullRopeItem;
import fr.noltox.livestockcraft.item.ModFoods;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;

import java.util.List;

import java.util.function.Supplier;

public final class ModItems {

	/**
	 * One model override on {@link #AUROCHS_SPAWN_EGG}: {@code variant} is the model/translation stem and
	 * {@code texture} is the file stem under {@code textures/item/spawn_egg/}.
	 */
	public record SpawnEggVariant(String variant, String texture) {
	}

	/**
	 * Tamed and domesticated bovine spawn egg model overrides, in {@code custom_model_data} order starting at {@code 1}
	 * (matching stages 1..5). Wild Aurochs uses the base {@link #AUROCHS_SPAWN_EGG} model ({@code 0}).
	 */
	public static final List<SpawnEggVariant> BOVINE_SPAWN_EGG_VARIANTS = List.of(
		new SpawnEggVariant("tamed_aurochs", "aurochs"),
		new SpawnEggVariant("bos_taurus", "bos_taurus"),
		new SpawnEggVariant("aberdeenshire_hummlies", "aberdeenshire_hummlies"),
		new SpawnEggVariant("angus_doddie", "angus_doddie"),
		new SpawnEggVariant("black_angus", "black_angus")
	);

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

	/** Meats and processed patties. */
	public static final Supplier<Item> TOUGH_BEEF = food("tough_beef", ModFoods.TOUGH_BEEF);
	public static final Supplier<Item> COOKED_TOUGH_BEEF = food("cooked_tough_beef", ModFoods.COOKED_TOUGH_BEEF);
	public static final Supplier<Item> BEEF_PATTY = food("beef_patty", ModFoods.BEEF_PATTY);
	public static final Supplier<Item> COOKED_BEEF_PATTY = food("cooked_beef_patty", ModFoods.COOKED_BEEF_PATTY);
	public static final Supplier<Item> PRIME_BEEF = food("prime_beef", ModFoods.PRIME_BEEF);
	public static final Supplier<Item> COOKED_PRIME_BEEF = food("cooked_prime_beef", ModFoods.COOKED_PRIME_BEEF);

	/** Block item for the 3D Meat Grinder. */
	public static final Supplier<Item> MEAT_GRINDER = LivestockCraft.xplat().register(
		BuiltInRegistries.ITEM, "meat_grinder",
		() -> new BlockItem(ModBlocks.MEAT_GRINDER.get(), new Item.Properties())
	);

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
				output.accept(MEAT_GRINDER.get());
				output.accept(TOUGH_BEEF.get());
				output.accept(COOKED_TOUGH_BEEF.get());
				output.accept(BEEF_PATTY.get());
				output.accept(COOKED_BEEF_PATTY.get());
				output.accept(PRIME_BEEF.get());
				output.accept(COOKED_PRIME_BEEF.get());
				output.accept(FLOWER_CROWN.get());
				output.accept(LEATHER_HALTER.get());
				output.accept(FLAT_NOSE_HALTER.get());
				output.accept(NOSE_RING.get());
				output.accept(COWBELL.get());
				output.accept(AWARD_ROSETTE.get());
				output.accept(TRICOLOR_SASH.get());
				output.accept(NECK_SASH.get());
				output.accept(CATTLE_BLANKET.get());
			})
			.build()
	);

	private ModItems() {
	}

	public static void init() {
		// Loading this class runs the registrations above.
	}

	private static List<ItemStack> bovineSpawnEggs() {
		int tamedRate = BovineDomestication.STAGE_THRESHOLDS.get(1);
		int bosTaurusRate = BovineDomestication.STAGE_THRESHOLDS.get(BovineDomestication.BOS_TAURUS_STAGE);
		int aberdeenshireHummliesRate = BovineDomestication.STAGE_THRESHOLDS.get(BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE);
		int angusDoddieRate = BovineDomestication.STAGE_THRESHOLDS.get(BovineDomestication.ANGUS_DODDIE_STAGE);
		int blackAngusRate = BovineDomestication.STAGE_THRESHOLDS.get(BovineDomestication.BLACK_ANGUS_STAGE);
		return List.of(
			new ItemStack(AUROCHS_SPAWN_EGG.get()),
			bovineSpawnEgg("tamed_aurochs", tamedRate),
			bovineSpawnEgg("bos_taurus", bosTaurusRate),
			bovineSpawnEgg("aberdeenshire_hummlies", aberdeenshireHummliesRate),
			bovineSpawnEgg("angus_doddie", angusDoddieRate),
			bovineSpawnEgg("black_angus", blackAngusRate)
		);
	}

	private static Supplier<Item> accessory(String name, AccessorySlot slot) {
		return LivestockCraft.xplat().register(
			BuiltInRegistries.ITEM, name,
			() -> new BovineAccessoryItem(slot, name, new Item.Properties().stacksTo(1))
		);
	}

	private static Supplier<Item> food(String name, net.minecraft.world.food.FoodProperties foodProperties) {
		return LivestockCraft.xplat().register(
			BuiltInRegistries.ITEM, name,
			() -> new Item(new Item.Properties().food(foodProperties))
		);
	}

	private static ItemStack bovineSpawnEgg(String variant, int rate) {
		ItemStack stack = new ItemStack(AUROCHS_SPAWN_EGG.get());
		stack.set(DataComponents.ITEM_NAME, Component.translatable("item.livestockcraft." + variant + "_spawn_egg"));
		stack.set(DataComponents.ENTITY_DATA, CustomData.of(BovineEntity.createSpawnEggData(rate)));
		for (int i = 0; i < BOVINE_SPAWN_EGG_VARIANTS.size(); i++) {
			if (BOVINE_SPAWN_EGG_VARIANTS.get(i).variant().equals(variant)) {
				stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(i + 1));
				break;
			}
		}
		return stack;
	}
}
