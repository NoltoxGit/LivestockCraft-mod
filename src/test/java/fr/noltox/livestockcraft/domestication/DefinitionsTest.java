package fr.noltox.livestockcraft.domestication;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
		assertEquals(DomesticationMath.STAGE_COUNT, thresholds.size());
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
		assertTrue(registry.defaultFor(Family.YIELD).isEmpty());
	}

	@Test
	void pathRejectsWrongSizesAndIds() {
		List<Double> yields = List.of(1.0, 1.0, 1.0, 1.0, 1.0, 1.0);
		List<String> skins = List.of("a", "b", "c", "d", "e", "f");
		assertThrows(IllegalArgumentException.class, () -> new BreedPath("Bad Id", Family.BEEF, skins, yields));
		assertThrows(IllegalArgumentException.class, () -> new BreedPath("p", Family.BEEF, List.of("a"), yields));
		assertThrows(IllegalArgumentException.class, () -> new BreedPath("p", Family.BEEF, skins, List.of(1.0)));
		assertThrows(IllegalArgumentException.class,
			() -> new BreedPath("p", Family.BEEF, skins, List.of(1.0, 1.0, -1.0, 1.0, 1.0, 1.0)));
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
}
