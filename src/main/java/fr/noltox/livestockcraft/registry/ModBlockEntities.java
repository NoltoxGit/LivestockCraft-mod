package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.block.MeatGrinderBlockEntity;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

/** Block entity types registered by LivestockCraft. */
public final class ModBlockEntities {

	// Matches vanilla BlockEntityType registration; fetchChoiceType returns null when no datafixer schema exists.
	@SuppressWarnings("NullAway")
	public static final Supplier<BlockEntityType<MeatGrinderBlockEntity>> MEAT_GRINDER = LivestockCraft.xplat().register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE,
		"meat_grinder",
		() -> BlockEntityType.Builder.of(MeatGrinderBlockEntity::new, ModBlocks.MEAT_GRINDER.get())
			.build(Util.fetchChoiceType(References.BLOCK_ENTITY, LivestockCraft.id("meat_grinder").toString()))
	);

	private ModBlockEntities() {
	}

	/** Loads this class, which registers its block entity types. */
	public static void init() {
		// Registration happens in the static initializers above.
	}
}
