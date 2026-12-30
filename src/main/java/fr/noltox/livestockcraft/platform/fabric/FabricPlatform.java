package fr.noltox.livestockcraft.platform.fabric;

//? if fabric {

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.registry.ModTags;
import fr.noltox.livestockcraft.platform.Platform;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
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
				if (anchor == EntityType.PIG
					&& (BiomeSelectors.tag(ModTags.SPAWNS_COLD_BOVINES).test(selection)
						|| BiomeSelectors.tag(ModTags.SPAWNS_WARM_BOVINES).test(selection))) {
					return;
				}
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
	public void addCreatureSpawn(TagKey<Biome> biomes, EntityType<?> unlessPresent, Supplier<SpawnerData> entry) {
		BiomeModifications.create(LivestockCraft.id(biomes.location().getPath() + "_spawns"))
			.add(ModificationPhase.ADDITIONS,
				BiomeSelectors.tag(biomes)
					.and(selection
						-> !unlessPresent.equals(EntityType.PIG)
							|| !(BiomeSelectors.tag(ModTags.SPAWNS_COLD_BOVINES).test(selection)
								|| BiomeSelectors.tag(ModTags.SPAWNS_WARM_BOVINES).test(selection)))
					.and(BiomeSelectors.spawnsOneOf(unlessPresent).negate()),
				context -> context.getSpawnSettings().addSpawn(MobCategory.CREATURE, entry.get()));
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
	public void addWanderingTraderTrades(List<ItemListing> common, List<ItemListing> rare) {
		TradeOfferHelper.registerWanderingTraderOffers(1, trades -> trades.addAll(common));
		TradeOfferHelper.registerWanderingTraderOffers(2, trades -> trades.addAll(rare));
	}

	/** Fabric initializes mods one after the other on the main thread, so the task can run right away. */
	@Override
	public void onCommonSetup(Runnable task) {
		task.run();
	}

	@Override
	public boolean canMobGrief(Level level, Entity entity) {
		return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
	}

	@Override
	public void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<List<ItemStack>> items) {
		ItemGroupEvents.modifyEntriesEvent(tab).register(entries -> entries.acceptAll(items.get()));
	}

	@Override
	public <T extends CustomPacketPayload> void registerS2CPayload(CustomPacketPayload.Type<T> type,
		StreamCodec<? super RegistryFriendlyByteBuf, T> codec, Consumer<T> clientHandler) {
		// Client receiver is registered in FabricClientEntrypoint so this common class never touches client APIs.
		PayloadTypeRegistry.playS2C().register(type, codec);
	}

	@Override
	public <T extends CustomPacketPayload> void registerC2SPayload(CustomPacketPayload.Type<T> type,
		StreamCodec<? super RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> serverHandler) {
		PayloadTypeRegistry.playC2S().register(type, codec);
		ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
			context.server().execute(() -> serverHandler.accept(payload, context.player())));
	}

	@Override
	public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		ServerPlayNetworking.send(player, payload);
	}

	@Override
	public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerEntityMenu(String name, EntityMenuFactory<T> factory) {
		return register(BuiltInRegistries.MENU, name, () -> new ExtendedScreenHandlerType<>(factory::create, ByteBufCodecs.VAR_INT));
	}

	@Override
	public void openEntityMenu(ServerPlayer player, MenuProvider provider, int entityId) {
		player.openMenu(new ExtendedScreenHandlerFactory<Integer>() {
			@Override
			public Integer getScreenOpeningData(ServerPlayer serverPlayer) {
				return entityId;
			}

			@Override
			public Component getDisplayName() {
				return provider.getDisplayName();
			}

			@Nullable
			@Override
			public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player menuPlayer) {
				return provider.createMenu(syncId, playerInventory, menuPlayer);
			}
		});
	}

	@Override
	public ModLoader loader() {
		return ModLoader.FABRIC;
	}
}
//?}
