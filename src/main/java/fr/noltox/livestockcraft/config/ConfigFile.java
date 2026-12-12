package fr.noltox.livestockcraft.config;

import fr.noltox.livestockcraft.LivestockCraft;
import fr.noltox.livestockcraft.domestication.DomesticationConfig;
import fr.noltox.livestockcraft.rodeo.RodeoConfig;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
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

	private static final Set<String> KNOWN_KEYS = Set.of(
		LEGACY_STAGE_THRESHOLDS, KEY_STEPS_GAINED_PER_BIRTH, KEY_RODEO_ENABLED, KEY_RODEO_DIFFICULTY,
		KEY_MILK_COOLDOWN_SECONDS, KEY_SPAWN_WEIGHT_MULTIPLIER, KEY_REDUCE_VANILLA_COW_WEIGHT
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
		LivestockCraftConfig config = new LivestockCraftConfig(
			domestication,
			rodeo,
			reader.integer(KEY_MILK_COOLDOWN_SECONDS, defaults.milkCooldownSeconds(),
				0, LivestockCraftConfig.MAX_MILK_COOLDOWN_SECONDS),
			reader.decimal(KEY_SPAWN_WEIGHT_MULTIPLIER, defaults.bovineSpawnWeightMultiplier(),
				0, LivestockCraftConfig.MAX_SPAWN_WEIGHT_MULTIPLIER),
			reader.bool(KEY_REDUCE_VANILLA_COW_WEIGHT, defaults.reduceVanillaCowWeight())
		);
		reader.warnUnknownKeys();
		boolean needsRewrite = reader.needsRewrite || values.containsKey(LEGACY_STAGE_THRESHOLDS);
		return new Read(config, List.copyOf(reader.warnings), needsRewrite);
	}

	static String render(LivestockCraftConfig config) {
		DomesticationConfig domestication = config.domestication();
		RodeoConfig rodeo = config.rodeo();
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
			# Every bovine has a domestication rate, from 0%% (wild Aurochs) to 100%% (fully domesticated breed).
			# The rate always moves by steps of 5%%. As it rises, the bovine goes through 5 stages: each stage
			# changes its look and its yields.

			# How much a calf gains at birth, in steps of 5%%, over the average rate of its two parents.
			# Example with 1: parents at 20%% and 30%% (average 25%%) give a calf at 30%%.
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
			# Not used yet: milking comes in a later version.
			cooldownSeconds = %d

			[spawning]
			# Bovines spawn naturally wherever vanilla cows spawn, in groups of the same size.
			# Changes only affect chunks generated afterwards, and new spawns in loaded areas.

			# How often bovines spawn compared to vanilla cows.
			# 1.0 = as often as cows, 0.5 = half as often, 2.0 = twice as often, 0 = no natural spawn.
			# Range: 0.0 to %s. Default: 1.0
			bovineSpawnWeightMultiplier = %s

			# true = vanilla cows spawn half as often where bovines spawn, so there are not more cattle overall.
			# false = vanilla cows spawn as usual, next to the bovines. Default: false
			reduceVanillaCowWeight = %s
			""".formatted(
			LivestockCraft.DISCORD_URL,
			DomesticationConfig.MAX_STEPS_GAINED_PER_BIRTH,
			domestication.stepsGainedPerBirth(),
			rodeo.enabled(),
			RodeoConfig.MIN_DIFFICULTY,
			RodeoConfig.MAX_DIFFICULTY,
			rodeo.difficultyMultiplier(),
			LivestockCraftConfig.MAX_MILK_COOLDOWN_SECONDS,
			config.milkCooldownSeconds(),
			LivestockCraftConfig.MAX_SPAWN_WEIGHT_MULTIPLIER,
			config.bovineSpawnWeightMultiplier(),
			config.reduceVanillaCowWeight()
		);
	}

	/** Writes {@code config} to {@code livestockcraft.toml} in {@code configDir}, with the comments. */
	public static void save(Path configDir, LivestockCraftConfig config) throws IOException {
		write(configDir.resolve(FILE_NAME), config);
	}

	private static void write(Path file, LivestockCraftConfig config) throws IOException {
		Files.createDirectories(file.getParent());
		Path temp = file.resolveSibling(FILE_NAME + ".tmp");
		Files.writeString(temp, render(config), StandardCharsets.UTF_8);
		Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
	}

	/** Typed access to parsed values; records a warning and falls back to the default on any problem. */
	private static final class Values {
		private final Map<String, Object> values;
		private final Set<String> used = new HashSet<>();
		private final List<String> warnings = new ArrayList<>();
		private boolean needsRewrite;

		Values(Map<String, Object> values) {
			this.values = values;
		}

		private @Nullable Object raw(String key) {
			used.add(key);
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

		void warnUnknownKeys() {
			for (String key : values.keySet()) {
				if (!used.contains(key) && !KNOWN_KEYS.contains(key)) {
					warnings.add(key + " is not a known option and is ignored");
				}
			}
		}
	}
}
