package fr.noltox.livestockcraft.domestication.bovine;

import fr.noltox.livestockcraft.domestication.Climate;
import fr.noltox.livestockcraft.domestication.DomesticationConfig;
import fr.noltox.livestockcraft.domestication.DomesticationMath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class DefinitionsTest {

	@Test
	void defaultConfigAddsOneStepPerBirth() {
		assertEquals(1, DomesticationConfig.DEFAULT.stepsGainedPerBirth());
	}

	@Test
	void bovinesEnterTheBosTaurusStageAtTwentyFivePercent() {
		List<Integer> thresholds = BovineDomestication.STAGE_THRESHOLDS;
		assertEquals(BovineDomestication.STAGE_COUNT, thresholds.size());
		assertEquals(List.of(0, 5, 25, 50, 75, 100), thresholds);
		assertEquals(1, DomesticationMath.stageOf(20, thresholds));
		assertEquals(2, BovineDomestication.BOS_TAURUS_STAGE);
		assertEquals(BovineDomestication.BOS_TAURUS_STAGE, DomesticationMath.stageOf(25, thresholds));
		assertEquals(20, DomesticationMath.lockCap(1, thresholds));
	}

	@Test
	void bovinesEnterTheAberdeenshireHummliesStageAtFiftyPercent() {
		List<Integer> thresholds = BovineDomestication.STAGE_THRESHOLDS;
		assertEquals(BovineDomestication.BOS_TAURUS_STAGE, DomesticationMath.stageOf(45, thresholds));
		assertEquals(3, BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE);
		assertEquals(BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE, DomesticationMath.stageOf(50, thresholds));
		assertEquals(45, DomesticationMath.lockCap(BovineDomestication.BOS_TAURUS_STAGE, thresholds));
		assertEquals(50, DomesticationMath.inherit(45, 45, DomesticationConfig.DEFAULT.stepsGainedPerBirth()));
	}

	@Test
	void bovinesEnterTheAngusDoddieStageAtSeventyFivePercent() {
		List<Integer> thresholds = BovineDomestication.STAGE_THRESHOLDS;
		assertEquals(BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE, DomesticationMath.stageOf(70, thresholds));
		assertEquals(4, BovineDomestication.ANGUS_DODDIE_STAGE);
		assertEquals(BovineDomestication.ANGUS_DODDIE_STAGE, DomesticationMath.stageOf(75, thresholds));
		assertEquals(BovineDomestication.ANGUS_DODDIE_STAGE, DomesticationMath.stageOf(95, thresholds));
		assertEquals(70, DomesticationMath.lockCap(BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE, thresholds));
		assertEquals(95, DomesticationMath.lockCap(BovineDomestication.ANGUS_DODDIE_STAGE, thresholds));
		assertEquals(75, DomesticationMath.inherit(70, 70, DomesticationConfig.DEFAULT.stepsGainedPerBirth()));
	}

	@Test
	void bovinesEnterTheBlackAngusStageAtOneHundredPercent() {
		List<Integer> thresholds = BovineDomestication.STAGE_THRESHOLDS;
		assertEquals(BovineDomestication.ANGUS_DODDIE_STAGE, DomesticationMath.stageOf(95, thresholds));
		assertEquals(5, BovineDomestication.BLACK_ANGUS_STAGE);
		assertEquals(BovineDomestication.BLACK_ANGUS_STAGE, DomesticationMath.stageOf(100, thresholds));
		assertEquals(DomesticationMath.MAX_RATE, DomesticationMath.lockCap(BovineDomestication.BLACK_ANGUS_STAGE, thresholds));
		assertEquals(100, DomesticationMath.inherit(95, 95, DomesticationConfig.DEFAULT.stepsGainedPerBirth()));
	}

	@Test
	void configRejectsOutOfRangeSteps() {
		assertThrows(IllegalArgumentException.class, () -> new DomesticationConfig(-1));
		assertThrows(IllegalArgumentException.class, () -> new DomesticationConfig(21));
	}

	@Test
	void blackAngusPathIsTheBeefDefault() {
		PathRegistry registry = BuiltinPathRegistry.INSTANCE;
		BreedPath path = registry.byId("black_angus").orElseThrow();
		assertEquals(Family.BEEF, path.family());
		assertEquals(
			List.of("aurochs", "aurochs_tame", "bos_taurus", "aberdeenshire_hummlies", "angus_doddie", "black_angus"),
			path.skinIds());
		assertEquals("angus_doddie", path.skinId(4));
		assertEquals("black_angus", path.skinId(5));
		assertEquals(Optional.of(path), registry.defaultFor(Family.BEEF));
	}

	@Test
	void primHolsteinPathIsTheDairyDefault() {
		PathRegistry registry = BuiltinPathRegistry.INSTANCE;
		BreedPath path = registry.byId("prim_holstein").orElseThrow();
		assertEquals(Family.YIELD, path.family());
		assertEquals(List.of("aurochs", "aurochs_tame", "bos_taurus", "black_pie", "holstein", "prim_holstein"),
			path.skinIds());
		assertEquals(Optional.of(path), registry.defaultFor(Family.YIELD));
	}

	@Test
	void beefRequiresAnExcellencePouchForEachParent() {
		assertEquals(BuiltinPathRegistry.BLACK_ANGUS, BuiltinPathRegistry.line(Climate.TEMPERATE, true, true));
		assertEquals(BuiltinPathRegistry.PRIM_HOLSTEIN, BuiltinPathRegistry.line(Climate.TEMPERATE, true, false));
		assertEquals(BuiltinPathRegistry.PRIM_HOLSTEIN, BuiltinPathRegistry.line(Climate.TEMPERATE, false, true));
		assertEquals(BuiltinPathRegistry.PRIM_HOLSTEIN, BuiltinPathRegistry.line(Climate.TEMPERATE, false, false));
	}

	@Test
	void coldLineFollowsThePouchRule() {
		assertEquals(BuiltinPathRegistry.SHORTHORN, BuiltinPathRegistry.line(Climate.COLD, true, true));
		assertEquals(BuiltinPathRegistry.MONTBELIARDE, BuiltinPathRegistry.line(Climate.COLD, true, false));
		assertEquals(BuiltinPathRegistry.MONTBELIARDE, BuiltinPathRegistry.line(Climate.COLD, false, false));
	}

	@Test
	void coldPathsListTheColdBreeds() {
		assertEquals(Family.BEEF, BuiltinPathRegistry.SHORTHORN.family());
		assertEquals(List.of("aurochs_cold", "aurochs_tame_cold", "bos_taurus_cold", "highland", "galloway", "shorthorn"),
			BuiltinPathRegistry.SHORTHORN.skinIds());
		assertEquals(Family.YIELD, BuiltinPathRegistry.MONTBELIARDE.family());
		assertEquals(List.of("aurochs_cold", "aurochs_tame_cold", "bos_taurus_cold", "vosgienne", "ferrandaise", "montbeliarde"),
			BuiltinPathRegistry.MONTBELIARDE.skinIds());
		// The temperate paths stay the defaults of their family.
		assertEquals(Optional.of(BuiltinPathRegistry.BLACK_ANGUS), BuiltinPathRegistry.INSTANCE.defaultFor(Family.BEEF));
		assertEquals(Optional.of(BuiltinPathRegistry.PRIM_HOLSTEIN), BuiltinPathRegistry.INSTANCE.defaultFor(Family.YIELD));
	}

	@Test
	void savedClimatesRoundTripAndMissingClimateDefaultsToTemperate() {
		assertEquals(Climate.WARM, Climate.fromSaved("warm"));
		assertEquals(Climate.TEMPERATE, Climate.fromSaved(""));
		assertEquals(Climate.TEMPERATE, Climate.fromSaved("temperate"));
		assertEquals(Climate.COLD, Climate.fromSaved("cold"));
	}

	@Test
	void warmCalvesFollowTheTwoPouchRuleAndKeepTheirClimate() {
		assertEquals(BuiltinPathRegistry.NDAMA, BuiltinPathRegistry.line(Climate.WARM, true, true));
		assertEquals(BuiltinPathRegistry.AMZ, BuiltinPathRegistry.line(Climate.WARM, false, false));
		assertEquals(BuiltinPathRegistry.AMZ, BuiltinPathRegistry.line(Climate.WARM, true, false));
		assertEquals(BuiltinPathRegistry.AMZ, BuiltinPathRegistry.line(Climate.WARM, false, true));
		assertEquals(Family.BEEF, BuiltinPathRegistry.NDAMA.family());
		assertEquals(Family.YIELD, BuiltinPathRegistry.AMZ.family());
		assertEquals("humped_aurochs", BovineDomestication.skinId(Climate.WARM, null, false, 0));
		assertEquals("humped_aurochs_tame", BovineDomestication.skinId(Climate.WARM, null, true, 1));
		assertEquals("humped_aurochs_baby", BovineDomestication.calfSkinId("humped_aurochs_tame"));
		assertEquals(List.of("humped_aurochs", "humped_aurochs_tame", "humped_bos_taurus", "watusi", "afrikaner", "ndama"),
			BuiltinPathRegistry.NDAMA.skinIds());
		assertEquals(List.of("humped_aurochs", "humped_aurochs_tame", "humped_bos_taurus", "red_sindhi", "sahiwal", "amz"),
			BuiltinPathRegistry.AMZ.skinIds());
		assertFalse(BovineDomestication.canBeSheared(BuiltinPathRegistry.NDAMA, 5));
	}

	@Test
	void pathRejectsWrongSizesAndIds() {
		List<String> skins = List.of("a", "b", "c", "d", "e", "f");
		assertThrows(IllegalArgumentException.class, () -> new BreedPath("Bad Id", Family.BEEF, skins));
		assertThrows(IllegalArgumentException.class, () -> new BreedPath("p", Family.BEEF, List.of("a")));
		assertThrows(IllegalArgumentException.class, () -> new BreedPath("p", Family.BEEF, List.of("a", "b", "c", "d", "e", "Bad")));
	}

	@Test
	void enumIdsRoundTrip() {
		for (Family family : Family.values()) {
			assertEquals(Optional.of(family), Family.byId(family.id()));
		}
		for (Climate climate : Climate.values()) {
			assertEquals(Optional.of(climate), Climate.byId(climate.id()));
		}
		assertEquals("beef", Family.BEEF.id());
		assertEquals("cold", Climate.COLD.id());
		assertTrue(Family.byId("BEEF").isEmpty());
	}

	@Test
	void skinFollowsClimatePathAndStage() {
		assertEquals("aurochs", BovineDomestication.skinId(Climate.TEMPERATE, null, false, 0));
		assertEquals("aurochs_cold", BovineDomestication.skinId(Climate.COLD, null, false, 0));
		assertEquals("aurochs_cold", BovineDomestication.skinId(Climate.COLD, BuiltinPathRegistry.SHORTHORN, false, 5));
		assertEquals("aurochs_tame", BovineDomestication.skinId(Climate.TEMPERATE, null, true, 1));
		assertEquals("aurochs_tame_cold", BovineDomestication.skinId(Climate.COLD, null, true, 1));
		assertEquals("aurochs_tame", BovineDomestication.skinId(Climate.TEMPERATE, BuiltinPathRegistry.BLACK_ANGUS, true, 1));
		assertEquals("bos_taurus", BovineDomestication.skinId(Climate.TEMPERATE, BuiltinPathRegistry.PRIM_HOLSTEIN, true, 2));
		assertEquals("bos_taurus_cold", BovineDomestication.skinId(Climate.COLD, BuiltinPathRegistry.SHORTHORN, true, 2));
		assertEquals("highland", BovineDomestication.skinId(Climate.COLD, BuiltinPathRegistry.SHORTHORN, true, 3));
		assertEquals("holstein", BovineDomestication.skinId(Climate.TEMPERATE, BuiltinPathRegistry.PRIM_HOLSTEIN, true, 4));
		assertEquals("montbeliarde", BovineDomestication.skinId(Climate.COLD, BuiltinPathRegistry.MONTBELIARDE, true, 5));
		assertEquals("black_angus", BovineDomestication.skinId(Climate.TEMPERATE, BuiltinPathRegistry.BLACK_ANGUS, true, 99));
	}

	@Test
	void calvesUseTheWildCalfOfTamedAurochs() {
		assertEquals("aurochs_baby", BovineDomestication.calfSkinId("aurochs"));
		assertEquals("aurochs_baby", BovineDomestication.calfSkinId("aurochs_tame"));
		assertEquals("aurochs_cold_baby", BovineDomestication.calfSkinId("aurochs_tame_cold"));
		assertEquals("highland_baby", BovineDomestication.calfSkinId("highland"));
	}

	@Test
	void onlyAdultColdBeefBreedsAreShearable() {
		assertFalse(BovineDomestication.canBeSheared(BuiltinPathRegistry.SHORTHORN, BovineDomestication.BOS_TAURUS_STAGE));
		assertTrue(BovineDomestication.canBeSheared(BuiltinPathRegistry.SHORTHORN, 3));
		assertTrue(BovineDomestication.canBeSheared(BuiltinPathRegistry.SHORTHORN, 5));
		assertFalse(BovineDomestication.canBeSheared(BuiltinPathRegistry.MONTBELIARDE, 5));
		assertFalse(BovineDomestication.canBeSheared(BuiltinPathRegistry.BLACK_ANGUS, 5));
		assertFalse(BovineDomestication.canBeSheared(null, 5));
	}

	@Test
	void spawnEggStageMatchesTamedAndStage() {
		assertEquals(0, BovineDomestication.spawnEggStage(false, 0));
		assertEquals(0, BovineDomestication.spawnEggStage(false, BovineDomestication.BLACK_ANGUS_STAGE));
		assertEquals(1, BovineDomestication.spawnEggStage(true, -1));
		assertEquals(1, BovineDomestication.spawnEggStage(true, 0));
		assertEquals(1, BovineDomestication.spawnEggStage(true, 1));
		assertEquals(BovineDomestication.BOS_TAURUS_STAGE,
			BovineDomestication.spawnEggStage(true, BovineDomestication.BOS_TAURUS_STAGE));
		assertEquals(BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE,
			BovineDomestication.spawnEggStage(true, BovineDomestication.ABERDEENSHIRE_HUMMLIES_STAGE));
		assertEquals(BovineDomestication.ANGUS_DODDIE_STAGE,
			BovineDomestication.spawnEggStage(true, BovineDomestication.ANGUS_DODDIE_STAGE));
		assertEquals(BovineDomestication.BLACK_ANGUS_STAGE,
			BovineDomestication.spawnEggStage(true, BovineDomestication.BLACK_ANGUS_STAGE));
		assertEquals(BovineDomestication.BLACK_ANGUS_STAGE, BovineDomestication.spawnEggStage(true, 99));
	}
}
