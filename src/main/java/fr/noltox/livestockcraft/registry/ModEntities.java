package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.config.ChickenConfig;
import fr.noltox.livestockcraft.config.LivestockCraftConfig;
import fr.noltox.livestockcraft.entity.DomesticAnimal;
import fr.noltox.livestockcraft.entity.bovine.BovineEntity;
import fr.noltox.livestockcraft.entity.chicken.ChickenEntity;
import fr.noltox.livestockcraft.entity.pig.PigEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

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

	/** Same size and tracking range as the vanilla chicken, so chicken farms fit it. */
	public static final Supplier<EntityType<ChickenEntity>> CHICKEN = LivestockCraft.xplat().register(
		BuiltInRegistries.ENTITY_TYPE, "chicken",
		() -> EntityType.Builder.of(ChickenEntity::new, MobCategory.CREATURE)
			.sized(0.4F, 0.7F)
			.eyeHeight(0.644F)
			.passengerAttachments(new Vec3(0.0, 0.7, -0.1))
			.clientTrackingRange(10)
			.build(LivestockCraft.id("chicken").toString())
	);

	/** Weight and group size of the vanilla cow in its biomes. */
	private static final int VANILLA_COW_WEIGHT = 8;
	private static final int VANILLA_COW_GROUP_SIZE = 4;
	/** Same for the vanilla chicken. */
	private static final int VANILLA_CHICKEN_WEIGHT = 10;
	private static final int VANILLA_CHICKEN_GROUP_SIZE = 4;

	public static final Supplier<EntityType<PigEntity>> PIG = LivestockCraft.xplat().register(BuiltInRegistries.ENTITY_TYPE, "pig",
		()
			-> EntityType.Builder.of(PigEntity::new, MobCategory.CREATURE)
				.sized(0.9F, 0.9F)
				.clientTrackingRange(10)
				.build(LivestockCraft.id("pig").toString()));
	private static void initPigs() {
		LivestockCraft.xplat().registerAttributes(PIG, PigEntity::createAttributes);
		LivestockCraft.xplat().registerSpawnPlacement(
			PIG, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DomesticAnimal::checkSpawnRules);
		var config = LivestockCraft.config().pigs();
		LivestockCraft.xplat().replaceCreatureSpawns(EntityType.PIG, pig -> {
			int weight = pig.getWeight().asInt();
			return besideVanilla(
				pig, config.reduceVanillaPigWeight() ? Math.max(1, weight / 2) : weight, PIG.get(), config.spawnWeight(weight));
		});
		int extra = config.spawnWeight(10);
		if (extra > 0) {
			LivestockCraft.xplat().addCreatureSpawn(
				net.minecraft.tags.BiomeTags.IS_FOREST, EntityType.PIG, () -> new SpawnerData(PIG.get(), extra, 4, 4));
		}
	}
	private ModEntities() {
	}

	public static void init() {
		initBovines();
		initChickens();
		initPigs();
	}

	private static void initBovines() {
		LivestockCraft.xplat().registerAttributes(BOVINE, BovineEntity::createAttributes);

		// Natural spawning needs two things, both set up here:
		// 1. Spawn placement: WHERE a bovine may appear once the game picked it. Same rules as the vanilla
		//    cow: standing on the ground, on a grass block, with enough light (Animal.checkAnimalSpawnRules).
		LivestockCraft.xplat().registerSpawnPlacement(BOVINE, SpawnPlacementTypes.ON_GROUND,
			Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DomesticAnimal::checkSpawnRules);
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

	/** Red Junglefowl spawn next to vanilla chickens, and in cold and warm biomes without them. */
	private static void initChickens() {
		LivestockCraft.xplat().registerAttributes(CHICKEN, Chicken::createAttributes);
		LivestockCraft.xplat().registerSpawnPlacement(CHICKEN, SpawnPlacementTypes.ON_GROUND,
			Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DomesticAnimal::checkSpawnRules);
		LivestockCraft.xplat().replaceCreatureSpawns(EntityType.CHICKEN, chicken -> {
			ChickenConfig config = LivestockCraft.config().chickens();
			int weight = chicken.getWeight().asInt();
			return besideVanilla(chicken, config.vanillaSpawnWeight(weight), CHICKEN.get(), config.spawnWeight(weight));
		});
		int extraWeight = LivestockCraft.config().chickens().spawnWeight(VANILLA_CHICKEN_WEIGHT);
		if (extraWeight > 0) {
			for (var biomes : List.of(ModTags.SPAWNS_COLD_BOVINES, ModTags.SPAWNS_WARM_BOVINES)) {
				LivestockCraft.xplat().addCreatureSpawn(biomes, EntityType.CHICKEN,
					() -> new SpawnerData(CHICKEN.get(), extraWeight, VANILLA_CHICKEN_GROUP_SIZE, VANILLA_CHICKEN_GROUP_SIZE));
			}
		}
	}

	/**
	 * Turns one vanilla cow spawn entry into the cow + bovine pair, using the {@code [spawning]} config.
	 * <p>
	 * Example with the vanilla cow weight 8 and the defaults (multiplier 1.0, no reduction): cow 8, bovine 8,
	 * same group size as the cow. With {@code reduceVanillaCowWeight = true}: cow 4, bovine 8.
	 */
	private static List<SpawnerData> cowAndBovineSpawns(SpawnerData cow) {
		LivestockCraftConfig config = LivestockCraft.config();
		int weight = cow.getWeight().asInt();
		return besideVanilla(cow, config.cowSpawnWeight(weight), BOVINE.get(), config.bovineSpawnWeight(weight));
	}

	/** The spawn entries of a vanilla animal and ours, in groups of the same size. Called once per biome when the world loads. */
	private static List<SpawnerData> besideVanilla(SpawnerData vanilla, int vanillaWeight, EntityType<?> ours, int ourWeight) {
		if (ourWeight == 0) {
			// Multiplier 0 disables our natural spawns: keep the vanilla entry untouched.
			return List.of(vanilla);
		}
		// The weight is relative to the other creatures of the biome (sheep, pigs...): a higher weight means
		// the animal is picked more often. The creature mob cap still limits the total number of animals.
		return List.of(
			new SpawnerData(vanilla.type, vanillaWeight, vanilla.minCount, vanilla.maxCount),
			new SpawnerData(ours, ourWeight, vanilla.minCount, vanilla.maxCount)
		);
	}
}
