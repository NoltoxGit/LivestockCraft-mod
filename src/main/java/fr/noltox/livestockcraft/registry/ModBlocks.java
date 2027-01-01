package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.block.EggLayingBlock;
import fr.noltox.livestockcraft.block.ElectricMeatGrinderBlock;
import fr.noltox.livestockcraft.block.MeatGrinderBlock;
import fr.noltox.livestockcraft.block.MilkCanBlock;
import fr.noltox.livestockcraft.block.PigTroughBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

/** Blocks registered by LivestockCraft. */
public final class ModBlocks {

	public static final Supplier<Block> MEAT_GRINDER = LivestockCraft.xplat().register(
		BuiltInRegistries.BLOCK,
		"meat_grinder",
		() -> new MeatGrinderBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL)
			.strength(2.5F, 6.0F)
			.sound(SoundType.METAL)
			.noOcclusion())
	);

	public static final Supplier<Block> ELECTRIC_MEAT_GRINDER = LivestockCraft.xplat().register(
		BuiltInRegistries.BLOCK,
		"electric_meat_grinder",
		() -> new ElectricMeatGrinderBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL)
			.strength(2.5F, 6.0F)
			.sound(SoundType.METAL)
			.noOcclusion())
	);

	/** Keeps its milk when broken; always drops, faster to mine with a pickaxe. */
	public static final Supplier<Block> MILK_CAN = LivestockCraft.xplat().register(
		BuiltInRegistries.BLOCK,
		"milk_can",
		() -> new MilkCanBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL)
			.strength(2.0F, 6.0F)
			.sound(SoundType.METAL)
			.noOcclusion())
	);

	public static final Supplier<Block> CHICKEN_NEST = LivestockCraft.xplat().register(
		BuiltInRegistries.BLOCK,
		"chicken_nest",
		() -> new EggLayingBlock.Nest(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_YELLOW)
			.strength(0.5F)
			.sound(SoundType.GRASS)
			.noOcclusion())
	);

	public static final Supplier<Block> CHICKEN_COOP = LivestockCraft.xplat().register(
		BuiltInRegistries.BLOCK,
		"chicken_coop",
		() -> new EggLayingBlock.Coop(BlockBehaviour.Properties.of()
			.mapColor(MapColor.WOOD)
			.strength(1.0F)
			.sound(SoundType.WOOD)
			.noOcclusion())
	);

	public static final Supplier<Block> PIG_TROUGH = LivestockCraft.xplat().register(
		BuiltInRegistries.BLOCK,
		"pig_trough",
		() -> new PigTroughBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.WOOD)
			.strength(2.0F)
			.sound(SoundType.WOOD)
			.noOcclusion())
	);

	private ModBlocks() {
	}

	/** Loads this class, which registers its blocks. */
	public static void init() {
		// Registration happens in the static initializers above.
	}
}
