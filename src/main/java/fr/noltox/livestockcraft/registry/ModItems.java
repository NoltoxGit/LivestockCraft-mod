package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.item.BovinePassportItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public final class ModItems {

	/** Spawns a wild Aurochs. White colors: the egg has its own texture, so the vanilla tint must be neutral. */
	public static final Supplier<Item> AUROCHS_SPAWN_EGG = LivestockCraft.xplat().register(
		BuiltInRegistries.ITEM, "aurochs_spawn_egg",
		() -> LivestockCraft.xplat().createSpawnEgg(ModEntities.BOVINE, 0xFFFFFF, 0xFFFFFF, new Item.Properties())
	);

	/** Right-click a bovine to read its passport. */
	public static final Supplier<Item> BOVINE_PASSPORT = LivestockCraft.xplat().register(
		BuiltInRegistries.ITEM, "bovine_passport",
		() -> new BovinePassportItem(new Item.Properties().stacksTo(1))
	);

	/** Big bag of selected grain. No use yet: it will steer breeding towards the beef family. */
	public static final Supplier<Item> EXCELLENCE_POUCH = LivestockCraft.xplat().register(
		BuiltInRegistries.ITEM, "excellence_pouch", () -> new Item(new Item.Properties())
	);

	/** Dropped by adult bovines. No use yet. */
	public static final Supplier<Item> BOVINE_HORN = LivestockCraft.xplat().register(
		BuiltInRegistries.ITEM, "bovine_horn", () -> new Item(new Item.Properties())
	);

	public static final Supplier<CreativeModeTab> TAB = LivestockCraft.xplat().register(
		BuiltInRegistries.CREATIVE_MODE_TAB, "main",
		() -> LivestockCraft.xplat().creativeTabBuilder()
			.title(Component.translatable("itemGroup.livestockcraft"))
			.icon(() -> new ItemStack(AUROCHS_SPAWN_EGG.get()))
			.displayItems((parameters, output) -> {
				output.accept(AUROCHS_SPAWN_EGG.get());
				output.accept(BOVINE_PASSPORT.get());
				output.accept(EXCELLENCE_POUCH.get());
				output.accept(BOVINE_HORN.get());
			})
			.build()
	);

	private ModItems() {
	}

	public static void init() {
		LivestockCraft.xplat().addToCreativeTab(CreativeModeTabs.SPAWN_EGGS, AUROCHS_SPAWN_EGG);
	}
}
