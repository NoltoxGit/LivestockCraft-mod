package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.accessory.AccessorySlot;
import fr.noltox.livestockcraft.domestication.BovineDomestication;
import fr.noltox.livestockcraft.domestication.BreedPath;
import fr.noltox.livestockcraft.domestication.BuiltinPathRegistry;
import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.entity.BovineEntity;
import fr.noltox.livestockcraft.item.BovineAccessoryItem;
import fr.noltox.livestockcraft.item.BovineHornItem;
import fr.noltox.livestockcraft.item.BovinePassportItem;
import fr.noltox.livestockcraft.item.BullRopeItem;
import fr.noltox.livestockcraft.item.MilkCanItem;
import fr.noltox.livestockcraft.item.ModFoods;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public final class ModItems {

	private static final int FIRST_DAIRY_EGG_MODEL = 6;
	/** Model of the wild cold Aurochs egg; the cold eggs follow it in {@link #BOVINE_SPAWN_EGG_VARIANTS}. */
	private static final int FIRST_COLD_EGG_MODEL = 9;
	/** Number of breeds of a line after Bos taurus. */
	private static final int LINE_BREEDS = 3;

	/**
	 * One model override on {@link #AUROCHS_SPAWN_EGG}: {@code variant} is the model/translation stem and
	 * {@code texture} is the file stem under {@code textures/item/spawn_egg/}.
	 */
	public record SpawnEggVariant(String variant, String texture) {
	}

	/**
	 * Tamed and domesticated bovine spawn egg model overrides, in {@code custom_model_data} order. Wild Aurochs
	 * uses the base {@link #AUROCHS_SPAWN_EGG} model, and the dairy breeds follow the original overrides 1..5.
	 */
	public static final List<SpawnEggVariant> BOVINE_SPAWN_EGG_VARIANTS = List.of(
		new SpawnEggVariant("tamed_aurochs", "aurochs"),
		new SpawnEggVariant("bos_taurus", "bos_taurus"),
		new SpawnEggVariant("aberdeenshire_hummlies", "aberdeenshire_hummlies"),
		new SpawnEggVariant("angus_doddie", "angus_doddie"),
		new SpawnEggVariant("black_angus", "black_angus"),
		new SpawnEggVariant("black_pie", "black_pie"),
		new SpawnEggVariant("holstein", "holstein"),
		new SpawnEggVariant("prim_holstein", "prim_holstein"),
		new SpawnEggVariant("wild_cold_aurochs", "aurochs_wild_cold"),
		new SpawnEggVariant("tamed_cold_aurochs", "aurochs_cold"),
		new SpawnEggVariant("cold_bos_taurus", "bos_taurus_cold"),
		new SpawnEggVariant("highland", "highland"),
		new SpawnEggVariant("galloway", "galloway"),
		new SpawnEggVariant("shorthorn", "shorthorn"),
		new SpawnEggVariant("vosgienne", "vosgienne"),
		new SpawnEggVariant("ferrandaise", "ferrandaise"),
		new SpawnEggVariant("montbeliarde", "montbeliarde")
	);

	/** Spawns a wild Aurochs. White colors: the egg has its own texture, so the vanilla tint must be neutral. */
	public static final Supplier<Item> AUROCHS_SPAWN_EGG = register("aurochs_spawn_egg",
		() -> LivestockCraft.xplat().createSpawnEgg(ModEntities.BOVINE, 0xFFFFFF, 0xFFFFFF, new Item.Properties())
	);

	/** Right-click a bovine to read its passport. */
	public static final Supplier<Item> BOVINE_PASSPORT = register("bovine_passport",
		() -> new BovinePassportItem(new Item.Properties().stacksTo(1))
	);

	/** Selected grain that can steer a bovine calf towards the beef line. */
	public static final Supplier<Item> EXCELLENCE_POUCH = register("excellence_pouch",
		() -> new Item(new Item.Properties())
	);

	/** Milk of the cold mixed cows: works like vanilla milk and is in the {@code c:buckets/milk} tag. */
	public static final Supplier<Item> COLD_MILK_BUCKET = milkBucket("cold_milk_bucket");

	/** Milk of the future warm line: nothing gives it yet. */
	public static final Supplier<Item> WARM_MILK_BUCKET = milkBucket("warm_milk_bucket");

	/** Dropped by adult bovines and used to play a bovine call. */
	public static final Supplier<Item> BOVINE_HORN = register("bovine_horn",
		() -> new BovineHornItem(new Item.Properties().stacksTo(1))
	);

	/** Right-click a domesticated adult bovine to mount it for a rodeo mini-game. */
	public static final Supplier<Item> BULL_ROPE = register("bull_rope",
		() -> new BullRopeItem(new Item.Properties().stacksTo(1))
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
	public static final Supplier<Item> MEAT_GRINDER = register("meat_grinder",
		() -> new BlockItem(ModBlocks.MEAT_GRINDER.get(), new Item.Properties())
	);

	/** Block item for the Milk Can; one per slot, like a shulker box. */
	public static final Supplier<Item> MILK_CAN = register("milk_can",
		() -> new MilkCanItem(ModBlocks.MILK_CAN.get(), new Item.Properties().stacksTo(1))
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
				output.accept(COLD_MILK_BUCKET.get());
				output.accept(WARM_MILK_BUCKET.get());
				output.accept(BOVINE_HORN.get());
				output.accept(BULL_ROPE.get());
				output.accept(MEAT_GRINDER.get());
				output.accept(MILK_CAN.get());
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

	/** Returns the creative spawn egg matching a bovine's tamed state and domestication stage. */
	public static ItemStack bovineSpawnEggFor(boolean tamed, int stage) {
		return bovineSpawnEggFor(tamed, stage, null);
	}

	/** Returns the creative spawn egg matching a temperate bovine's breed. */
	public static ItemStack bovineSpawnEggFor(boolean tamed, int stage, @Nullable BreedPath path) {
		return bovineSpawnEggFor(Climate.TEMPERATE, tamed, stage, path);
	}

	/** Returns the creative spawn egg matching a bovine's climate and breed. */
	public static ItemStack bovineSpawnEggFor(Climate climate, boolean tamed, int stage, @Nullable BreedPath path) {
		if (climate == Climate.COLD) {
			return coldSpawnEggFor(tamed, stage, path);
		}
		int eggStage = BovineDomestication.spawnEggStage(tamed, stage);
		if (eggStage == 0) {
			return new ItemStack(AUROCHS_SPAWN_EGG.get());
		}
		boolean dairyBreed = BuiltinPathRegistry.PRIM_HOLSTEIN.equals(path) && eggStage > BovineDomestication.BOS_TAURUS_STAGE;
		int modelData = dairyBreed
			? FIRST_DAIRY_EGG_MODEL + eggStage - BovineDomestication.BOS_TAURUS_STAGE - 1 : eggStage;
		String variant = BOVINE_SPAWN_EGG_VARIANTS.get(modelData - 1).variant();
		int rate = BovineDomestication.STAGE_THRESHOLDS.get(eggStage);
		// Encode only non-default paths so matching creative and picked eggs keep the same components.
		boolean beefBosTaurus = eggStage == BovineDomestication.BOS_TAURUS_STAGE && BuiltinPathRegistry.BLACK_ANGUS.equals(path);
		return bovineSpawnEgg(variant, rate, modelData, dairyBreed || beefBosTaurus ? path : null, Climate.TEMPERATE);
	}

	/** Cold eggs always carry their climate and, from Bos taurus on, their path (mixed when none is given). */
	private static ItemStack coldSpawnEggFor(boolean tamed, int stage, @Nullable BreedPath path) {
		int eggStage = BovineDomestication.spawnEggStage(tamed, stage);
		boolean beef = BuiltinPathRegistry.SHORTHORN.equals(path);
		int modelData = FIRST_COLD_EGG_MODEL + eggStage
			+ (eggStage > BovineDomestication.BOS_TAURUS_STAGE && !beef ? LINE_BREEDS : 0);
		BreedPath eggPath = null;
		if (eggStage >= BovineDomestication.BOS_TAURUS_STAGE) {
			eggPath = beef ? BuiltinPathRegistry.SHORTHORN : BuiltinPathRegistry.MONTBELIARDE;
		}
		String variant = BOVINE_SPAWN_EGG_VARIANTS.get(modelData - 1).variant();
		int rate = BovineDomestication.STAGE_THRESHOLDS.get(eggStage);
		return bovineSpawnEgg(variant, rate, modelData, eggPath, Climate.COLD);
	}

	private static List<ItemStack> bovineSpawnEggs() {
		return List.of(
			bovineSpawnEggFor(false, 0),
			bovineSpawnEggFor(true, 1),
			bovineSpawnEggFor(true, BovineDomestication.BOS_TAURUS_STAGE),
			bovineSpawnEggFor(true, BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE),
			bovineSpawnEggFor(true, BovineDomestication.ANGUS_DODDIE_STAGE),
			bovineSpawnEggFor(true, BovineDomestication.BLACK_ANGUS_STAGE),
			bovineSpawnEggFor(true, BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE, BuiltinPathRegistry.PRIM_HOLSTEIN),
			bovineSpawnEggFor(true, BovineDomestication.ANGUS_DODDIE_STAGE, BuiltinPathRegistry.PRIM_HOLSTEIN),
			bovineSpawnEggFor(true, BovineDomestication.BLACK_ANGUS_STAGE, BuiltinPathRegistry.PRIM_HOLSTEIN),
			bovineSpawnEggFor(Climate.COLD, false, 0, null),
			bovineSpawnEggFor(Climate.COLD, true, 1, null),
			bovineSpawnEggFor(Climate.COLD, true, BovineDomestication.BOS_TAURUS_STAGE, null),
			bovineSpawnEggFor(Climate.COLD, true, BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE, BuiltinPathRegistry.SHORTHORN),
			bovineSpawnEggFor(Climate.COLD, true, BovineDomestication.ANGUS_DODDIE_STAGE, BuiltinPathRegistry.SHORTHORN),
			bovineSpawnEggFor(Climate.COLD, true, BovineDomestication.BLACK_ANGUS_STAGE, BuiltinPathRegistry.SHORTHORN),
			bovineSpawnEggFor(Climate.COLD, true, BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE, BuiltinPathRegistry.MONTBELIARDE),
			bovineSpawnEggFor(Climate.COLD, true, BovineDomestication.ANGUS_DODDIE_STAGE, BuiltinPathRegistry.MONTBELIARDE),
			bovineSpawnEggFor(Climate.COLD, true, BovineDomestication.BLACK_ANGUS_STAGE, BuiltinPathRegistry.MONTBELIARDE)
		);
	}

	private static Supplier<Item> register(String name, Supplier<Item> factory) {
		return LivestockCraft.xplat().register(BuiltInRegistries.ITEM, name, factory);
	}

	private static Supplier<Item> accessory(String name, AccessorySlot slot) {
		return register(name, () -> new BovineAccessoryItem(slot, name, new Item.Properties().stacksTo(1)));
	}

	/** The craft remainder gives the bucket back when another mod's recipe uses the milk through its tag. */
	private static Supplier<Item> milkBucket(String name) {
		return register(name, () -> new MilkBucketItem(new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
	}

	private static Supplier<Item> food(String name, FoodProperties foodProperties) {
		return register(name, () -> new Item(new Item.Properties().food(foodProperties)));
	}

	private static ItemStack bovineSpawnEgg(String variant, int rate, int customModelData, @Nullable BreedPath path,
		Climate climate) {
		ItemStack stack = new ItemStack(AUROCHS_SPAWN_EGG.get());
		stack.set(DataComponents.ITEM_NAME, Component.translatable("item.livestockcraft." + variant + "_spawn_egg"));
		stack.set(DataComponents.ENTITY_DATA, CustomData.of(BovineEntity.createSpawnEggData(rate, false, path, climate)));
		stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(customModelData));
		return stack;
	}
}
