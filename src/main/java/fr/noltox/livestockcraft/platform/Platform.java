package fr.noltox.livestockcraft.platform;

import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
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
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.Heightmap;

import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public interface Platform {
	/** The loader's config directory, where {@code livestockcraft.toml} lives. */
	Path configDir();

	/**
	 * Registers {@code factory}'s value under {@code livestockcraft:<name>}. The returned supplier may only be
	 * queried once registries are populated. Must be called during mod initialization.
	 */
	<R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory);

	/** Registers the default attributes of a mod entity type. */
	<T extends LivingEntity> void registerAttributes(Supplier<EntityType<T>> type, Supplier<AttributeSupplier.Builder> attributes);

	/** Sets where a mod entity type may spawn naturally: placement, heightmap and spawn rules. */
	<T extends Mob> void registerSpawnPlacement(Supplier<EntityType<T>> type, SpawnPlacementType placement,
		Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate);

	/**
	 * In every biome where {@code anchor} spawns as a creature, except those of {@code excludedBiomes}, replaces each of
	 * its spawn entries by the entries {@code replacement} returns. Applied once per biome when the world loads, after other mods removed spawns.
	 */
	void replaceCreatureSpawns(EntityType<?> anchor, List<TagKey<Biome>> excludedBiomes,
		Function<SpawnerData, List<SpawnerData>> replacement);

	/**
	 * In every biome of {@code biomes} where {@code unlessPresent} does not spawn as a creature, adds {@code entry}.
	 * Applied once per biome when the world loads.
	 */
	void addCreatureSpawn(TagKey<Biome> biomes, EntityType<?> unlessPresent, Supplier<SpawnerData> entry);

	/** Creates a spawn egg item for an entity type registered through {@link #register}. */
	Item createSpawnEgg(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, Item.Properties properties);

	/** A builder for a mod creative tab, to register in {@code CREATIVE_MODE_TAB} through {@link #register}. */
	CreativeModeTab.Builder creativeTabBuilder();

	/** Appends item stacks to a vanilla creative tab each time it is built. */
	void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<List<ItemStack>> items);

	/** Adds wandering trader offers: a trader shows five of the common pool and one of the rare pool. */
	void addWanderingTraderTrades(List<ItemListing> common, List<ItemListing> rare);

	/** Runs {@code task} on the main thread once every mod is registered, e.g. to edit vanilla dispenser behaviors. */
	void onCommonSetup(Runnable task);

	/** Whether {@code entity} may change blocks: the {@code mobGriefing} rule, which NeoForge lets other mods override. */
	boolean canMobGrief(Level level, Entity entity);

	/** Registers a server-to-client play payload. Client receiver is registered separately on client setup if needed. */
	<T extends CustomPacketPayload> void registerS2CPayload(CustomPacketPayload.Type<T> type,
		StreamCodec<? super RegistryFriendlyByteBuf, T> codec, Consumer<T> clientHandler);

	/** Registers a client-to-server play payload and its server-thread handler. */
	<T extends CustomPacketPayload> void registerC2SPayload(CustomPacketPayload.Type<T> type,
		StreamCodec<? super RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> serverHandler);

	/** Sends a payload from the server to a specific player. */
	void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

	/** Registers a menu type whose client constructor receives an entity id from the server. */
	<T extends AbstractContainerMenu> Supplier<MenuType<T>> registerEntityMenu(String name, EntityMenuFactory<T> factory);

	/** Opens a menu on the client, sending {@code entityId} alongside it. */
	void openEntityMenu(ServerPlayer player, MenuProvider provider, int entityId);

	ModLoader loader();

	@FunctionalInterface
	interface EntityMenuFactory<T extends AbstractContainerMenu> {
		T create(int syncId, Inventory playerInventory, int entityId);
	}

	enum ModLoader {
		FABRIC, NEOFORGE
	}
}
