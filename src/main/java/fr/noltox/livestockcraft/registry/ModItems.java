package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.accessory.AccessorySlot;
import fr.noltox.livestockcraft.domestication.bovine.BovineDomestication;
import fr.noltox.livestockcraft.domestication.bovine.BreedPath;
import fr.noltox.livestockcraft.domestication.bovine.BuiltinPathRegistry;
import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.domestication.chicken.ChickenDomestication;
import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import fr.noltox.livestockcraft.entity.chicken.ChickenEntity;
import fr.noltox.livestockcraft.entity.pig.PigEntity;
import fr.noltox.livestockcraft.item.BovineAccessoryItem;
import fr.noltox.livestockcraft.item.BovineHornItem;
import fr.noltox.livestockcraft.item.PassportItem;
import fr.noltox.livestockcraft.item.BullRopeItem;
import fr.noltox.livestockcraft.item.MilkCanItem;
import fr.noltox.livestockcraft.item.ModFoods;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public final class ModItems {

	/** Index of the wild cold Aurochs egg in {@link #BOVINE_SPAWN_EGGS}; the other cold eggs follow it. */
	private static final int FIRST_COLD_EGG = 9;
	private static final int FIRST_WARM_EGG = 18;
	/** Number of breeds of a line after Bos taurus. */
	private static final int LINE_BREEDS = 3;

	/** Spawns a wild Aurochs. */
	public static final Supplier<Item> AUROCHS_SPAWN_EGG = register("aurochs_spawn_egg", () -> createSpawnEgg(ModEntities.BOVINE, new Item.Properties()));

	/**
	 * Every bovine spawn egg, in creative tab order. For each climate: the wild and tamed Aurochs, Bos taurus, then the
	 * breeds of its two lines. {@link #bovineSpawnEggFor} relies on this order.
	 */
	public static final List<Supplier<Item>> BOVINE_SPAWN_EGGS = List.of(
		AUROCHS_SPAWN_EGG,
		spawnEgg("tamed_aurochs", 1, null, Climate.TEMPERATE),
		spawnEgg("bos_taurus", BovineDomestication.BOS_TAURUS_STAGE, BuiltinPathRegistry.PRIM_HOLSTEIN, Climate.TEMPERATE),
		spawnEgg("aberdeenshire_hummlies", BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE, BuiltinPathRegistry.BLACK_ANGUS, Climate.TEMPERATE),
		spawnEgg("angus_doddie", BovineDomestication.ANGUS_DODDIE_STAGE, BuiltinPathRegistry.BLACK_ANGUS, Climate.TEMPERATE),
		spawnEgg("black_angus", BovineDomestication.BLACK_ANGUS_STAGE, BuiltinPathRegistry.BLACK_ANGUS, Climate.TEMPERATE),
		spawnEgg("pie_noir", BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE, BuiltinPathRegistry.PRIM_HOLSTEIN, Climate.TEMPERATE),
		spawnEgg("holstein", BovineDomestication.ANGUS_DODDIE_STAGE, BuiltinPathRegistry.PRIM_HOLSTEIN, Climate.TEMPERATE),
		spawnEgg("prim_holstein", BovineDomestication.BLACK_ANGUS_STAGE, BuiltinPathRegistry.PRIM_HOLSTEIN, Climate.TEMPERATE),
		spawnEgg("wild_woolly_aurochs", 0, null, Climate.COLD),
		spawnEgg("tamed_woolly_aurochs", 1, null, Climate.COLD),
		spawnEgg("woolly_bos_taurus", BovineDomestication.BOS_TAURUS_STAGE, BuiltinPathRegistry.MONTBELIARDE, Climate.COLD),
		spawnEgg("highland", BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE, BuiltinPathRegistry.SHORTHORN, Climate.COLD),
		spawnEgg("galloway", BovineDomestication.ANGUS_DODDIE_STAGE, BuiltinPathRegistry.SHORTHORN, Climate.COLD),
		spawnEgg("shorthorn", BovineDomestication.BLACK_ANGUS_STAGE, BuiltinPathRegistry.SHORTHORN, Climate.COLD),
		spawnEgg("vosgienne", BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE, BuiltinPathRegistry.MONTBELIARDE, Climate.COLD),
		spawnEgg("ferrandaise", BovineDomestication.ANGUS_DODDIE_STAGE, BuiltinPathRegistry.MONTBELIARDE, Climate.COLD),
		spawnEgg("montbeliarde", BovineDomestication.BLACK_ANGUS_STAGE, BuiltinPathRegistry.MONTBELIARDE, Climate.COLD),
		spawnEgg("wild_humped_aurochs", 0, null, Climate.WARM),
		spawnEgg("tamed_humped_aurochs", 1, null, Climate.WARM),
		spawnEgg("humped_bos_taurus", BovineDomestication.BOS_TAURUS_STAGE, BuiltinPathRegistry.AMZ, Climate.WARM),
		spawnEgg("watusi", BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE, BuiltinPathRegistry.NDAMA, Climate.WARM),
		spawnEgg("afrikaner", BovineDomestication.ANGUS_DODDIE_STAGE, BuiltinPathRegistry.NDAMA, Climate.WARM),
		spawnEgg("n_dama", BovineDomestication.BLACK_ANGUS_STAGE, BuiltinPathRegistry.NDAMA, Climate.WARM),
		spawnEgg("red_sindhi", BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE, BuiltinPathRegistry.AMZ, Climate.WARM),
		spawnEgg("sahiwal", BovineDomestication.ANGUS_DODDIE_STAGE, BuiltinPathRegistry.AMZ, Climate.WARM),
		spawnEgg("australian_milking_zebu", BovineDomestication.BLACK_ANGUS_STAGE, BuiltinPathRegistry.AMZ, Climate.WARM)
	);

	public static final List<Supplier<Item>> PIG_SPAWN_EGGS =
		PigEntity.SKINS.stream()
			.map(breed -> {
				int rate = PigEntity.STAGES.get(PigEntity.SKINS.indexOf(breed));
				String eggId = rate == 0 ? "wild_boar" : rate == 5 ? "tamed_wild_boar" : breed;
				return register(eggId + "_spawn_egg",
					()
						-> createSpawnEgg(ModEntities.PIG,
							new Item.Properties().component(
								DataComponents.ENTITY_DATA, CustomData.of(PigEntity.createSpawnEggData(rate, Climate.TEMPERATE)))));
			})
			.toList();
	/**
	 * Every chicken spawn egg: the temperate, cold then warm line, each by stage of {@link ChickenDomestication}. The sex is random.
	 */
	public static final List<Supplier<Item>> CHICKEN_SPAWN_EGGS = List.of(
		chickenSpawnEgg("wild_red_junglefowl", 0, Climate.TEMPERATE),
		chickenSpawnEgg("tamed_red_junglefowl", 1, Climate.TEMPERATE),
		chickenSpawnEgg("brahma", 2, Climate.TEMPERATE),
		chickenSpawnEgg("dorking", 3, Climate.TEMPERATE),
		chickenSpawnEgg("sussex", 4, Climate.TEMPERATE),
		chickenSpawnEgg("wild_feathered_red_junglefowl", 0, Climate.COLD),
		chickenSpawnEgg("tamed_feathered_red_junglefowl", 1, Climate.COLD),
		chickenSpawnEgg("houdan", 2, Climate.COLD),
		chickenSpawnEgg("cochin", 3, Climate.COLD),
		chickenSpawnEgg("faverolles", 4, Climate.COLD),
		chickenSpawnEgg("wild_naked_neck_red_junglefowl", 0, Climate.WARM),
		chickenSpawnEgg("tamed_naked_neck_red_junglefowl", 1, Climate.WARM),
		chickenSpawnEgg("transylvanian_naked_neck", 2, Climate.WARM),
		chickenSpawnEgg("malay_game", 3, Climate.WARM),
		chickenSpawnEgg("leghorn", 4, Climate.WARM)
	);

	public static final Supplier<Item> COLD_EGG = register("cold_egg", () -> new EggItem(new Item.Properties().stacksTo(16)));
	public static final Supplier<Item> WARM_EGG = register("warm_egg", () -> new EggItem(new Item.Properties().stacksTo(16)));

	/** Right-click a bovine or a chicken to read its passport. */
	public static final Supplier<Item> CATTLE_PASSPORT = register("cattle_passport",
		() -> new PassportItem(new Item.Properties().stacksTo(1))
	);

	/** Selected grain that can steer a bovine calf towards the beef line. */
	public static final Supplier<Item> EXCELLENCE_POUCH = register("excellence_pouch",
		() -> new Item(new Item.Properties())
	);

	/** Milk of the cold mixed cows: works like vanilla milk and is in the {@code c:buckets/milk} tag. */
	public static final Supplier<Item> ALPINE_MILK_BUCKET = milkBucket("alpine_milk_bucket");

	/** Milk of the future warm line: nothing gives it yet. */
	public static final Supplier<Item> ZEBU_MILK_BUCKET = milkBucket("zebu_milk_bucket");

	/** Dropped by adult bovines and used to play a bovine call. */
	public static final Supplier<Item> BOVINE_HORN = register("bovine_horn",
		() -> new BovineHornItem(new Item.Properties().stacksTo(1))
	);

	/** Right-click a domesticated adult bovine to mount it for a rodeo mini-game. */
	public static final Supplier<Item> BULL_ROPE = register("bull_rope",
		() -> new BullRopeItem(new Item.Properties().stacksTo(1))
	);

	/** Head accessories for tamed adult bovines. */
	public static final Supplier<Item> FLOWER_CROWN = accessory("flower_crown", AccessorySlot.HEAD, Rarity.COMMON);
	public static final Supplier<Item> LEATHER_CATTLE_HALTER = accessory("leather_cattle_halter", AccessorySlot.HEAD, Rarity.COMMON);
	public static final Supplier<Item> FLAT_NOSE_CATTLE_HALTER = accessory("flat_nose_cattle_halter", AccessorySlot.HEAD, Rarity.COMMON);
	public static final Supplier<Item> BULL_RING = accessory("bull_ring", AccessorySlot.HEAD, Rarity.COMMON);
	public static final Supplier<Item> COWBELL = accessory("cowbell", AccessorySlot.HEAD, Rarity.COMMON);
	public static final Supplier<Item> AWARD_ROSETTE = accessory("award_rosette", AccessorySlot.HEAD, Rarity.RARE);

	/** Body accessories for tamed adult bovines. */
	public static final Supplier<Item> TRICOLOR_SASH = accessory("tricolor_sash", AccessorySlot.BODY, Rarity.RARE);
	public static final Supplier<Item> NECK_SASH = accessory("neck_sash", AccessorySlot.BODY, Rarity.RARE);
	public static final Supplier<Item> CATTLE_BLANKET = accessory("cattle_blanket", AccessorySlot.BODY, Rarity.COMMON);

	/** Meats and processed patties. */
	public static final Supplier<Item> TOUGH_BEEF = food("tough_beef", ModFoods.TOUGH_BEEF);
	public static final Supplier<Item> COOKED_TOUGH_BEEF = food("cooked_tough_beef", ModFoods.COOKED_TOUGH_BEEF);
	public static final Supplier<Item> BEEF_PATTY = food("beef_patty", ModFoods.BEEF_PATTY);
	public static final Supplier<Item> COOKED_BEEF_PATTY = food("cooked_beef_patty", ModFoods.COOKED_BEEF_PATTY);
	public static final Supplier<Item> PRIME_BEEF = food("prime_beef", ModFoods.PRIME_BEEF);
	public static final Supplier<Item> COOKED_PRIME_BEEF = food("cooked_prime_beef", ModFoods.COOKED_PRIME_BEEF);

	/** Block item for the 3D Meat Grinder. */
	public static final Supplier<Item> MEAT_GRINDER = register("meat_grinder",
		() -> new BlockItem(ModBlocks.MEAT_GRINDER.get(), new Item.Properties())
	);

	/** Block item for the Electric Meat Grinder. */
	public static final Supplier<Item> ELECTRIC_MEAT_GRINDER = register("electric_meat_grinder",
		() -> new BlockItem(ModBlocks.ELECTRIC_MEAT_GRINDER.get(), new Item.Properties())
	);

	/** Block item for the Milk Can; one per slot, like a shulker box. */
	public static final Supplier<Item> MILK_CAN = register("milk_can",
		() -> new MilkCanItem(ModBlocks.MILK_CAN.get(), new Item.Properties().stacksTo(1))
	);

	public static final Supplier<Item> PIG_TROUGH = register("pig_trough",
		() -> new BlockItem(ModBlocks.PIG_TROUGH.get(), new Item.Properties())
	);

	public static final Supplier<Item> CHICKEN_NEST = register("chicken_nest",
		() -> new BlockItem(ModBlocks.CHICKEN_NEST.get(), new Item.Properties())
	);

	public static final Supplier<Item> CHICKEN_COOP = register("chicken_coop",
		() -> new BlockItem(ModBlocks.CHICKEN_COOP.get(), new Item.Properties())
	);

	public static final Supplier<CreativeModeTab> TAB = LivestockCraft.xplat().register(
		BuiltInRegistries.CREATIVE_MODE_TAB, "main",
		() -> LivestockCraft.xplat().creativeTabBuilder()
			.title(Component.translatable("itemGroup.livestockcraft"))
			.icon(() -> new ItemStack(AUROCHS_SPAWN_EGG.get()))
			.displayItems((parameters, output) -> {
				BOVINE_SPAWN_EGGS.forEach(egg -> output.accept(egg.get()));
				PIG_SPAWN_EGGS.forEach(egg -> output.accept(egg.get()));
				CHICKEN_SPAWN_EGGS.forEach(egg -> output.accept(egg.get()));
				output.accept(COLD_EGG.get());
				output.accept(WARM_EGG.get());
				output.accept(CHICKEN_NEST.get());
				output.accept(CHICKEN_COOP.get());
				output.accept(CATTLE_PASSPORT.get());
				output.accept(EXCELLENCE_POUCH.get());
				output.accept(ALPINE_MILK_BUCKET.get());
				output.accept(ZEBU_MILK_BUCKET.get());
				output.accept(BOVINE_HORN.get());
				output.accept(BULL_ROPE.get());
				output.accept(MEAT_GRINDER.get());
				output.accept(ELECTRIC_MEAT_GRINDER.get());
				output.accept(MILK_CAN.get());
				output.accept(PIG_TROUGH.get());
				output.accept(TOUGH_BEEF.get());
				output.accept(COOKED_TOUGH_BEEF.get());
				output.accept(BEEF_PATTY.get());
				output.accept(COOKED_BEEF_PATTY.get());
				output.accept(PRIME_BEEF.get());
				output.accept(COOKED_PRIME_BEEF.get());
				output.accept(FLOWER_CROWN.get());
				output.accept(LEATHER_CATTLE_HALTER.get());
				output.accept(FLAT_NOSE_CATTLE_HALTER.get());
				output.accept(BULL_RING.get());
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

	/** Returns the spawn egg matching a bovine's climate and breed. */
	public static ItemStack bovineSpawnEggFor(Climate climate, boolean tamed, int stage, @Nullable BreedPath path) {
		int eggStage = BovineDomestication.spawnEggStage(tamed, stage);
		BreedPath beefPath = BuiltinPathRegistry.line(climate, true, true);
		boolean beef = beefPath.equals(path);
		// Each climate lists its beef breeds before its dairy or mixed ones.
		boolean secondLine = eggStage > BovineDomestication.BOS_TAURUS_STAGE && !beef;
		int firstEgg = switch (climate) {
			case TEMPERATE -> 0;
			case COLD -> FIRST_COLD_EGG;
			case WARM -> FIRST_WARM_EGG;
		};
		int index = firstEgg + eggStage + (secondLine ? LINE_BREEDS : 0);
		ItemStack stack = new ItemStack(BOVINE_SPAWN_EGGS.get(index).get());
		// Both lines share the Bos taurus egg, which spawns the dairy or mixed one: a picked beef one keeps its line.
		if (eggStage == BovineDomestication.BOS_TAURUS_STAGE && beef) {
			stack.set(DataComponents.ENTITY_DATA, spawnEggData(eggStage, beefPath, climate));
		}
		return stack;
	}

	/** Returns the spawn egg matching a chicken's climate and stage. */
	public static ItemStack chickenSpawnEggFor(Climate climate, int stage) {
		int line = switch (climate) {
			case TEMPERATE -> 0;
			case COLD -> 1;
			case WARM -> 2;
		};
		return new ItemStack(CHICKEN_SPAWN_EGGS.get(line * ChickenDomestication.STAGE_THRESHOLDS.size() + stage).get());
	}

	private static Supplier<Item> register(String name, Supplier<Item> factory) {
		return LivestockCraft.xplat().register(BuiltInRegistries.ITEM, name, factory);
	}

	private static Supplier<Item> accessory(String name, AccessorySlot slot, Rarity rarity) {
		return register(name, () -> new BovineAccessoryItem(slot, name, new Item.Properties().stacksTo(1).rarity(rarity)));
	}

	/** The craft remainder gives the bucket back when another mod's recipe uses the milk through its tag. */
	private static Supplier<Item> milkBucket(String name) {
		return register(name, () -> new MilkBucketItem(new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
	}

	private static Supplier<Item> food(String name, FoodProperties foodProperties) {
		return register(name, () -> new Item(new Item.Properties().food(foodProperties)));
	}

	/** The egg carries its breed by default, so {@code /give} gets the right bovine too. */
	private static Supplier<Item> spawnEgg(String breed, int stage, @Nullable BreedPath path, Climate climate) {
		return register(breed + "_spawn_egg", () -> createSpawnEgg(
			ModEntities.BOVINE, new Item.Properties().component(DataComponents.ENTITY_DATA, spawnEggData(stage, path, climate))));
	}

	private static Supplier<Item> chickenSpawnEgg(String breed, int stage, Climate climate) {
		int rate = ChickenDomestication.STAGE_THRESHOLDS.get(stage);
		return register(breed + "_spawn_egg", () -> createSpawnEgg(ModEntities.CHICKEN, new Item.Properties()
			.component(DataComponents.ENTITY_DATA, CustomData.of(ChickenEntity.createSpawnEggData(rate, climate)))));
	}

	private static CustomData spawnEggData(int stage, @Nullable BreedPath path, Climate climate) {
		int rate = BovineDomestication.STAGE_THRESHOLDS.get(stage);
		return CustomData.of(BovineEntity.createSpawnEggData(rate, false, path, climate));
	}

	/** White colors: the eggs have their own textures, so the vanilla tint must be neutral. */
	private static Item createSpawnEgg(Supplier<? extends EntityType<? extends Mob>> type, Item.Properties properties) {
		return LivestockCraft.xplat().createSpawnEgg(type, 0xFFFFFF, 0xFFFFFF, properties);
	}
}
