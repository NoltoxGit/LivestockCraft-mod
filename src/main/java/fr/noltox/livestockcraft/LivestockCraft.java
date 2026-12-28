package fr.noltox.livestockcraft;

import fr.noltox.livestockcraft.config.ConfigFile;
import fr.noltox.livestockcraft.config.LivestockCraftConfig;
import fr.noltox.livestockcraft.entity.bovine.MilkingDispenseBehavior;
import fr.noltox.livestockcraft.network.ModNetworking;
import fr.noltox.livestockcraft.platform.Platform;
import fr.noltox.livestockcraft.registry.ModBlockEntities;
import fr.noltox.livestockcraft.registry.ModBlocks;
import fr.noltox.livestockcraft.registry.ModCriteria;
import fr.noltox.livestockcraft.registry.ModEntities;
import fr.noltox.livestockcraft.registry.ModItems;
import fr.noltox.livestockcraft.registry.ModLootConditions;
import fr.noltox.livestockcraft.registry.ModMenus;
import fr.noltox.livestockcraft.registry.ModParticles;
import fr.noltox.livestockcraft.registry.ModRecipes;
import fr.noltox.livestockcraft.registry.ModSounds;
import fr.noltox.livestockcraft.registry.ModTrades;

import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

//? if fabric {
import fr.noltox.livestockcraft.platform.fabric.FabricPlatform;
//?} elif neoforge {
/*import fr.noltox.livestockcraft.platform.neoforge.NeoforgePlatform;
 *///?}

@SuppressWarnings("LoggingSimilarMessage")
public class LivestockCraft {

	public static final String MOD_ID = /*$ mod_id*/ "livestockcraft";
	public static final String MOD_VERSION = /*$ mod_version*/ "0.1.0";
	public static final String MOD_FRIENDLY_NAME = /*$ mod_name*/ "LivestockCraft";
	/** Invitation to the project's Discord server (mod.discord_url in stonecutter.properties.toml). */
	public static final String DISCORD_URL = /*$ mod_discord_url*/ "https://discord.gg/TtQK9rnwv3";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final Platform PLATFORM = createPlatformInstance();

	private static LivestockCraftConfig config = LivestockCraftConfig.DEFAULT;

	public static void onInitialize() {
		LOGGER.info("Initializing {} on {}", MOD_ID, LivestockCraft.xplat().loader());
		LOGGER.debug("{}: { version: {}; friendly_name: {} }", MOD_ID, MOD_VERSION, MOD_FRIENDLY_NAME);
		loadConfig();
		// Entities first: the spawn egg needs the entity type. Blocks before block entities and block items.
		ModEntities.init();
		ModBlocks.init();
		ModBlockEntities.init();
		ModItems.init();
		ModTrades.init();
		ModRecipes.init();
		ModLootConditions.init();
		ModCriteria.init();
		ModMenus.init();
		ModSounds.init();
		ModParticles.init();
		ModNetworking.init();
		LivestockCraft.xplat().onCommonSetup(() -> {
			DispenserBlock.registerProjectileBehavior(ModItems.COLD_EGG.get());
			DispenserBlock.registerProjectileBehavior(ModItems.WARM_EGG.get());
			DispenserBlock.registerBehavior(Items.BUCKET,
				new MilkingDispenseBehavior(Objects.requireNonNullElseGet(DispenserBlock.DISPENSER_REGISTRY.get(Items.BUCKET),
					DefaultDispenseItemBehavior::new)));
		});
	}

	/** Values from {@code livestockcraft.toml}, loaded once at startup. */
	public static LivestockCraftConfig config() {
		return config;
	}

	private static void loadConfig() {
		Path dir = xplat().configDir();
		try {
			ConfigFile.Result result = ConfigFile.load(dir);
			result.warnings().forEach(warning -> LOGGER.warn("Config: {}", warning));
			config = result.config();
			LOGGER.info("Loaded config from {}{}: {}",
				dir.resolve(ConfigFile.FILE_NAME), result.written() ? " (written)" : "", config);
		} catch (IOException e) {
			LOGGER.error("Could not read or write {} in {}; using defaults", ConfigFile.FILE_NAME, dir, e);
		}
	}

	public static void onInitializeClient() {
		LOGGER.info("Initializing {} Client on {}", MOD_ID, LivestockCraft.xplat().loader());
	}

	public static Platform xplat() {
		return PLATFORM;
	}

	private static Platform createPlatformInstance() {
		//? if fabric {
		return new FabricPlatform();
		//?} elif neoforge {
		/*return new NeoforgePlatform();
		 *///?}
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
