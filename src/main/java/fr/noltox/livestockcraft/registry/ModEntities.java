package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.config.LivestockCraftConfig;
import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;
import java.util.function.Supplier;

public final class ModEntities {

	/** Same size and tracking range as the vanilla cow. */
	public static final Supplier<EntityType<BovineEntity>> BOVINE = LivestockCraft.xplat().register(
		BuiltInRegistries.ENTITY_TYPE, "bovine",
		() -> EntityType.Builder.of(BovineEntity::new, MobCategory.CREATURE)
			.sized(0.9F, 1.4F)
			.eyeHeight(1.3F)
			.passengerAttachments(1.36875F)
			.clientTrackingRange(10)
			.build(LivestockCraft.id("bovine").toString())
	);

	/** Weight and group size of the vanilla cow in its biomes. */
	private static final int VANILLA_COW_WEIGHT = 8;
	private static final int VANILLA_COW_GROUP_SIZE = 4;

	private ModEntities() {
	}

	public static void init() {
		LivestockCraft.xplat().registerAttributes(BOVINE, BovineEntity::createAttributes);

		// Natural spawning needs two things, both set up here:
		// 1. Spawn placement: WHERE a bovine may appear once the game picked it. Same rules as the vanilla
		//    cow: standing on the ground, on a grass block, with enough light (Animal.checkAnimalSpawnRules).
		LivestockCraft.xplat().registerSpawnPlacement(BOVINE, SpawnPlacementTypes.ON_GROUND,
			Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BovineEntity::checkBovineSpawnRules);
		// 2. Biome spawn list: HOW OFTEN the game picks a bovine. Each biome holds a weighted list of
		//    creatures; we add the bovine next to the cow in every biome that spawns cows, so modded
		//    biomes are covered too. Used both when chunks are generated and by the periodic spawner.
		LivestockCraft.xplat().replaceCreatureSpawns(EntityType.COW, ModEntities::cowAndBovineSpawns);
		// 3. Cold and warm biomes without cows get bovines too, as the cow would have.
		int extraWeight = LivestockCraft.config().bovineSpawnWeight(VANILLA_COW_WEIGHT);
		if (extraWeight > 0) {
			for (var biomes : List.of(ModTags.SPAWNS_COLD_BOVINES, ModTags.SPAWNS_WARM_BOVINES)) {
				LivestockCraft.xplat().addCreatureSpawn(biomes, EntityType.COW,
					() -> new SpawnerData(BOVINE.get(), extraWeight, VANILLA_COW_GROUP_SIZE, VANILLA_COW_GROUP_SIZE));
			}
		}
	}

	/**
	 * Turns one vanilla cow spawn entry into the cow + bovine pair, using the {@code [spawning]} config.
	 * Called once per biome when the world loads, not on every spawn attempt.
	 * <p>
	 * Example with the vanilla cow weight 8 and the defaults (multiplier 1.0, no reduction): cow 8, bovine 8,
	 * same group size as the cow. With {@code reduceVanillaCowWeight = true}: cow 4, bovine 8.
	 */
	private static List<SpawnerData> cowAndBovineSpawns(SpawnerData cow) {
		LivestockCraftConfig config = LivestockCraft.config();
		int cowWeight = cow.getWeight().asInt();
		int bovineWeight = config.bovineSpawnWeight(cowWeight);
		if (bovineWeight == 0) {
			// Multiplier 0 disables natural bovine spawns: keep the cow entry untouched.
			return List.of(cow);
		}
		// The weight is relative to the other creatures of the biome (sheep, pigs...): a higher weight means
		// the bovine is picked more often. The creature mob cap still limits the total number of animals.
		return List.of(
			new SpawnerData(EntityType.COW, config.cowSpawnWeight(cowWeight), cow.minCount, cow.maxCount),
			new SpawnerData(BOVINE.get(), bovineWeight, cow.minCount, cow.maxCount)
		);
	}
}
