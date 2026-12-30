package fr.noltox.livestockcraft.platform.neoforge;

//? if neoforge {

/*import com.mojang.serialization.MapCodec;
import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.platform.Platform;
import fr.noltox.livestockcraft.registry.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class NeoforgePlatform implements Platform {

	private final Map<ResourceKey<?>, DeferredRegister<?>> registers = new LinkedHashMap<>();
	private final List<Consumer<EntityAttributeCreationEvent>> attributeListeners = new ArrayList<>();
	private final List<Consumer<BuildCreativeModeTabContentsEvent>> creativeTabListeners = new ArrayList<>();
	private final List<Consumer<RegisterSpawnPlacementsEvent>> spawnPlacementListeners = new ArrayList<>();
	private final List<BiConsumer<Holder<Biome>, List<SpawnerData>>> creatureSpawnEdits = new ArrayList<>();
	private final List<Consumer<PayloadRegistrar>> payloadRegistrations = new ArrayList<>();
	private final List<Runnable> commonSetupTasks = new ArrayList<>();
	private boolean bound;

	// How biome spawns are edited on NeoForge:
	// - replaceCreatureSpawns() only records the edit in creatureSpawnEdits.
	// - NeoForge only runs biome modifiers listed in datapacks, so the mod ships
	//   data/livestockcraft/neoforge/biome_modifier/creature_spawns.json, whose "type" points to the codec
	//   registered in the constructor. A datapack can override that file to disable bovine spawns.
	// - When the world loads, NeoForge decodes the JSON into this single instance and calls modify() for every
	//   biome and every phase; the recorded edits run once per biome, on the creature spawn list.
	private final BiomeModifier creatureSpawns = new BiomeModifier() {
		@Override
		public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
			// MODIFY runs after REMOVE, like Fabric's REPLACEMENTS phase.
			if (phase == Phase.MODIFY) {
				List<SpawnerData> creatures = builder.getMobSpawnSettings().getSpawner(MobCategory.CREATURE);
				creatureSpawnEdits.forEach(edit -> edit.accept(biome, creatures));
			}
		}

		@Override
		public MapCodec<? extends BiomeModifier> codec() {
			return creatureSpawnsCodec;
		}
	};
	// The modifier has no settings, so its codec always decodes to the same instance.
	private final MapCodec<BiomeModifier> creatureSpawnsCodec = MapCodec.unit(creatureSpawns);

	public NeoforgePlatform() {
		// Registered as livestockcraft:creature_spawns, the "type" used in creature_spawns.json.
		register(NeoForgeRegistries.BIOME_MODIFIER_SERIALIZERS, "creature_spawns", () -> creatureSpawnsCodec);
	}

	// Hooks everything registered during mod initialization to the mod event bus. Called once, after init.
	// The enqueueWork future is not kept: FML itself reports a failed deferred task as a mod loading error.
	@SuppressWarnings("FutureReturnValueIgnored")
	public void bind(IEventBus modBus) {
		if (bound) {
			throw new IllegalStateException("NeoforgePlatform is already bound");
		}
		bound = true;
		registers.values().forEach(register -> register.register(modBus));
		modBus.addListener(EntityAttributeCreationEvent.class, event -> attributeListeners.forEach(listener -> listener.accept(event)));
		modBus.addListener(BuildCreativeModeTabContentsEvent.class, event -> creativeTabListeners.forEach(listener -> listener.accept(event)));
		modBus.addListener(RegisterSpawnPlacementsEvent.class, event -> spawnPlacementListeners.forEach(listener -> listener.accept(event)));
		// Mods are set up in parallel: enqueueWork runs the tasks on the main thread.
		modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> commonSetupTasks.forEach(Runnable::run)));
		modBus.addListener(RegisterPayloadHandlersEvent.class, event -> {
			PayloadRegistrar registrar = event.registrar("1");
			payloadRegistrations.forEach(registration -> registration.accept(registrar));
		});
	}

	private void checkNotBound() {
		if (bound) {
			throw new IllegalStateException("Registration must happen during mod initialization");
		}
	}

	@Override
	public Path configDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	@Override
	@SuppressWarnings("unchecked")
	public <R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory) {
		checkNotBound();
		DeferredRegister<R> register = (DeferredRegister<R>) registers.computeIfAbsent(
			registry.key(), key -> DeferredRegister.create(registry, LivestockCraft.MOD_ID));
		return register.register(name, factory);
	}

	@Override
	public <T extends LivingEntity> void registerAttributes(Supplier<EntityType<T>> type, Supplier<AttributeSupplier.Builder> attributes) {
		checkNotBound();
		attributeListeners.add(event -> event.put(type.get(), attributes.get().build()));
	}

	@Override
	public <T extends Mob> void registerSpawnPlacement(Supplier<EntityType<T>> type, SpawnPlacementType placement,
		Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate) {
		checkNotBound();
		// NeoForge makes SpawnPlacements.register private: spawn placements go through this mod bus event.
		// REPLACE is the operation that accepts a placement type and a heightmap.
		spawnPlacementListeners.add(event -> event.register(type.get(), placement, heightmap, predicate,
			RegisterSpawnPlacementsEvent.Operation.REPLACE));
	}

	// Entity types and resource keys are registry singletons: identity is the intended comparison.
	@Override
	@SuppressWarnings({"ReferenceEquality", "PMD.CompareObjectsWithEquals"})
	public void replaceCreatureSpawns(EntityType<?> anchor, Function<SpawnerData, List<SpawnerData>> replacement) {
		checkNotBound();
		// Same logic as on Fabric: swap each anchor entry for the entries the replacement returns.
		creatureSpawnEdits.add((biome, creatures) -> {
			if (anchor == EntityType.PIG && (biome.is(ModTags.SPAWNS_COLD_BOVINES) || biome.is(ModTags.SPAWNS_WARM_BOVINES))) {
				return;
			}
			List<SpawnerData> anchors = creatures.stream().filter(entry -> entry.type == anchor).toList();
			creatures.removeAll(anchors);
			anchors.forEach(entry -> creatures.addAll(replacement.apply(entry)));
		});
	}

	// Entity types are registry singletons: identity is the intended comparison.
	@Override
	@SuppressWarnings({"ReferenceEquality", "PMD.CompareObjectsWithEquals"})
	public void addCreatureSpawn(TagKey<Biome> biomes, EntityType<?> unlessPresent, Supplier<SpawnerData> entry) {
		checkNotBound();
		// Recorded after replaceCreatureSpawns, which keeps the anchor entries, so a biome is never edited twice.
		creatureSpawnEdits.add((biome, creatures) -> {
			if (unlessPresent == EntityType.PIG && (biome.is(ModTags.SPAWNS_COLD_BOVINES) || biome.is(ModTags.SPAWNS_WARM_BOVINES))) {
				return;
			}
			if (biome.is(biomes) && creatures.stream().noneMatch(spawn -> spawn.type == unlessPresent)) {
				creatures.add(entry.get());
			}
		});
	}

	@Override
	public Item createSpawnEgg(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, Item.Properties properties) {
		return new DeferredSpawnEggItem(type, backgroundColor, highlightColor, properties);
	}

	@Override
	public CreativeModeTab.Builder creativeTabBuilder() {
		return CreativeModeTab.builder();
	}

	// A game bus event, unlike the mod bus events hooked in bind().
	@Override
	public void addWanderingTraderTrades(List<ItemListing> common, List<ItemListing> rare) {
		NeoForge.EVENT_BUS.addListener(WandererTradesEvent.class, event -> {
			event.getGenericTrades().addAll(common);
			event.getRareTrades().addAll(rare);
		});
	}

	@Override
	public void onCommonSetup(Runnable task) {
		checkNotBound();
		commonSetupTasks.add(task);
	}

	@Override
	public boolean canMobGrief(Level level, Entity entity) {
		return EventHooks.canEntityGrief(level, entity);
	}

	// Entity types and resource keys are registry singletons: identity is the intended comparison.
	@Override
	@SuppressWarnings({"ReferenceEquality", "PMD.CompareObjectsWithEquals"})
	public void addToCreativeTab(ResourceKey<CreativeModeTab> tab, Supplier<List<ItemStack>> items) {
		checkNotBound();
		creativeTabListeners.add(event -> {
			if (event.getTabKey() == tab) {
				event.acceptAll(items.get());
			}
		});
	}

	@Override
	public <T extends CustomPacketPayload> void registerS2CPayload(CustomPacketPayload.Type<T> type,
		StreamCodec<? super RegistryFriendlyByteBuf, T> codec, Consumer<T> clientHandler) {
		checkNotBound();
		payloadRegistrations.add(registrar -> registrar.playToClient(type, codec,
			(payload, context) -> context.enqueueWork(() -> clientHandler.accept(payload))
				.exceptionally(error -> {
					LivestockCraft.LOGGER.error("Failed to handle client payload {}", type.id(), error);
					return null;
				})));
	}

	@Override
	public <T extends CustomPacketPayload> void registerC2SPayload(CustomPacketPayload.Type<T> type,
		StreamCodec<? super RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> serverHandler) {
		checkNotBound();
		payloadRegistrations.add(registrar -> registrar.playToServer(type, codec,
			(payload, context) -> context.enqueueWork(() -> {
				if (context.player() instanceof ServerPlayer serverPlayer) {
					serverHandler.accept(payload, serverPlayer);
				}
			}).exceptionally(error -> {
				LivestockCraft.LOGGER.error("Failed to handle server payload {}", type.id(), error);
				return null;
			})));
	}

	@Override
	public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayer(player, payload);
	}

	@Override
	public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerEntityMenu(String name, EntityMenuFactory<T> factory) {
		return register(BuiltInRegistries.MENU, name,
			() -> IMenuTypeExtension.create((syncId, playerInventory, buf) -> factory.create(syncId, playerInventory, buf.readVarInt())));
	}

	@Override
	public void openEntityMenu(ServerPlayer player, MenuProvider provider, int entityId) {
		player.openMenu(provider, buf -> buf.writeVarInt(entityId));
	}

	@Override
	public ModLoader loader() {
		return ModLoader.NEOFORGE;
	}
}
*///?}
