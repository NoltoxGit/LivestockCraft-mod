package fr.noltox.livestockcraft.platform.fabric.datagen;

//? if fabric {
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.block.EggLayingBlock;
import fr.noltox.livestockcraft.block.ElectricMeatGrinderBlock;
import fr.noltox.livestockcraft.block.MilkCanBlock;
import fr.noltox.livestockcraft.block.MilkCanContents;
import fr.noltox.livestockcraft.block.MilkType;
import fr.noltox.livestockcraft.block.PigTroughBlock;
import fr.noltox.livestockcraft.domestication.bovine.BovineDomestication;
import fr.noltox.livestockcraft.domestication.bovine.BreedPath;
import fr.noltox.livestockcraft.domestication.bovine.BuiltinPathRegistry;
import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.domestication.bovine.Family;
import fr.noltox.livestockcraft.entity.bovine.BovineBreedCondition;
import fr.noltox.livestockcraft.entity.bovine.RodeoRideTrigger;
import fr.noltox.livestockcraft.recipe.GrindingRecipe;
import fr.noltox.livestockcraft.registry.ModBlocks;
import fr.noltox.livestockcraft.registry.ModCriteria;
import fr.noltox.livestockcraft.registry.ModEntities;
import fr.noltox.livestockcraft.registry.ModItems;
import fr.noltox.livestockcraft.registry.ModTags;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.advancements.critereon.BredAnimalsTrigger;
import net.minecraft.advancements.critereon.ConsumeItemTrigger;
import net.minecraft.advancements.critereon.DamagePredicate;
import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.EntityEquipmentPredicate;
import net.minecraft.advancements.critereon.EntityFlagsPredicate;
import net.minecraft.advancements.critereon.EntityHurtPlayerTrigger;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.ItemEnchantmentsPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemSubPredicates;
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.advancements.critereon.PlayerInteractTrigger;
import net.minecraft.advancements.critereon.PlayerPredicate;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.advancements.critereon.StartRidingTrigger;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.advancements.critereon.TameAnimalTrigger;
import net.minecraft.advancements.critereon.UsingItemTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.blockstates.Condition;
import net.minecraft.data.models.blockstates.MultiPartGenerator;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.blockstates.VariantProperties.Rotation;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.CopyBlockState;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class FabricDataGeneratorEntrypoint implements DataGeneratorEntrypoint {

	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();
		pack.addProvider(ItemTags::new);
		pack.addProvider(BlockTags::new);
		pack.addProvider(BiomeTags::new);
		pack.addProvider(EntityTypeTags::new);
		pack.addProvider(EntityLoot::new);
		pack.addProvider(ShearingLoot::new);
		pack.addProvider(BlockLoot::new);
		pack.addProvider(Recipes::new);
		pack.addProvider(Models::new);
		pack.addProvider(Advancements::new);
	}

	private static class ItemTags extends FabricTagProvider.ItemTagProvider {

		ItemTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		protected void addTags(HolderLookup.Provider registries) {
			getOrCreateTagBuilder(ModTags.BOVINE_TAMING_FOOD).add(Items.WHEAT);
			getOrCreateTagBuilder(ModTags.BOVINE_WILD_BREEDING_FOOD).add(Items.WHEAT_SEEDS);
			getOrCreateTagBuilder(ModTags.BOVINE_HEAD_ACCESSORIES).add(
				ModItems.FLOWER_CROWN.get(),
				ModItems.LEATHER_CATTLE_HALTER.get(),
				ModItems.FLAT_NOSE_CATTLE_HALTER.get(),
				ModItems.BULL_RING.get(),
				ModItems.COWBELL.get(),
				ModItems.AWARD_ROSETTE.get()
			);
			getOrCreateTagBuilder(ModTags.BOVINE_BODY_ACCESSORIES).add(
				ModItems.TRICOLOR_SASH.get(),
				ModItems.NECK_SASH.get(),
				ModItems.CATTLE_BLANKET.get()
			);
			// Both loaders already contribute minecraft:egg to c:eggs.
			getOrCreateTagBuilder(ModTags.EGGS).add(ModItems.COLD_EGG.get(), ModItems.WARM_EGG.get());
			// The common milk tag of Fabric and NeoForge, so other mods accept our milk. Vanilla milk is listed too, so the
			// cake keeps working even if a pack empties the loader's own entries.
			getOrCreateTagBuilder(ModTags.MILK_BUCKETS)
				.add(Items.MILK_BUCKET, ModItems.ALPINE_MILK_BUCKET.get(), ModItems.ZEBU_MILK_BUCKET.get());
			getOrCreateTagBuilder(net.minecraft.tags.ItemTags.MEAT).add(
				ModItems.TOUGH_BEEF.get(),
				ModItems.COOKED_TOUGH_BEEF.get(),
				ModItems.BEEF_PATTY.get(),
				ModItems.COOKED_BEEF_PATTY.get(),
				ModItems.PRIME_BEEF.get(),
				ModItems.COOKED_PRIME_BEEF.get()
			);
		}
	}

	private static class BlockTags extends FabricTagProvider.BlockTagProvider {

		BlockTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		protected void addTags(HolderLookup.Provider registries) {
			getOrCreateTagBuilder(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)
				.add(ModBlocks.MEAT_GRINDER.get(), ModBlocks.ELECTRIC_MEAT_GRINDER.get(), ModBlocks.MILK_CAN.get());
			getOrCreateTagBuilder(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE)
				.add(ModBlocks.CHICKEN_COOP.get(), ModBlocks.PIG_TROUGH.get());
			getOrCreateTagBuilder(net.minecraft.tags.BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.CHICKEN_NEST.get());
			getOrCreateTagBuilder(ModTags.COLD_BOVINES_SPAWNABLE_ON)
				.add(Blocks.SNOW_BLOCK, Blocks.SNOW);
			getOrCreateTagBuilder(ModTags.WARM_BOVINES_SPAWNABLE_ON)
				.add(Blocks.SAND, Blocks.RED_SAND, Blocks.MUD)
				.forceAddTag(net.minecraft.tags.BlockTags.TERRACOTTA);
		}
	}

	private static class EntityTypeTags extends FabricTagProvider.EntityTypeTagProvider {

		EntityTypeTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		/** Like the vanilla chicken, ours glides down. */
		@Override
		protected void addTags(HolderLookup.Provider registries) {
			getOrCreateTagBuilder(net.minecraft.tags.EntityTypeTags.FALL_DAMAGE_IMMUNE).add(ModEntities.CHICKEN.get());
		}
	}

	private static class BiomeTags extends FabricTagProvider<Biome> {

		BiomeTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, Registries.BIOME, registries);
		}

		/** Biome groups for climate-specific bovine spawns. */
		@Override
		protected void addTags(HolderLookup.Provider registries) {
			getOrCreateTagBuilder(ModTags.SPAWNS_COLD_BOVINES).add(
				Biomes.TAIGA,
				Biomes.SNOWY_TAIGA,
				Biomes.OLD_GROWTH_PINE_TAIGA,
				Biomes.OLD_GROWTH_SPRUCE_TAIGA,
				Biomes.SNOWY_PLAINS,
				Biomes.GROVE,
				Biomes.SNOWY_SLOPES,
				Biomes.MEADOW,
				Biomes.WINDSWEPT_HILLS
			);
			getOrCreateTagBuilder(ModTags.SPAWNS_WARM_BOVINES).add(
				Biomes.SAVANNA,
				Biomes.SAVANNA_PLATEAU,
				Biomes.WINDSWEPT_SAVANNA,
				Biomes.JUNGLE,
				Biomes.SPARSE_JUNGLE,
				Biomes.BAMBOO_JUNGLE,
				Biomes.SWAMP,
				Biomes.MANGROVE_SWAMP,
				Biomes.DESERT,
				Biomes.BADLANDS,
				Biomes.ERODED_BADLANDS,
				Biomes.WOODED_BADLANDS
			);
		}
	}

	/**
	 * Entity loot tables. Babies drop nothing and no experience: vanilla skips both for babies
	 * ({@code LivingEntity.shouldDropLoot} and {@code shouldDropExperience}).
	 */
	private static class EntityLoot extends SimpleFabricLootTableProvider {

		/** Chance for a horned adult bovine to drop a horn without Looting. */
		private static final float HORN_CHANCE = 0.01F;
		/** Added to {@link #HORN_CHANCE} per Looting level. */
		private static final float HORN_LOOTING_BONUS = 0.01F;
		/** Skins whose breed carries horns: every Aurochs and Bos taurus, plus these breeds. */
		private static final Set<String> HORNED_SKINS = Set.of(
			"aurochs", "aurochs_tame", "aurochs_cold", "aurochs_tame_cold", "humped_aurochs", "humped_aurochs_tame",
			"bos_taurus", "bos_taurus_cold", "humped_bos_taurus",
			"watusi", "afrikaner", "ndama", "red_sindhi", "black_pie", "highland", "montbeliarde", "ferrandaise", "vosgienne");

		private final CompletableFuture<HolderLookup.Provider> registries;

		EntityLoot(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries, LootContextParamSets.ENTITY);
			this.registries = registries;
		}

		/**
		 * One table for every bovine, the one loot viewers (JER, EMI Loot) read: leather for all, more than a cow (1-3
		 * against 0-2), then meat and horn gated by {@code livestockcraft:bovine_breed}. Aurochs and Bos taurus drop the
		 * cow's beef (1-3), beef breeds Prime Beef (1-2), dairy breeds Tough Beef (2-4); meat is cooked when the bovine
		 * burns or dies to Fire Aspect. Horned breeds drop a horn {@value #HORN_CHANCE} of the time, plus
		 * {@value #HORN_LOOTING_BONUS} per Looting level. Looting adds 0-1 leather and meat per level, like vanilla.
		 * Any kill counts, so farms keep working.
		 */
		@Override
		public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
			// Already resolved: Fabric calls generate() once the registries are loaded.
			HolderLookup.Provider lookup = registries.join();
			Map<String, List<String>> skinsByMeat = new LinkedHashMap<>();
			List<String> horned = new ArrayList<>();
			for (BreedPath path : BuiltinPathRegistry.INSTANCE.all()) {
				for (int stage = 0; stage < path.skinIds().size(); stage++) {
					String skin = path.skinId(stage);
					String meat = stage <= BovineDomestication.BOS_TAURUS_STAGE ? "beef" : path.family() == Family.BEEF ? "prime" : "tough";
					List<String> skins = skinsByMeat.computeIfAbsent(meat, key -> new ArrayList<>());
					// Aurochs and Bos taurus skins are shared by both lines of a climate.
					if (!skins.contains(skin)) {
						skins.add(skin);
						if (HORNED_SKINS.contains(skin)) {
							horned.add(skin);
						}
					}
				}
			}
			output.accept(ModEntities.BOVINE.get().getDefaultLootTable(), LootTable.lootTable()
				.withPool(pool(drop(lookup, Items.LEATHER, 1, 3)))
				.withPool(pool(meat(lookup, Items.BEEF, 1, 3, skinsByMeat.get("beef"))))
				.withPool(pool(meat(lookup, ModItems.PRIME_BEEF.get(), 1, 2, skinsByMeat.get("prime"))))
				.withPool(pool(meat(lookup, ModItems.TOUGH_BEEF.get(), 2, 4, skinsByMeat.get("tough"))))
				.withPool(pool(LootItem.lootTableItem(ModItems.BOVINE_HORN.get())
					.when(BovineBreedCondition.breeds(horned))
					.when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
						lookup, HORN_CHANCE, HORN_LOOTING_BONUS)))));
			LootTable.Builder pork = LootTable.lootTable();
			for (int tier = 0; tier < 3; tier++) {
				CompoundTag data = new CompoundTag();
				data.putInt("PorkTier", tier);
				pork.withPool(pool(drop(lookup, Items.PORKCHOP, 1 + tier, 3 + tier)
						.apply(SmeltItemFunction.smelted().when(shouldSmeltLoot(lookup)))
						.when(LootItemEntityPropertyCondition.hasProperties(
							LootContext.EntityTarget.THIS, EntityPredicate.Builder.entity().nbt(new NbtPredicate(data))))));
			}
			output.accept(ModEntities.PIG.get().getDefaultLootTable(), pork);
			// Same as the vanilla chicken, for every breed.
			output.accept(ModEntities.CHICKEN.get().getDefaultLootTable(), LootTable.lootTable()
				.withPool(pool(drop(lookup, Items.FEATHER, 0, 2)))
				.withPool(pool(drop(lookup, Items.CHICKEN, 1, 1)
					.apply(SmeltItemFunction.smelted().when(shouldSmeltLoot(lookup))))));
		}

		/** {@code item} for the bovines showing one of {@code skins}, cooked like vanilla beef. */
		private static LootPoolSingletonContainer.Builder<?> meat(HolderLookup.Provider lookup, ItemLike item, int min, int max,
			List<String> skins) {
			return drop(lookup, item, min, max)
				.apply(SmeltItemFunction.smelted().when(shouldSmeltLoot(lookup)))
				.when(BovineBreedCondition.breeds(skins));
		}

		private static LootPool.Builder pool(LootPoolSingletonContainer.Builder<?> entry) {
			return LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(entry);
		}

		/** {@code min} to {@code max} of {@code item}, plus 0-1 per Looting level. */
		private static LootPoolSingletonContainer.Builder<?> drop(HolderLookup.Provider lookup, ItemLike item, int min, int max) {
			return LootItem.lootTableItem(item)
				.apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))
				.apply(EnchantedCountIncreaseFunction.lootingMultiplier(lookup, UniformGenerator.between(0.0F, 1.0F)));
		}

		/** Same as vanilla {@code EntityLootSubProvider.shouldSmeltLoot}: on fire, or killed with a smelting enchantment. */
		private static AnyOfCondition.Builder shouldSmeltLoot(HolderLookup.Provider lookup) {
			return AnyOfCondition.anyOf(
				LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS,
					EntityPredicate.Builder.entity().flags(EntityFlagsPredicate.Builder.flags().setOnFire(true))),
				LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.DIRECT_ATTACKER,
					EntityPredicate.Builder.entity().equipment(EntityEquipmentPredicate.Builder.equipment()
						.mainhand(ItemPredicate.Builder.item().withSubPredicate(ItemSubPredicates.ENCHANTMENTS,
							ItemEnchantmentsPredicate.enchantments(List.of(new EnchantmentPredicate(
								lookup.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(EnchantmentTags.SMELTS_LOOT),
								MinMaxBounds.Ints.ANY))))))));
		}
	}

	/** Shearing a cold beef bovine: 1-3 brown wool, like the 1-3 wool of a sheep. */
	private static class ShearingLoot extends SimpleFabricLootTableProvider {

		ShearingLoot(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries, LootContextParamSets.SHEARING);
		}

		@Override
		public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
			output.accept(ResourceKey.create(Registries.LOOT_TABLE, LivestockCraft.id("shearing/bovine")), LootTable.lootTable()
				.withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(LootItem.lootTableItem(Items.BROWN_WOOL)
					.apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))));
		}
	}

	/** Milk Can item model data, one icon per milk. No model data: the empty can. */
	private static final int MILK_CAN_COLD_MODEL = 1;
	private static final int MILK_CAN_WARM_MODEL = 2;
	private static final int MILK_CAN_VANILLA_MODEL = 3;

	private static class BlockLoot extends FabricBlockLootTableProvider {

		BlockLoot(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		public void generate() {
			dropSelf(ModBlocks.MEAT_GRINDER.get());
			dropSelf(ModBlocks.ELECTRIC_MEAT_GRINDER.get());
			add(ModBlocks.MILK_CAN.get(), milkCan(ModBlocks.MILK_CAN.get()));
			dropSelf(ModBlocks.PIG_TROUGH.get());
			dropSelf(ModBlocks.CHICKEN_NEST.get());
			dropSelf(ModBlocks.CHICKEN_COOP.get());
		}

		/** The can drops with its milk, like a shulker box; its model data picks the icon band of the milk. */
		private LootTable.Builder milkCan(Block block) {
			return LootTable.lootTable().withPool(applyExplosionCondition(block, LootPool.lootPool()
				.setRolls(ConstantValue.exactly(1.0F))
				.add(LootItem.lootTableItem(block)
					.apply(CopyBlockState.copyState(block).copy(MilkCanBlock.MILK).copy(MilkCanBlock.LEVEL))
					.apply(iconFor(block, MilkType.COLD, MILK_CAN_COLD_MODEL))
					.apply(iconFor(block, MilkType.WARM, MILK_CAN_WARM_MODEL))
					.apply(iconFor(block, MilkType.VANILLA, MILK_CAN_VANILLA_MODEL)))));
		}

		private static LootItemConditionalFunction.Builder<?> iconFor(Block block, MilkType milk, int modelData) {
			return SetComponentsFunction.setComponent(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(modelData))
				.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(
					StatePropertiesPredicate.Builder.properties().hasProperty(MilkCanBlock.MILK, milk.getSerializedName())));
		}
	}

	private static class Recipes extends FabricRecipeProvider {

		Recipes(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		public void buildRecipes(RecipeOutput exporter) {
			cookingRecipes(exporter, ModItems.TOUGH_BEEF.get(), ModItems.COOKED_TOUGH_BEEF.get());
			cookingRecipes(exporter, ModItems.BEEF_PATTY.get(), ModItems.COOKED_BEEF_PATTY.get());
			cookingRecipes(exporter, ModItems.PRIME_BEEF.get(), ModItems.COOKED_PRIME_BEEF.get());

			grindingRecipe(exporter, "tough_beef_to_beef_patty",
				ModItems.TOUGH_BEEF.get(), ModItems.BEEF_PATTY.get());
			grindingRecipe(exporter, "cooked_tough_beef_to_cooked_beef_patty",
				ModItems.COOKED_TOUGH_BEEF.get(), ModItems.COOKED_BEEF_PATTY.get());

			// The cake is the only vanilla recipe asking for milk. This second cake takes any milk bucket, even mixed, and
			// leaves minecraft:cake untouched so mods and datapacks changing it still work.
			ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, Items.CAKE)
				.define('A', ModTags.MILK_BUCKETS)
				.define('B', Items.SUGAR)
				.define('C', Items.WHEAT)
				.define('E', ModTags.EGGS)
				.pattern("AAA")
				.pattern("BEB")
				.pattern("CCC")
				.unlockedBy(getHasName(Items.EGG), has(ModTags.EGGS))
				.save(exporter, LivestockCraft.id("cake"));

			// Fabric needs this fallback. NeoForge excludes it and its advancement from the shared output.
			ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, Items.PUMPKIN_PIE)
				.requires(Items.PUMPKIN)
				.requires(Items.SUGAR)
				.requires(ModTags.EGGS)
				.unlockedBy(getHasName(Items.EGG), has(ModTags.EGGS))
				.save(exporter, LivestockCraft.id("pumpkin_pie"));

			ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CATTLE_PASSPORT.get())
				.define('M', net.minecraft.tags.ItemTags.MEAT)
				.define('P', Items.PAPER)
				.pattern("M")
				.pattern("P")
				.unlockedBy("has_meat", has(net.minecraft.tags.ItemTags.MEAT))
				.save(exporter);
			ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.BULL_ROPE.get())
				.define('L', Items.LEATHER)
				.define('R', Items.LEAD)
				.pattern("L")
				.pattern("R")
				.unlockedBy(getHasName(Items.LEAD), has(Items.LEAD))
				.save(exporter);
			ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.MILK_CAN.get())
				.define('T', Items.IRON_TRAPDOOR)
				.define('B', Items.BUCKET)
				.define('I', Items.IRON_INGOT)
				.pattern("T")
				.pattern("B")
				.pattern("I")
				.unlockedBy(getHasName(Items.BUCKET), has(Items.BUCKET))
				.save(exporter);
			ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.CHICKEN_NEST.get())
				.define('W', Items.WHEAT)
				.pattern("W W")
				.pattern("WWW")
				.unlockedBy(getHasName(Items.WHEAT), has(Items.WHEAT))
				.save(exporter);
			ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.CHICKEN_COOP.get())
				.define('P', net.minecraft.tags.ItemTags.PLANKS)
				.define('S', net.minecraft.tags.ItemTags.WOODEN_SLABS)
				.pattern("SSS")
				.pattern("P P")
				.pattern("PPP")
				.unlockedBy("has_planks", has(net.minecraft.tags.ItemTags.PLANKS))
				.save(exporter);
			ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.EXCELLENCE_POUCH.get(), 4)
				.define('L', Items.LEATHER)
				.define('P', Items.POTATO)
				.define('W', Items.WHEAT)
				.define('S', Items.WHEAT_SEEDS)
				.define('C', Items.CARROT)
				.pattern("LPW")
				.pattern("LSC")
				.unlockedBy(getHasName(Items.LEATHER), has(Items.LEATHER))
				.save(exporter);
			ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.MEAT_GRINDER.get())
				.define('N', Items.IRON_NUGGET)
				.define('H', Items.HOPPER)
				.define('V', Items.LEVER)
				.define('I', Items.IRON_INGOT)
				.define('S', net.minecraft.tags.ItemTags.WOODEN_SLABS)
				.pattern("NHV")
				.pattern(" I ")
				.pattern("SSS")
				.unlockedBy(getHasName(Items.HOPPER), has(Items.HOPPER))
				.save(exporter);
			ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.ELECTRIC_MEAT_GRINDER.get())
				.define('P', Items.PISTON)
				.define('R', Items.REDSTONE)
				.define('G', ModItems.MEAT_GRINDER.get())
				.define('I', Items.IRON_INGOT)
				.pattern(" P ")
				.pattern("RGR")
				.pattern("III")
				.unlockedBy(getHasName(ModItems.MEAT_GRINDER.get()), has(ModItems.MEAT_GRINDER.get()))
				.save(exporter);
		}

		private static void cookingRecipes(RecipeOutput exporter, ItemLike raw, ItemLike cooked) {
			String cookedName = getItemName(cooked);
			SimpleCookingRecipeBuilder.smelting(Ingredient.of(raw), RecipeCategory.FOOD, cooked, 0.35F, 200)
				.unlockedBy(getHasName(raw), has(raw))
				.save(exporter, LivestockCraft.id(cookedName + "_from_smelting"));
			SimpleCookingRecipeBuilder.smoking(Ingredient.of(raw), RecipeCategory.FOOD, cooked, 0.35F, 100)
				.unlockedBy(getHasName(raw), has(raw))
				.save(exporter, LivestockCraft.id(cookedName + "_from_smoking"));
			SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(raw), RecipeCategory.FOOD, cooked, 0.35F, 600)
				.unlockedBy(getHasName(raw), has(raw))
				.save(exporter, LivestockCraft.id(cookedName + "_from_campfire_cooking"));
		}

		private static void grindingRecipe(RecipeOutput exporter, String path, ItemLike input, ItemLike output) {
			exporter.accept(
				LivestockCraft.id("grinding/" + path),
				new GrindingRecipe(Ingredient.of(input), new ItemStack(output), GrindingRecipe.DEFAULT_GRINDING_TIME),
				null
			);
		}
	}

	private static class Models extends FabricModelProvider {

		Models(FabricDataOutput output) {
			super(output);
		}

		@Override
		public void generateBlockStateModels(BlockModelGenerators generator) {
			ResourceLocation modelId = ModelTemplates.PARTICLE_ONLY.create(
				ModBlocks.MEAT_GRINDER.get(),
				TextureMapping.particle(ResourceLocation.withDefaultNamespace("block/iron_block")),
				generator.modelOutput
			);
			generator.blockStateOutput.accept(MultiPartGenerator.multiPart(ModBlocks.MEAT_GRINDER.get())
				.with(Variant.variant().with(VariantProperties.MODEL, modelId)));
			generator.skipAutoItemBlock(ModBlocks.MEAT_GRINDER.get());
			ResourceLocation electricModelId = ModelTemplates.PARTICLE_ONLY.create(
				ModBlocks.ELECTRIC_MEAT_GRINDER.get(),
				TextureMapping.particle(ResourceLocation.withDefaultNamespace("block/iron_block")),
				generator.modelOutput
			);
			generator.blockStateOutput.accept(MultiPartGenerator.multiPart(ModBlocks.ELECTRIC_MEAT_GRINDER.get())
				.with(Variant.variant().with(VariantProperties.MODEL, electricModelId)));
			generator.skipAutoItemBlock(ModBlocks.ELECTRIC_MEAT_GRINDER.get());
			ResourceLocation milkCanModel = ModelTemplates.PARTICLE_ONLY.create(
				ModBlocks.MILK_CAN.get(),
				TextureMapping.particle(LivestockCraft.id("block/milk_can")),
				generator.modelOutput
			);
			generator.blockStateOutput.accept(MultiPartGenerator.multiPart(ModBlocks.MILK_CAN.get())
				.with(Variant.variant().with(VariantProperties.MODEL, milkCanModel)));
			generator.skipAutoItemBlock(ModBlocks.MILK_CAN.get());
			pigTroughModels(generator);
			chickenHousingModels(generator);
		}

		private static void pigTroughModels(BlockModelGenerators generator) {
			Block trough = ModBlocks.PIG_TROUGH.get();
			MultiPartGenerator parts = MultiPartGenerator.multiPart(trough)
				.with(troughPart("base", Rotation.R0));
			for (int fill = 1; fill <= PigTroughBlock.CAPACITY; fill++) {
				parts.with(Condition.condition().term(PigTroughBlock.LEVEL, fill), troughPart("milk_" + fill, Rotation.R0));
			}
			for (var side : PigTroughBlock.SIDES.entrySet()) {
				Rotation rotation = switch (side.getKey()) {
					case EAST -> Rotation.R90;
					case SOUTH -> Rotation.R180;
					case WEST -> Rotation.R270;
					default -> Rotation.R0;
				};
				parts.with(Condition.condition().term(side.getValue(), false), troughPart("wall", rotation));
				for (int fill = 1; fill <= PigTroughBlock.CAPACITY; fill++) {
					parts.with(Condition.condition().term(side.getValue(), true).term(PigTroughBlock.LEVEL, fill),
						troughPart("extension_" + fill, rotation));
				}
			}
			generator.blockStateOutput.accept(parts);
			generator.skipAutoItemBlock(trough);
		}

		private static Variant troughPart(String part, Rotation rotation) {
			return Variant.variant().with(VariantProperties.MODEL, LivestockCraft.id("block/pig_trough/" + part))
				.with(VariantProperties.Y_ROT, rotation);
		}

		private static void chickenHousingModels(BlockModelGenerators generator) {
			Block nest = ModBlocks.CHICKEN_NEST.get();
			ResourceLocation eggModel = LivestockCraft.id("block/chicken_nest_egg");
			generator.blockStateOutput.accept(MultiPartGenerator.multiPart(nest)
				.with(Condition.condition().term(EggLayingBlock.EGGS, 0, 1, 2, 3, 4),
					Variant.variant().with(VariantProperties.MODEL, LivestockCraft.id("block/chicken_nest")))
				.with(Condition.condition().term(EggLayingBlock.EGGS, 1, 2, 3, 4),
					Variant.variant().with(VariantProperties.MODEL, eggModel))
				.with(Condition.condition().term(EggLayingBlock.EGGS, 2, 3, 4),
					Variant.variant().with(VariantProperties.MODEL, eggModel).with(VariantProperties.Y_ROT, Rotation.R180))
				.with(Condition.condition().term(EggLayingBlock.EGGS, 3, 4),
					Variant.variant().with(VariantProperties.MODEL, eggModel).with(VariantProperties.Y_ROT, Rotation.R90))
				.with(Condition.condition().term(EggLayingBlock.EGGS, 4),
					Variant.variant().with(VariantProperties.MODEL, eggModel).with(VariantProperties.Y_ROT, Rotation.R270))
				.with(Condition.condition().term(EggLayingBlock.EGGS, 5),
					Variant.variant().with(VariantProperties.MODEL, LivestockCraft.id("block/chicken_nest_full"))));
			generator.skipAutoItemBlock(nest);

			Block coop = ModBlocks.CHICKEN_COOP.get();
			generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(coop)
				.with(PropertyDispatch.properties(EggLayingBlock.FACING, EggLayingBlock.FULL).generate((facing, full) -> {
					Rotation rotation = switch (facing) {
						case EAST -> Rotation.R90;
						case SOUTH -> Rotation.R180;
						case WEST -> Rotation.R270;
						default -> Rotation.R0;
					};
					return Variant.variant()
						.with(VariantProperties.MODEL, LivestockCraft.id(full ? "block/chicken_coop_full" : "block/chicken_coop"))
						.with(VariantProperties.Y_ROT, rotation);
				})));
			generator.skipAutoItemBlock(coop);
		}

		@Override
		public void generateItemModels(ItemModelGenerators generator) {
			for (Supplier<Item> egg : ModItems.BOVINE_SPAWN_EGGS) {
				flatItem(generator, egg.get(), "spawn_egg/" + BuiltInRegistries.ITEM.getKey(egg.get()).getPath());
			}
			for (Supplier<Item> egg : ModItems.PIG_SPAWN_EGGS) {
				flatItem(generator, egg.get(), "spawn_egg/" + BuiltInRegistries.ITEM.getKey(egg.get()).getPath());
			}
			for (Supplier<Item> egg : ModItems.CHICKEN_SPAWN_EGGS) {
				flatItem(generator, egg.get(), "spawn_egg/" + BuiltInRegistries.ITEM.getKey(egg.get()).getPath());
			}
			flatItem(generator, ModItems.COLD_EGG.get(), "chicken/cold_egg");
			flatItem(generator, ModItems.WARM_EGG.get(), "chicken/warm_egg");
			flatItem(generator, ModItems.CATTLE_PASSPORT.get(), "bovine/cattle_passport");
			flatItem(generator, ModItems.EXCELLENCE_POUCH.get(), "bovine/excellence_pouch");
			flatItem(generator, ModItems.ALPINE_MILK_BUCKET.get(), "milk/alpine_milk_bucket");
			flatItem(generator, ModItems.ZEBU_MILK_BUCKET.get(), "milk/zebu_milk_bucket");
			bovineHornModel(generator);
			flatItem(generator, ModItems.BULL_ROPE.get(), "bovine/bull_rope");
			flatItem(generator, ModItems.MEAT_GRINDER.get(), "block/meat_grinder");
			flatItem(generator, ModItems.ELECTRIC_MEAT_GRINDER.get(), "block/electric_meat_grinder");
			flatItem(generator, ModBlocks.CHICKEN_NEST.get().asItem(), "block/chicken_nest");
			flatItem(generator, ModBlocks.CHICKEN_COOP.get().asItem(), "block/chicken_coop");
			milkCanModels(generator);
			flatItem(generator, ModItems.TOUGH_BEEF.get(), "food/beef/tough_beef");
			flatItem(generator, ModItems.COOKED_TOUGH_BEEF.get(), "food/beef/cooked_tough_beef");
			flatItem(generator, ModItems.BEEF_PATTY.get(), "food/beef/beef_patty");
			flatItem(generator, ModItems.COOKED_BEEF_PATTY.get(), "food/beef/cooked_beef_patty");
			flatItem(generator, ModItems.PRIME_BEEF.get(), "food/beef/prime_beef");
			flatItem(generator, ModItems.COOKED_PRIME_BEEF.get(), "food/beef/cooked_prime_beef");
			flatItem(generator, ModItems.FLOWER_CROWN.get(), "accessory/bovine/flower_crown");
			flatItem(generator, ModItems.LEATHER_CATTLE_HALTER.get(), "accessory/bovine/leather_cattle_halter");
			flatItem(generator, ModItems.FLAT_NOSE_CATTLE_HALTER.get(), "accessory/bovine/flat_nose_cattle_halter");
			flatItem(generator, ModItems.BULL_RING.get(), "accessory/bovine/bull_ring");
			flatItem(generator, ModItems.COWBELL.get(), "accessory/bovine/cowbell");
			flatItem(generator, ModItems.AWARD_ROSETTE.get(), "accessory/bovine/award_rosette");
			flatItem(generator, ModItems.TRICOLOR_SASH.get(), "accessory/bovine/tricolor_sash");
			flatItem(generator, ModItems.NECK_SASH.get(), "accessory/bovine/neck_sash");
			flatItem(generator, ModItems.CATTLE_BLANKET.get(), "accessory/bovine/cattle_blanket");
		}

		private static void flatItem(ItemModelGenerators generator, Item item, String textureSubpath) {
			ModelTemplates.FLAT_ITEM.create(
				ModelLocationUtils.getModelLocation(item),
				TextureMapping.layer0(LivestockCraft.id("item/" + textureSubpath)),
				generator.output
			);
		}

		private static void bovineHornModel(ItemModelGenerators generator) {
			var texture = TextureMapping.layer0(LivestockCraft.id("item/bovine/bovine_horn"));
			ModelTemplates.FLAT_ITEM.create(
				ModelLocationUtils.getModelLocation(ModItems.BOVINE_HORN.get()), texture, generator.output,
				(modelLocation, textures) -> {
					var json = ModelTemplates.FLAT_ITEM.createBaseTemplate(modelLocation, textures);
					var predicate = new JsonObject();
					predicate.addProperty("tooting", 1);
					var override = new JsonObject();
					override.add("predicate", predicate);
					override.addProperty("model", LivestockCraft.id("item/tooting_bovine_horn").toString());
					var overrides = new JsonArray();
					overrides.add(override);
					json.add("overrides", overrides);
					return json;
				}
			);
		}

		private static void milkCanModels(ItemModelGenerators generator) {
			// Model data 1, 2 and 3, in the order of MILK_CAN_COLD_MODEL, MILK_CAN_WARM_MODEL and MILK_CAN_VANILLA_MODEL.
			List<String> bands = List.of("milk_can_cold", "milk_can_warm", "milk_can");
			for (String band : bands) {
				ModelTemplates.FLAT_ITEM.create(LivestockCraft.id("item/" + band + "_filled"),
					TextureMapping.layer0(LivestockCraft.id("item/block/" + band)), generator.output);
			}
			ModelTemplates.FLAT_ITEM.create(
				ModelLocationUtils.getModelLocation(ModItems.MILK_CAN.get()),
				// No model data: an empty can, as in the creative tab.
				TextureMapping.layer0(LivestockCraft.id("item/block/milk_can_empty")),
				generator.output,
				(modelLocation, textures) -> {
					JsonObject json = ModelTemplates.FLAT_ITEM.createBaseTemplate(modelLocation, textures);
					JsonArray overrides = new JsonArray();
					for (int i = 0; i < bands.size(); i++) {
						JsonObject predicate = new JsonObject();
						predicate.addProperty("custom_model_data", i + 1);
						JsonObject override = new JsonObject();
						override.add("predicate", predicate);
						override.addProperty("model", LivestockCraft.id("item/" + bands.get(i) + "_filled").toString());
						overrides.add(override);
					}
					json.add("overrides", overrides);
					return json;
				}
			);
		}
	}

	/**
	 * The LivestockCraft advancement tab. Its root is taming a first aurochs, so the tab appears once the player starts
	 * breeding. Criteria are vanilla where possible: breeding checks the calf's saved data, riding a bovine is a rodeo.
	 * {@link ModCriteria} adds the ones vanilla has no trigger for.
	 */
	private static class Advancements extends FabricAdvancementProvider {

		Advancements(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		public void generateAdvancement(HolderLookup.Provider registries, Consumer<AdvancementHolder> output) {
			AdvancementHolder root = Advancement.Builder.advancement()
				.display(Items.WHEAT, title("root"), description("root"),
					ResourceLocation.withDefaultNamespace("textures/gui/advancements/backgrounds/husbandry.png"),
					AdvancementType.TASK, true, true, false)
				.addCriterion("tamed_aurochs", TameAnimalTrigger.TriggerInstance.tamedAnimal(bovine()))
				.save(output, id("root"));

			CompoundTag tamed = new CompoundTag();
			tamed.putBoolean("Tamed", true);
			AdvancementHolder tamedCalf = Advancement.Builder.advancement().parent(root)
				.display(ModItems.AUROCHS_SPAWN_EGG.get(), title("tamed_calf"), description("tamed_calf"), null,
					AdvancementType.TASK, true, true, false)
				.addCriterion("bred_tamed_calf",
					BredAnimalsTrigger.TriggerInstance.bredAnimals(bovine().nbt(new NbtPredicate(tamed))))
				.save(output, id("tamed_calf"));

			// The next birth reaches Bos taurus and picks the line: hint at the pouch before it.
			CompoundTag lineChoiceCalf = new CompoundTag();
			lineChoiceCalf.putInt("DomesticationRate", 20);
			AdvancementHolder lineChoice = Advancement.Builder.advancement().parent(tamedCalf)
				.display(ModItems.EXCELLENCE_POUCH.get(), title("line_choice"), description("line_choice"), null,
					AdvancementType.TASK, true, true, false)
				.addCriterion("bred_line_choice_calf",
					BredAnimalsTrigger.TriggerInstance.bredAnimals(bovine().nbt(new NbtPredicate(lineChoiceCalf))))
				.save(output, id("line_choice"));

			CompoundTag fullyDomesticatedCalf = new CompoundTag();
			fullyDomesticatedCalf.putInt("DomesticationRate", 100);
			AdvancementHolder fullyDomesticated = Advancement.Builder.advancement().parent(tamedCalf)
				.display(ModItems.AWARD_ROSETTE.get(), title("fully_domesticated"), description("fully_domesticated"),
					null, AdvancementType.CHALLENGE, true, true, false)
				.addCriterion("bred_fully_domesticated_calf",
					BredAnimalsTrigger.TriggerInstance.bredAnimals(bovine().nbt(new NbtPredicate(fullyDomesticatedCalf))))
				.save(output, id("fully_domesticated"));

			Advancement.Builder.advancement().parent(root)
				.display(ModItems.FLOWER_CROWN.get(), title("accessory"), description("accessory"), null,
					AdvancementType.TASK, true, true, false)
				.addCriterion("head_accessory", accessoryUsedOnBovine(ModTags.BOVINE_HEAD_ACCESSORIES))
				.addCriterion("body_accessory", accessoryUsedOnBovine(ModTags.BOVINE_BODY_ACCESSORIES))
				.requirements(AdvancementRequirements.Strategy.OR)
				.save(output, id("accessory"));

			// A player only rides a bovine during a rodeo.
			AdvancementHolder rodeo = Advancement.Builder.advancement().parent(root)
				.display(ModItems.BULL_ROPE.get(), title("rodeo"), description("rodeo"), null,
					AdvancementType.TASK, true, true, false)
				.addCriterion("rode_bovine", StartRidingTrigger.TriggerInstance.playerStartsRiding(
					EntityPredicate.Builder.entity().vehicle(bovine())))
				.save(output, id("rodeo"));

			Advancement.Builder threeClimates = child(root, Items.COMPASS, "three_climates", AdvancementType.GOAL);
			for (Climate climate : Climate.values()) {
				threeClimates.addCriterion(climate.id(), TameAnimalTrigger.TriggerInstance.tamedAnimal(
					bovine(data -> data.putString("Climate", climate.id()))));
			}
			threeClimates.save(output, id("three_climates"));

			child(root, Items.SHIELD, "blocked_charge", AdvancementType.GOAL)
				.addCriterion("blocked_charge", EntityHurtPlayerTrigger.TriggerInstance.entityHurtPlayer(
					DamagePredicate.Builder.damageInstance().blocked(true)
						.sourceEntity(bovine(data -> data.putBoolean("Tamed", false)).build())))
				.save(output, id("blocked_charge"));

			child(root, ModItems.BOVINE_HORN.get(), "horn_call", AdvancementType.GOAL)
				.addCriterion("played_horn_at_bovine", UsingItemTrigger.TriggerInstance.lookingAt(
					EntityPredicate.Builder.entity().subPredicate(PlayerPredicate.Builder.player().setLookingAt(bovine()).build()),
					ItemPredicate.Builder.item().of(ModItems.BOVINE_HORN.get())))
				.save(output, id("horn_call"));

			AdvancementHolder toughBeef = child(lineChoice, ModItems.COOKED_TOUGH_BEEF.get(), "tough_beef", AdvancementType.TASK)
				.addCriterion("ate_tough_beef", ConsumeItemTrigger.TriggerInstance.usedItem(
					ItemPredicate.Builder.item().of(ModItems.TOUGH_BEEF.get(), ModItems.COOKED_TOUGH_BEEF.get())))
				.save(output, id("tough_beef"));

			AdvancementHolder beefPatty = child(toughBeef, ModItems.COOKED_BEEF_PATTY.get(), "beef_patty", AdvancementType.TASK)
				.addCriterion("ate_beef_patty", ConsumeItemTrigger.TriggerInstance.usedItem(ModItems.COOKED_BEEF_PATTY.get()))
				.save(output, id("beef_patty"));

			// The grinder deals cactus damage, so the block under the player tells it apart. Hidden: it is a mishap.
			Advancement.Builder.advancement().parent(beefPatty)
				.display(ModItems.ELECTRIC_MEAT_GRINDER.get(), title("ground_player"), description("ground_player"), null,
					AdvancementType.TASK, true, true, true)
				.addCriterion("hurt_on_grinder", CriteriaTriggers.ENTITY_HURT_PLAYER.createCriterion(
					new EntityHurtPlayerTrigger.TriggerInstance(
						Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().steppingOn(blockState(
							ModBlocks.ELECTRIC_MEAT_GRINDER.get(),
							StatePropertiesPredicate.Builder.properties().hasProperty(ElectricMeatGrinderBlock.POWERED, true))))),
						Optional.empty())))
				.save(output, id("ground_player"));

			// Checked after the pour, so the last bucket is the one that counts.
			AdvancementHolder fullMilkCan = child(lineChoice, ModItems.MILK_CAN.get(), "full_milk_can", AdvancementType.TASK)
				.addCriterion("filled_milk_can", ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(
					blockState(ModBlocks.MILK_CAN.get(),
						StatePropertiesPredicate.Builder.properties().hasProperty(MilkCanBlock.LEVEL, MilkCanContents.CAPACITY)),
					ItemPredicate.Builder.item().of(ModTags.MILK_BUCKETS)))
				.save(output, id("full_milk_can"));

			child(fullMilkCan, ModItems.ZEBU_MILK_BUCKET.get(), "three_milks", AdvancementType.GOAL)
				.addCriterion("milk", ConsumeItemTrigger.TriggerInstance.usedItem(Items.MILK_BUCKET))
				.addCriterion("alpine_milk", ConsumeItemTrigger.TriggerInstance.usedItem(ModItems.ALPINE_MILK_BUCKET.get()))
				.addCriterion("zebu_milk", ConsumeItemTrigger.TriggerInstance.usedItem(ModItems.ZEBU_MILK_BUCKET.get()))
				.save(output, id("three_milks"));

			child(lineChoice, Items.SHEARS, "haircut", AdvancementType.TASK)
				.addCriterion("sheared_bovine", PlayerInteractTrigger.TriggerInstance.itemUsedOnEntity(
					ItemPredicate.Builder.item().of(ModTags.SHEARS),
					Optional.of(EntityPredicate.wrap(bovine(data -> data.putBoolean("Sheared", true))))))
				.save(output, id("haircut"));

			Advancement.Builder everyLine = child(fullyDomesticated, ModItems.TRICOLOR_SASH.get(), "every_line", AdvancementType.CHALLENGE)
				.rewards(AdvancementRewards.Builder.experience(100));
			for (BreedPath path : BuiltinPathRegistry.INSTANCE.all()) {
				everyLine.addCriterion(path.id(), BredAnimalsTrigger.TriggerInstance.bredAnimals(bovine(data -> {
					data.putInt("DomesticationRate", 100);
					data.putString("BreedPath", path.id());
				})));
			}
			everyLine.save(output, id("every_line"));

			child(fullyDomesticated, Items.JUKEBOX, "dance", AdvancementType.TASK)
				.addCriterion("bovine_danced", ModCriteria.BOVINE_DANCE.get().createCriterion(
					new PlayerTrigger.TriggerInstance(Optional.empty())))
				.save(output, id("dance"));

			child(rodeo, Items.HAY_BLOCK, "rodeo_flop", AdvancementType.TASK)
				.addCriterion("bucked_off", RodeoRideTrigger.TriggerInstance.lasted(MinMaxBounds.Doubles.atMost(3.0)))
				.save(output, id("rodeo_flop"));

			// The time a professional bull rider has to hold on for.
			AdvancementHolder rodeoPro = child(rodeo, Items.CLOCK, "rodeo_pro", AdvancementType.GOAL)
				.addCriterion("held_on", RodeoRideTrigger.TriggerInstance.lasted(MinMaxBounds.Doubles.atLeast(8.0)))
				.save(output, id("rodeo_pro"));

			child(rodeoPro, Items.SLIME_BALL, "rodeo_legend", AdvancementType.CHALLENGE)
				.rewards(AdvancementRewards.Builder.experience(100))
				.addCriterion("held_on", RodeoRideTrigger.TriggerInstance.lasted(MinMaxBounds.Doubles.atLeast(30.0)))
				.save(output, id("rodeo_legend"));
		}

		private static Advancement.Builder child(AdvancementHolder parent, ItemLike icon, String name, AdvancementType type) {
			return Advancement.Builder.advancement().parent(parent)
				.display(icon, title(name), description(name), null, type, true, true, false);
		}

		private static LocationPredicate.Builder blockState(Block block, StatePropertiesPredicate.Builder properties) {
			return LocationPredicate.Builder.location()
				.setBlock(BlockPredicate.Builder.block().of(block).setProperties(properties));
		}

		/** A bovine whose saved data contains {@code data}. */
		private static EntityPredicate.Builder bovine(Consumer<CompoundTag> data) {
			CompoundTag tag = new CompoundTag();
			data.accept(tag);
			return bovine().nbt(new NbtPredicate(tag));
		}

		private static EntityPredicate.Builder bovine() {
			return EntityPredicate.Builder.entity().of(ModEntities.BOVINE.get());
		}

		private static Criterion<PlayerInteractTrigger.TriggerInstance> accessoryUsedOnBovine(TagKey<Item> accessories) {
			return PlayerInteractTrigger.TriggerInstance.itemUsedOnEntity(ItemPredicate.Builder.item().of(accessories),
				Optional.of(EntityPredicate.wrap(bovine())));
		}

		private static String id(String name) {
			return LivestockCraft.id("livestockcraft/" + name).toString();
		}

		private static Component title(String name) {
			return Component.translatable("advancements.livestockcraft." + name + ".title");
		}

		private static Component description(String name) {
			return Component.translatable("advancements.livestockcraft." + name + ".description");
		}
	}
}
//?}
