package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.block.MeatGrinderBlock;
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

	private ModBlocks() {
	}

	/** Loads this class, which registers its blocks. */
	public static void init() {
		// Registration happens in the static initializers above.
	}
}
