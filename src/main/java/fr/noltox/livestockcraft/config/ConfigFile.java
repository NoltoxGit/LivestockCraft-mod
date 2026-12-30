package fr.noltox.livestockcraft.config;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.domestication.DomesticationConfig;
import fr.noltox.livestockcraft.domestication.chicken.LayTime;
import fr.noltox.livestockcraft.rodeo.RodeoConfig;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Loads and writes {@code livestockcraft.toml}.
 * <p>
 * A missing file is created with defaults and comments. Missing or invalid values fall back to their default,
 * are reported as warnings, and the file is rewritten with the corrected values. The retired stage thresholds
 * option is removed on load. If a rewrite fails, the parsed settings still take effect. A file that cannot be
 * parsed is never overwritten: defaults are used until it is fixed.
 */
public final class ConfigFile {

	public static final String FILE_NAME = "livestockcraft.toml";

	private static final String LEGACY_STAGE_THRESHOLDS = "domestication.stageThresholds";
	static final String KEY_STEPS_GAINED_PER_BIRTH = "domestication.stepsGainedPerBirth";
	static final String KEY_RODEO_ENABLED = "rodeo.enabled";
	static final String KEY_RODEO_DIFFICULTY = "rodeo.difficultyMultiplier";
	static final String KEY_MILK_COOLDOWN_SECONDS = "milking.cooldownSeconds";
	static final String KEY_SPAWN_WEIGHT_MULTIPLIER = "spawning.bovineSpawnWeightMultiplier";
	static final String KEY_REDUCE_VANILLA_COW_WEIGHT = "spawning.reduceVanillaCowWeight";
	static final String KEY_CHICKEN_SPAWN_WEIGHT_MULTIPLIER = "chickens.spawnWeightMultiplier";
	static final String KEY_REDUCE_VANILLA_CHICKEN_WEIGHT = "chickens.reduceVanillaChickenWeight";
	static final String KEY_STAGE_0_LAY_MINUTES = "chickens.stage0LayMinutes";
	static final String KEY_STAGE_50_LAY_MINUTES = "chickens.stage50LayMinutes";
	static final String KEY_STAGE_75_LAY_MINUTES = "chickens.stage75LayMinutes";
	static final String KEY_STAGE_100_LAY_MINUTES = "chickens.stage100LayMinutes";

	private static final Set<String> KNOWN_KEYS = Set.of(
		LEGACY_STAGE_THRESHOLDS, KEY_STEPS_GAINED_PER_BIRTH, KEY_RODEO_ENABLED, KEY_RODEO_DIFFICULTY,
		KEY_MILK_COOLDOWN_SECONDS, KEY_SPAWN_WEIGHT_MULTIPLIER, KEY_REDUCE_VANILLA_COW_WEIGHT,
		KEY_CHICKEN_SPAWN_WEIGHT_MULTIPLIER, KEY_REDUCE_VANILLA_CHICKEN_WEIGHT, KEY_STAGE_0_LAY_MINUTES,
		KEY_STAGE_50_LAY_MINUTES, KEY_STAGE_75_LAY_MINUTES, KEY_STAGE_100_LAY_MINUTES,
		"pigs.spawnWeightMultiplier", "pigs.reduceVanillaPigWeight", "pigs.digMinutes0", "pigs.digMinutes100"
	);

	private ConfigFile() {
	}

	/**
	 * What {@link #load} found.
	 *
	 * @param config   the values in effect
	 * @param warnings human-readable problems found in the file, to be logged
	 * @param written  whether the file was created or rewritten
	 */
	public record Result(LivestockCraftConfig config, List<String> warnings, boolean written) {
	}

	/** Parsed file content, before anything is written. */
	record Read(LivestockCraftConfig config, List<String> warnings, boolean needsRewrite) {
	}

	public static Result load(Path configDir) throws IOException {
		Path file = configDir.resolve(FILE_NAME);
		if (Files.notExists(file)) {
			write(file, LivestockCraftConfig.DEFAULT);
			return new Result(LivestockCraftConfig.DEFAULT, List.of(), true);
		}
		Read read = read(Files.readString(file, StandardCharsets.UTF_8));
		if (!read.needsRewrite()) {
			return new Result(read.config(), read.warnings(), false);
		}
		try {
			write(file, read.config());
			return new Result(read.config(), read.warnings(), true);
		} catch (IOException e) {
			List<String> warnings = new ArrayList<>(read.warnings());
			warnings.add("Could not rewrite " + file + ": " + e.getMessage());
			return new Result(read.config(), List.copyOf(warnings), false);
		}
	}

	static Read read(String text) {
		Map<String, Object> values;
		try {
			values = SimpleToml.parse(text);
		} catch (SimpleToml.ParseException e) {
			return new Read(LivestockCraftConfig.DEFAULT,
				List.of(FILE_NAME + " could not be parsed (" + e.getMessage() + "); using defaults, the file is left untouched"),
				false);
		}
		Values reader = new Values(values);
		LivestockCraftConfig defaults = LivestockCraftConfig.DEFAULT;
		DomesticationConfig domestication = new DomesticationConfig(
			reader.integer(KEY_STEPS_GAINED_PER_BIRTH, defaults.domestication().stepsGainedPerBirth(),
				0, DomesticationConfig.MAX_STEPS_GAINED_PER_BIRTH)
		);
		RodeoConfig rodeo = new RodeoConfig(
			reader.bool(KEY_RODEO_ENABLED, defaults.rodeo().enabled()),
			reader.decimal(KEY_RODEO_DIFFICULTY, defaults.rodeo().difficultyMultiplier(),
				RodeoConfig.MIN_DIFFICULTY, RodeoConfig.MAX_DIFFICULTY)
		);
		ChickenConfig defaultChickens = defaults.chickens();
		ChickenConfig chickens = new ChickenConfig(
			reader.decimal(KEY_CHICKEN_SPAWN_WEIGHT_MULTIPLIER, defaultChickens.spawnWeightMultiplier(),
				0, LivestockCraftConfig.MAX_SPAWN_WEIGHT_MULTIPLIER),
			reader.bool(KEY_REDUCE_VANILLA_CHICKEN_WEIGHT, defaultChickens.reduceVanillaChickenWeight()),
			reader.layTime(KEY_STAGE_0_LAY_MINUTES, defaultChickens.stage0LayTime()),
			reader.layTime(KEY_STAGE_50_LAY_MINUTES, defaultChickens.stage50LayTime()),
			reader.layTime(KEY_STAGE_75_LAY_MINUTES, defaultChickens.stage75LayTime()),
			reader.layTime(KEY_STAGE_100_LAY_MINUTES, defaultChickens.stage100LayTime())
		);
		PigConfig pigs = readPigs(reader);
		LivestockCraftConfig config = new LivestockCraftConfig(domestication, rodeo,
			reader.integer(
				KEY_MILK_COOLDOWN_SECONDS, defaults.milkCooldownSeconds(), 0, LivestockCraftConfig.MAX_MILK_COOLDOWN_SECONDS),
			reader.decimal(KEY_SPAWN_WEIGHT_MULTIPLIER, defaults.bovineSpawnWeightMultiplier(), 0,
				LivestockCraftConfig.MAX_SPAWN_WEIGHT_MULTIPLIER),
			reader.bool(KEY_REDUCE_VANILLA_COW_WEIGHT, defaults.reduceVanillaCowWeight()), chickens, pigs);
		reader.warnUnknownKeys();
		boolean needsRewrite = reader.needsRewrite || values.containsKey(LEGACY_STAGE_THRESHOLDS);
		return new Read(config, List.copyOf(reader.warnings), needsRewrite);
	}

	private static PigConfig readPigs(Values reader) {
		// Older files have no pig section. Add it without reporting four missing keys.
		if (reader.values.keySet().stream().noneMatch(key -> key.startsWith("pigs."))) {
			reader.needsRewrite = true;
			return PigConfig.DEFAULT;
		}
		LayTime start = reader.layTime("pigs.digMinutes0", PigConfig.DEFAULT.start());
		LayTime end = reader.layTime("pigs.digMinutes100", PigConfig.DEFAULT.end());
		if (start.minMinutes() < end.minMinutes() || start.maxMinutes() < end.maxMinutes()) {
			reader.warnings.add("Pig digging intervals must decrease with domestication. Using the default intervals.");
			reader.needsRewrite = true;
			start = PigConfig.DEFAULT.start();
			end = PigConfig.DEFAULT.end();
		}
		return new PigConfig(reader.decimal("pigs.spawnWeightMultiplier", 1.0, 0, LivestockCraftConfig.MAX_SPAWN_WEIGHT_MULTIPLIER),
			reader.bool("pigs.reduceVanillaPigWeight", false), start, end);
	}

	static String render(LivestockCraftConfig config) {
		DomesticationConfig domestication = config.domestication();
		RodeoConfig rodeo = config.rodeo();
		ChickenConfig chickens = config.chickens();
		return """
			# LivestockCraft configuration
			# Questions and help on Discord: %s
			#
			# How to use this file:
			# - Change a value after the "=" sign, save the file, then restart the game or the server.
			# - Values can also be changed in game: Mods screen > LivestockCraft > Config
			#   (on Fabric, this needs the Mod Menu mod).
			# - A missing or invalid value is reset to its default, and a warning is written in the log.
			# - If the file cannot be read at all, the defaults are used and the file is left as is until fixed.
			# - Delete this file to get it back with all the default values.

			[domestication]
			# Every bovine and chicken has a domestication rate, from 0%% (wild) to 100%% (fully domesticated breed).
			# The rate always moves by steps of 5%%. As it rises, the animal goes through stages: each stage
			# changes its look and its yields.

			# How much a calf or a chick gains at birth, in steps of 5%%, over the average rate of its two parents.
			# With 1 step, two parents at 25%% give a baby at 30%%.
			# 0 means breeding never raises the rate. Range: 0 to %d. Default: 1
			stepsGainedPerBirth = %d

			[rodeo]
			# Optional rodeo mini-game on domesticated adult bovines using a bull rope.

			# true = players can start a rodeo ride. false = rodeo is disabled. Default: true
			enabled = %s

			# Multiplier on QTE speed and grip drain: 1.0 = normal, 0.5 = easier, 2.0 = harder.
			# Range: %s to %s. Default: 1.0
			difficultyMultiplier = %s

			[milking]
			# Seconds to wait before the same bovine can be milked again. Range: 0 to %d. Default: 60
			cooldownSeconds = %d

			[spawning]
			# Bovines spawn naturally wherever vanilla cows spawn, in groups of the same size.
			# Changes only affect chunks generated afterwards, and new spawns in loaded areas.

			# How often bovines spawn compared to vanilla cows.
			# 1.0 = as often as cows, 0.5 = half as often, 2.0 = twice as often, 0 = no natural spawn.
			# Range: 0.0 to %s. Default: 1.0
			bovineSpawnWeightMultiplier = %s

			# true = halve the vanilla cow spawn weight where bovines spawn.
			# false = vanilla cows spawn as usual, next to the bovines. Default: false
			reduceVanillaCowWeight = %s

			[chickens]
			# Red Junglefowl spawn naturally next to vanilla chickens. In cold and warm biomes, they have their
			# own look and also spawn where vanilla chickens do not.

			# How often they spawn compared to vanilla chickens. 0 = no natural spawn.
			# Range: 0.0 to %s. Default: 1.0
			spawnWeightMultiplier = %s

			# true = halve the vanilla chicken spawn weight where Red Junglefowl spawn. Default: false
			reduceVanillaChickenWeight = %s

			# Minutes between two eggs of a hen, drawn between [shortest, longest] for each egg.
			# Only hens lay. A vanilla chicken lays every 5 to 10 minutes. Range: 1 to %d.
			# One value per domestication stage, for the breeds of every climate alike:
			#   stage0   = Red Junglefowl, below 50%%. Default: [10, 15]
			#   stage50  = Brahma, Houdan, Transylvanian Naked Neck. Default: [7, 12]
			#   stage75  = Dorking, Cochin, Malay Game. Default: [5, 10]
			#   stage100 = Sussex, Faverolles, Leghorn. Default: [3, 5]
			stage0LayMinutes = %s
			stage50LayMinutes = %s
			stage75LayMinutes = %s
			stage100LayMinutes = %s

			[pigs]
			spawnWeightMultiplier = %s
			reduceVanillaPigWeight = %s
			# Interpolate between these bounds. Only adults at 25%% and above dig.
			digMinutes0 = %s
			digMinutes100 = %s
			""".formatted(LivestockCraft.DISCORD_URL, DomesticationConfig.MAX_STEPS_GAINED_PER_BIRTH,
			domestication.stepsGainedPerBirth(), rodeo.enabled(), RodeoConfig.MIN_DIFFICULTY, RodeoConfig.MAX_DIFFICULTY,
			rodeo.difficultyMultiplier(), LivestockCraftConfig.MAX_MILK_COOLDOWN_SECONDS, config.milkCooldownSeconds(),
			LivestockCraftConfig.MAX_SPAWN_WEIGHT_MULTIPLIER, config.bovineSpawnWeightMultiplier(), config.reduceVanillaCowWeight(),
			LivestockCraftConfig.MAX_SPAWN_WEIGHT_MULTIPLIER, chickens.spawnWeightMultiplier(), chickens.reduceVanillaChickenWeight(),
			LayTime.MAX_MINUTES, list(chickens.stage0LayTime()), list(chickens.stage50LayTime()), list(chickens.stage75LayTime()),
			list(chickens.stage100LayTime()), config.pigs().spawnWeightMultiplier(), config.pigs().reduceVanillaPigWeight(),
			list(config.pigs().start()), list(config.pigs().end()));
	}

	private static List<Integer> list(LayTime time) {
		return List.of(time.minMinutes(), time.maxMinutes());
	}

	/** Writes {@code config} to {@code livestockcraft.toml} in {@code configDir}, with the comments. */
	public static void save(Path configDir, LivestockCraftConfig config) throws IOException {
		write(configDir.resolve(FILE_NAME), config);
	}

	private static void write(Path file, LivestockCraftConfig config) throws IOException {
		Path parent = file.getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}
		Path temp = file.resolveSibling(FILE_NAME + ".tmp");
		Files.writeString(temp, render(config), StandardCharsets.UTF_8);
		Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
	}

	/** Typed access to parsed values; records a warning and falls back to the default on any problem. */
	private static final class Values {
		private final Map<String, Object> values;
		private final List<String> warnings = new ArrayList<>();
		private boolean needsRewrite;

		Values(Map<String, Object> values) {
			this.values = values;
		}

		private @Nullable Object raw(String key) {
			Object value = values.get(key);
			if (value == null) {
				needsRewrite = true;
				warnings.add(key + " is missing; using the default");
			}
			return value;
		}

		private void invalid(String key, Object value, String expected, Object fallback) {
			needsRewrite = true;
			warnings.add(key + " = " + value + " is invalid (expected " + expected + "); using " + fallback);
		}

		int integer(String key, int fallback, int min, int max) {
			Object value = raw(key);
			if (value == null) {
				return fallback;
			}
			if (value instanceof Long number && number >= min && number <= max) {
				return number.intValue();
			}
			invalid(key, value, "an integer from " + min + " to " + max, fallback);
			return fallback;
		}

		double decimal(String key, double fallback, double min, double max) {
			Object value = raw(key);
			if (value == null) {
				return fallback;
			}
			if (value instanceof Number number) {
				double decimal = number.doubleValue();
				if (decimal >= min && decimal <= max) {
					return decimal;
				}
			}
			invalid(key, value, "a number from " + min + " to " + max, fallback);
			return fallback;
		}

		boolean bool(String key, boolean fallback) {
			Object value = raw(key);
			if (value == null) {
				return fallback;
			}
			if (value instanceof Boolean bool) {
				return bool;
			}
			invalid(key, value, "true or false", fallback);
			return fallback;
		}

		LayTime layTime(String key, LayTime fallback) {
			Object value = raw(key);
			if (value == null) {
				return fallback;
			}
			if (value instanceof List<?> bounds && bounds.size() == 2
				&& bounds.get(0) instanceof Long min && bounds.get(1) instanceof Long max
				&& min >= 1 && min <= max && max <= LayTime.MAX_MINUTES) {
				return new LayTime(min.intValue(), max.intValue());
			}
			invalid(key, value, "[shortest, longest] in minutes from 1 to " + LayTime.MAX_MINUTES, list(fallback));
			return fallback;
		}

		void warnUnknownKeys() {
			for (String key : values.keySet()) {
				if (!KNOWN_KEYS.contains(key)) {
					warnings.add(key + " is not a known option and is ignored");
				}
			}
		}
	}
}
