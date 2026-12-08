package fr.noltox.livestockcraft.platform.fabric;

//? if fabric {

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.platform.Platform;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.Heightmap;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class FabricPlatform implements Platform {

	@Override
	public Path configDir() {
		return FabricLoader.getInstance().getConfigDir();
	}

	@Override
	public <R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory) {
		T value = Registry.register(registry, LivestockCraft.id(name), factory.get());
		return () -> value;
	}

	@Override
	public <T extends LivingEntity> void registerAttributes(Supplier<EntityType<T>> type, Supplier<AttributeSupplier.Builder> attributes) {
		FabricDefaultAttributeRegistry.register(type.get(), attributes.get());
	}

	@Override
	public <T extends Mob> void registerSpawnPlacement(Supplier<EntityType<T>> type, SpawnPlacementType placement,
		Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate) {
		// Public in vanilla 1.21.1 on Fabric; the entity type is already registered at this point.
		SpawnPlacements.register(type.get(), placement, heightmap, predicate);
	}

	// Entity types and resource keys are registry singletons: identity is the intended comparison.
	@Override
	@SuppressWarnings({"ReferenceEquality", "PMD.CompareObjectsWithEquals"})
	public void replaceCreatureSpawns(EntityType<?> anchor, Function<SpawnerData, List<SpawnerData>> replacement) {
		// Fabric API applies this to every biome when the world loads. REPLACEMENTS runs after the ADDITIONS and
		// REMOVALS phases, so a mod that removes cows from a biome also keeps bovines out of it.
		BiomeModifications.create(LivestockCraft.id(BuiltInRegistries.ENTITY_TYPE.getKey(anchor).getPath() + "_spawns"))
			.add(ModificationPhase.REPLACEMENTS, BiomeSelectors.spawnsOneOf(anchor), (selection, context) -> {
				// Read the anchor's entries (weight and group size) before removing them...
				List<SpawnerData> anchors = selection.getBiome().getMobSettings().getMobs(MobCategory.CREATURE).unwrap()
					.stream().filter(entry -> entry.type == anchor).toList();
				context.getSpawnSettings().removeSpawns((category, entry) -> category == MobCategory.CREATURE && entry.type == anchor);
				// ...then add back what the replacement returns for each of them.
				anchors.forEach(entry -> replacement.apply(entry)
					.forEach(spawn -> context.getSpawnSettings().addSpawn(MobCategory.CREATURE, spawn)));
			});
	}

	@Override
	public Item createSpawnEgg(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, Item.Properties properties) {
		return new SpawnEggItem(type.get(), backgroundColor, highlightColor, properties);
	}

	@Override
	public CreativeModeTab.Builder creativeTabBuilder() {
		return FabricItemGroup.builder();
	}

	@Override
	public void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<List<ItemStack>> items) {
		ItemGroupEvents.modifyEntriesEvent(tab).register(entries -> entries.acceptAll(items.get()));
	}

	@Override
	public ModLoader loader() {
		return ModLoader.FABRIC;
	}
}
//?}
