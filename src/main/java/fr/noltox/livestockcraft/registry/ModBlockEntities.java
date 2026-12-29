package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.block.EggLayingBlockEntity;
import fr.noltox.livestockcraft.block.ElectricMeatGrinderBlockEntity;
import fr.noltox.livestockcraft.block.MeatGrinderBlockEntity;
import fr.noltox.livestockcraft.block.MilkCanBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

//? if neoforge {
/*import net.minecraft.Util;
import net.minecraft.util.datafix.fixes.References;
*///?}

/** Block entity types registered by LivestockCraft. */
public final class ModBlockEntities {

	// Fabric supports building without a DataFixer schema. NeoForge uses the vanilla schema lookup.
	public static final Supplier<BlockEntityType<MeatGrinderBlockEntity>> MEAT_GRINDER = LivestockCraft.xplat().register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE,
		"meat_grinder",
		() -> BlockEntityType.Builder.of(MeatGrinderBlockEntity::new, ModBlocks.MEAT_GRINDER.get())
			//? if fabric {
			.build()
			//?} elif neoforge {
			/*.build(Util.fetchChoiceType(References.BLOCK_ENTITY, LivestockCraft.id("meat_grinder").toString()))
			*///?}
	);

	public static final Supplier<BlockEntityType<ElectricMeatGrinderBlockEntity>> ELECTRIC_MEAT_GRINDER =
		LivestockCraft.xplat().register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			"electric_meat_grinder",
			() -> BlockEntityType.Builder.of(ElectricMeatGrinderBlockEntity::new, ModBlocks.ELECTRIC_MEAT_GRINDER.get())
				//? if fabric {
				.build()
				//?} elif neoforge {
				/*.build(Util.fetchChoiceType(References.BLOCK_ENTITY, LivestockCraft.id("electric_meat_grinder").toString()))
				*///?}
		);

	public static final Supplier<BlockEntityType<MilkCanBlockEntity>> MILK_CAN = LivestockCraft.xplat().register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE,
		"milk_can",
		() -> BlockEntityType.Builder.of(MilkCanBlockEntity::new, ModBlocks.MILK_CAN.get())
			//? if fabric {
			.build()
			//?} elif neoforge {
			/*.build(Util.fetchChoiceType(References.BLOCK_ENTITY, LivestockCraft.id("milk_can").toString()))
			*///?}
	);

	public static final Supplier<BlockEntityType<EggLayingBlockEntity>> EGG_LAYING = LivestockCraft.xplat().register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE,
		"egg_laying",
		() -> BlockEntityType.Builder.of(EggLayingBlockEntity::new, ModBlocks.CHICKEN_NEST.get(), ModBlocks.CHICKEN_COOP.get())
			//? if fabric {
			.build()
			//?} elif neoforge {
			/*.build(Util.fetchChoiceType(References.BLOCK_ENTITY, LivestockCraft.id("egg_laying").toString()))
			*///?}
	);

	private ModBlockEntities() {
	}

	/** Loads this class, which registers its block entity types. */
	public static void init() {
		// Registration happens in the static initializers above.
	}
}
