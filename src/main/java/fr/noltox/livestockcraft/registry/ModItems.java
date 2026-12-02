package fr.noltox.livestockcraft.registry;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.entity.BovineEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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

	/** Test tool: right-click a bovine to print its domestication rate in the chat. */
	public static final Supplier<Item> DOMESTICATION_STICK = LivestockCraft.xplat().register(
		BuiltInRegistries.ITEM, "domestication_stick",
		() -> new Item(new Item.Properties().stacksTo(1)) {
			@Override
			public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
				if (!(target instanceof BovineEntity bovine)) {
					return InteractionResult.PASS;
				}
				if (!player.level().isClientSide) {
					player.displayClientMessage(Component.translatable("item.livestockcraft.domestication_stick.rate", bovine.getRate()), false);
				}
				return InteractionResult.sidedSuccess(player.level().isClientSide);
			}
		}
	);

	public static final Supplier<CreativeModeTab> TAB = LivestockCraft.xplat().register(
		BuiltInRegistries.CREATIVE_MODE_TAB, "main",
		() -> LivestockCraft.xplat().creativeTabBuilder()
			.title(Component.translatable("itemGroup.livestockcraft"))
			.icon(() -> new ItemStack(AUROCHS_SPAWN_EGG.get()))
			.displayItems((parameters, output) -> {
				output.accept(AUROCHS_SPAWN_EGG.get());
				output.accept(DOMESTICATION_STICK.get());
			})
			.build()
	);

	private ModItems() {
	}

	public static void init() {
		LivestockCraft.xplat().addToCreativeTab(CreativeModeTabs.SPAWN_EGGS, AUROCHS_SPAWN_EGG);
	}
}
