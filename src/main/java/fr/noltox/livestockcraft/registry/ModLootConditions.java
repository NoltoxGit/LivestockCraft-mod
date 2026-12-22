package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.entity.bovine.BovineBreedCondition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.function.Supplier;

/** Custom loot conditions for LivestockCraft. */
public final class ModLootConditions {

	public static final Supplier<LootItemConditionType> BOVINE_BREED = LivestockCraft.xplat().register(
		BuiltInRegistries.LOOT_CONDITION_TYPE,
		"bovine_breed",
		() -> new LootItemConditionType(BovineBreedCondition.CODEC)
	);

	private ModLootConditions() {
	}

	/** Loads this class, which registers its loot condition types. */
	public static void init() {
		// Registration happens in the static initializer above.
	}
}
