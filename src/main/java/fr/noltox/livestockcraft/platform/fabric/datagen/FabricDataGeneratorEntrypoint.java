package fr.noltox.livestockcraft.platform.fabric.datagen;

//? if fabric {
import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.registry.ModEntities;
import fr.noltox.livestockcraft.registry.ModItems;
import fr.noltox.livestockcraft.registry.ModTags;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableProvider;
import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.EntityEquipmentPredicate;
import net.minecraft.advancements.critereon.EntityFlagsPredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.ItemEnchantmentsPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemSubPredicates;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class FabricDataGeneratorEntrypoint implements DataGeneratorEntrypoint {

	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();
		pack.addProvider(ItemTags::new);
		pack.addProvider(EntityLoot::new);
		pack.addProvider(Models::new);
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
				ModItems.LEATHER_HALTER.get(),
				ModItems.FLAT_NOSE_HALTER.get(),
				ModItems.NOSE_RING.get(),
				ModItems.COWBELL.get(),
				ModItems.AWARD_ROSETTE.get()
			);
			getOrCreateTagBuilder(ModTags.BOVINE_BODY_ACCESSORIES).add(
				ModItems.TRICOLOR_SASH.get(),
				ModItems.NECK_SASH.get(),
				ModItems.CATTLE_BLANKET.get()
			);
		}
	}

	/**
	 * Entity loot tables. Babies drop nothing and no experience: vanilla skips both for babies
	 * ({@code LivingEntity.shouldDropLoot} and {@code shouldDropExperience}).
	 */
	private static class EntityLoot extends SimpleFabricLootTableProvider {

		/** Chance for an adult bovine to drop a horn without Looting. */
		private static final float HORN_CHANCE = 0.1F;
		/** Added to {@link #HORN_CHANCE} per Looting level. */
		private static final float HORN_LOOTING_BONUS = 0.03F;

		private final CompletableFuture<HolderLookup.Provider> registries;

		EntityLoot(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries, LootContextParamSets.ENTITY);
			this.registries = registries;
		}

		/**
		 * Adult bovine: the vanilla cow's beef (1-3, cooked when on fire or killed with Fire Aspect) and more leather
		 * than a cow (1-3 against 0-2); Looting adds 0-1 of each per level, like vanilla. A horn is a rare trophy:
		 * one horn {@value #HORN_CHANCE} of the time, plus {@value #HORN_LOOTING_BONUS} per Looting level, like the
		 * vanilla rabbit's foot. Any kill counts, so farms keep working.
		 */
		@Override
		public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
			// Already resolved: Fabric calls generate() once the registries are loaded.
			HolderLookup.Provider lookup = registries.join();
			output.accept(ModEntities.BOVINE.get().getDefaultLootTable(), LootTable.lootTable()
				.withPool(pool(drop(lookup, Items.LEATHER, 1, 3)))
				.withPool(pool(drop(lookup, Items.BEEF, 1, 3).apply(SmeltItemFunction.smelted().when(shouldSmeltLoot(lookup)))))
				.withPool(pool(LootItem.lootTableItem(ModItems.BOVINE_HORN.get())
					.when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
						lookup, HORN_CHANCE, HORN_LOOTING_BONUS)))));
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

	private static class Models extends FabricModelProvider {

		Models(FabricDataOutput output) {
			super(output);
		}

		@Override
		public void generateBlockStateModels(BlockModelGenerators generator) {
			// No blocks yet.
		}

		@Override
		public void generateItemModels(ItemModelGenerators generator) {
			flatItem(generator, ModItems.AUROCHS_SPAWN_EGG.get(), "spawn_egg/aurochs_spawn_egg");
			flatItem(generator, ModItems.BOVINE_PASSPORT.get(), "bovine/bovine_passport");
			flatItem(generator, ModItems.EXCELLENCE_POUCH.get(), "bovine/excellence_pouch");
			flatItem(generator, ModItems.BOVINE_HORN.get(), "bovine/bovine_horn");
			flatItem(generator, ModItems.BULL_ROPE.get(), "bovine/bull_rope");
			flatItem(generator, ModItems.FLOWER_CROWN.get(), "accessory/bovine/flower_crown");
			flatItem(generator, ModItems.LEATHER_HALTER.get(), "accessory/bovine/leather_halter");
			flatItem(generator, ModItems.FLAT_NOSE_HALTER.get(), "accessory/bovine/flat_nose_halter");
			flatItem(generator, ModItems.NOSE_RING.get(), "accessory/bovine/nose_ring");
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
	}
}
//?}
