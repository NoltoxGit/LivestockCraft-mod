package fr.noltox.livestockcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.noltox.livestockcraft.domestication.DomesticationConfig;
import fr.noltox.livestockcraft.domestication.chicken.LayTime;
import fr.noltox.livestockcraft.rodeo.RodeoConfig;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigFileTest {

	private static final LivestockCraftConfig CUSTOM = new LivestockCraftConfig(
		new DomesticationConfig(3), new RodeoConfig(false, 1.5), 120, 0.5, true,
		new ChickenConfig(2.0, true, new LayTime(1, 1), new LayTime(2, 4), new LayTime(3, 1440), new LayTime(1, 2)));

	@TempDir
	Path dir;

	@Test
	void headerLinksTheDiscordServer() {
		assertTrue(ConfigFile.render(CUSTOM).contains("# Questions and help on Discord: https://discord.gg/"),
			"The config file header should link the Discord server");
	}

	@Test
	void missingFileIsCreatedWithDefaultsAndComments() throws IOException {
		ConfigFile.Result result = ConfigFile.load(dir);
		assertEquals(LivestockCraftConfig.DEFAULT, result.config());
		assertTrue(result.written());
		assertTrue(result.warnings().isEmpty());
		String text = Files.readString(dir.resolve(ConfigFile.FILE_NAME));
		assertTrue(text.contains("# How much a calf or a chick gains at birth"));
		assertFalse(text.contains("stageThresholds"));
		assertTrue(text.contains("cooldownSeconds = 60"));
		assertTrue(text.contains("enabled = true"));
		assertTrue(text.contains("difficultyMultiplier = 1.0"));
	}

	@Test
	void generatedFileIsReadBackUnchanged() throws IOException {
		ConfigFile.load(dir);
		String first = Files.readString(dir.resolve(ConfigFile.FILE_NAME));
		ConfigFile.Result second = ConfigFile.load(dir);
		assertEquals(LivestockCraftConfig.DEFAULT, second.config());
		assertFalse(second.written());
		assertTrue(second.warnings().isEmpty());
		assertEquals(first, Files.readString(dir.resolve(ConfigFile.FILE_NAME)));
	}

	@Test
	void customValuesRoundTrip() {
		ConfigFile.Read read = ConfigFile.read(ConfigFile.render(CUSTOM));
		assertEquals(CUSTOM, read.config());
		assertFalse(read.needsRewrite());
		assertTrue(read.warnings().isEmpty());
	}

	@Test
	void userEditsAreRead() throws IOException {
		Path file = dir.resolve(ConfigFile.FILE_NAME);
		ConfigFile.load(dir);
		String edited = Files.readString(file)
			.replace("stepsGainedPerBirth = 1", "stepsGainedPerBirth = 3")
			.replace("difficultyMultiplier = 1.0", "difficultyMultiplier = 2.0")
			.replace("cooldownSeconds = 60", "cooldownSeconds = 30")
			.replace("bovineSpawnWeightMultiplier = 1.0", "bovineSpawnWeightMultiplier = 2");
		Files.writeString(file, edited, StandardCharsets.UTF_8);

		ConfigFile.Result result = ConfigFile.load(dir);
		assertEquals(3, result.config().domestication().stepsGainedPerBirth());
		assertEquals(2.0, result.config().rodeo().difficultyMultiplier());
		assertEquals(30, result.config().milkCooldownSeconds());
		assertEquals(2.0, result.config().bovineSpawnWeightMultiplier());
		assertFalse(result.written());
		assertEquals(edited, Files.readString(file));
	}

	@Test
	void removesLegacyStageThresholdsAndPreservesCurrentOptions() throws IOException {
		Path file = dir.resolve(ConfigFile.FILE_NAME);
		Files.writeString(file, legacyConfig());

		ConfigFile.Result migrated = ConfigFile.load(dir);
		assertEquals(CUSTOM, migrated.config());
		assertTrue(migrated.written());
		assertTrue(migrated.warnings().isEmpty());
		String updated = Files.readString(file);
		assertFalse(updated.contains("stageThresholds"));

		ConfigFile.Result reloaded = ConfigFile.load(dir);
		assertEquals(CUSTOM, reloaded.config());
		assertFalse(reloaded.written());
		assertTrue(reloaded.warnings().isEmpty());
		assertEquals(updated, Files.readString(file));
	}

	@Test
	void retainsParsedSettingsWhenLegacyCleanupCannotWrite() throws IOException {
		Path file = dir.resolve(ConfigFile.FILE_NAME);
		String original = legacyConfig();
		Files.writeString(file, original);
		Files.createDirectory(dir.resolve(ConfigFile.FILE_NAME + ".tmp"));

		ConfigFile.Result result = ConfigFile.load(dir);
		assertEquals(CUSTOM, result.config());
		assertFalse(result.written());
		assertTrue(result.warnings().getFirst().contains("Could not rewrite"));
		assertEquals(original, Files.readString(file));
	}

	private static String legacyConfig() {
		return ConfigFile.render(CUSTOM).replace("[domestication]", """
			[domestication]
			stageThresholds = [0, 20, 40, 60, 80]""");
	}

	@Test
	void invalidValuesFallBackAndAreRewritten() throws IOException {
		Path file = dir.resolve(ConfigFile.FILE_NAME);
		Files.writeString(file, """
			[domestication]
			stepsGainedPerBirth = 2
			[rodeo]
			enabled = true
			difficultyMultiplier = 9.0
			[milking]
			cooldownSeconds = -5
			[spawning]
			bovineSpawnWeightMultiplier = 1.5
			reduceVanillaCowWeight = 1
			[chickens]
			spawnWeightMultiplier = 0.5
			reduceVanillaChickenWeight = false
			redJunglefowlLayMinutes = [15, 10]
			brahmaLayMinutes = 7
			dorkingLayMinutes = [6, 8]
			sussexLayMinutes = [0, 5]
			""");

		ConfigFile.Result result = ConfigFile.load(dir);
		LivestockCraftConfig config = result.config();
		assertEquals(2, config.domestication().stepsGainedPerBirth());
		assertEquals(RodeoConfig.DEFAULT, config.rodeo());
		assertEquals(60, config.milkCooldownSeconds());
		assertEquals(1.5, config.bovineSpawnWeightMultiplier());
		assertFalse(config.reduceVanillaCowWeight());
		assertEquals(0.5, config.chickens().spawnWeightMultiplier());
		assertEquals(new LayTime(10, 15), config.chickens().junglefowlLayTime());
		assertEquals(new LayTime(7, 12), config.chickens().brahmaLayTime());
		assertEquals(new LayTime(6, 8), config.chickens().dorkingLayTime());
		assertEquals(new LayTime(3, 5), config.chickens().sussexLayTime());
		assertEquals(6, result.warnings().size());
		assertTrue(result.written());
		assertEquals(config, ConfigFile.read(Files.readString(file)).config());
	}

	@Test
	void missingKeysAreAddedAndUnknownKeysReported() {
		ConfigFile.Read read = ConfigFile.read("""
			[milking]
			cooldownSeconds = 10
			legacyOption = true
			""");
		assertEquals(10, read.config().milkCooldownSeconds());
		assertEquals(LivestockCraftConfig.DEFAULT.domestication(), read.config().domestication());
		assertEquals(LivestockCraftConfig.DEFAULT.rodeo(), read.config().rodeo());
		assertTrue(read.needsRewrite());
		assertEquals(12, read.warnings().size());
		assertTrue(read.warnings().getLast().contains("milking.legacyOption"));
	}

	@Test
	void rodeoConfigRejectsOutOfRangeDifficulty() {
		assertThrows(IllegalArgumentException.class, () -> new RodeoConfig(true, 0.24));
		assertThrows(IllegalArgumentException.class, () -> new RodeoConfig(true, 4.01));
		assertThrows(IllegalArgumentException.class, () -> new RodeoConfig(true, Double.NaN));
	}

	@Test
	void unparsableFileIsLeftUntouched() throws IOException {
		Path file = dir.resolve(ConfigFile.FILE_NAME);
		String broken = "[milking\ncooldownSeconds = 10\n";
		Files.writeString(file, broken);

		ConfigFile.Result result = ConfigFile.load(dir);
		assertEquals(LivestockCraftConfig.DEFAULT, result.config());
		assertFalse(result.written());
		assertEquals(1, result.warnings().size());
		assertEquals(broken, Files.readString(file));
	}

	@Test
	void parserHandlesTheSupportedSubset() throws SimpleToml.ParseException {
		Map<String, Object> values = SimpleToml.parse("""
			# comment
			top = -3
			[section]
			flag = true   # trailing comment
			ratio = 2.5e1
			list = [1, 2, 3,]
			empty = []
			""");
		assertEquals(-3L, values.get("top"));
		assertEquals(true, values.get("section.flag"));
		assertEquals(25.0, values.get("section.ratio"));
		assertEquals(List.of(1L, 2L, 3L), values.get("section.list"));
		assertEquals(List.of(), values.get("section.empty"));
	}

	@Test
	void parserRejectsUnsupportedSyntax() {
		assertThrows(SimpleToml.ParseException.class, () -> SimpleToml.parse("a = 1\na = 2"));
		assertThrows(SimpleToml.ParseException.class, () -> SimpleToml.parse("a = \"text\""));
		assertThrows(SimpleToml.ParseException.class, () -> SimpleToml.parse("a = [1,\n2]"));
		assertThrows(SimpleToml.ParseException.class, () -> SimpleToml.parse("a ="));
		assertThrows(SimpleToml.ParseException.class, () -> SimpleToml.parse("[[array]]"));
		assertThrows(SimpleToml.ParseException.class, () -> SimpleToml.parse("just text"));
		assertThrows(SimpleToml.ParseException.class, () -> SimpleToml.parse("a = 99999999999999999999"));
	}
}
