package fr.noltox.livestockcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/** Boxes come from the real models, in pixels relative to the bone pivot. */
class AccessoryFitTest {

	private static final float[] REFERENCE_BARREL = {-6, -11, -7, 6, 2, 3};
	private static final float[] REFERENCE_CHEST = {-6.5F, 2, -8, 6.5F, 11, 4};
	private static final List<float[]> REFERENCE_BODY = List.of(REFERENCE_BARREL, REFERENCE_CHEST);
	private static final List<float[]> BLACK_ANGUS_BODY = List.of(new float[] {-6, -12, -7, 6, 2, 3},
		new float[] {-6.5F, 2, -9, 6.5F, 12, 5});

	private static final float[] REFERENCE_HEAD = {-4, -4, -6, 4, 4, 0};
	private static final float[] REFERENCE_HORN = {-8, 1, -5, -4, 3, -3};
	/** Black Angus head and muzzle: its pivot moved one pixel forward with its cubes. */
	private static final List<float[]> BLACK_ANGUS_HEAD = List.of(new float[] {-4, -4, -6, 4, 4, 0},
		new float[] {-3, -4, -8, 3, 0, -6});

	@Test
	void sashChestFollowsTheDeeperBlackAngusChest() {
		float[] sashChest = {-6.85F, 1.65F, -8.35F, 6.85F, 11.35F, 4.35F};
		assertEquals(1, AccessoryFit.nearest(REFERENCE_BODY, sashChest));
		assertEquals(1, AccessoryFit.counterpart(BLACK_ANGUS_BODY, REFERENCE_CHEST));
		float[] chest = BLACK_ANGUS_BODY.get(1);
		assertEquals(5 + 0.35F * 14 / 12, AccessoryFit.map(REFERENCE_CHEST, chest, 2, 4.35F), 1.0E-4F);
		assertEquals(-9, AccessoryFit.map(REFERENCE_CHEST, chest, 2, -8), 1.0E-4F);
		assertEquals(12, AccessoryFit.map(REFERENCE_CHEST, chest, 1, 11), 1.0E-4F);
	}

	@Test
	void sashBarrelFollowsTheLongerAngusBarrel() {
		assertEquals(0, AccessoryFit.counterpart(BLACK_ANGUS_BODY, REFERENCE_BARREL));
		float[] barrel = BLACK_ANGUS_BODY.get(0);
		assertEquals(-12, AccessoryFit.map(REFERENCE_BARREL, barrel, 1, -11), 1.0E-4F);
		assertEquals(2, AccessoryFit.map(REFERENCE_BARREL, barrel, 1, 2), 1.0E-4F);
		assertEquals(3, AccessoryFit.map(REFERENCE_BARREL, barrel, 2, 3), 1.0E-4F);
	}

	@Test
	void headThatOnlyMovedWithItsPivotStaysTheSame() {
		assertEquals(0, AccessoryFit.counterpart(BLACK_ANGUS_HEAD, REFERENCE_HEAD));
		for (int axis = 0; axis < 3; axis++) {
			assertEquals(4.6F, AccessoryFit.map(REFERENCE_HEAD, BLACK_ANGUS_HEAD.get(0), axis, 4.6F), 1.0E-4F);
		}
	}

	@Test
	void crownOnTopOfTheHeadIsNotTakenByAHorn() {
		float[] crownSide = {3.4F, 3.4F, -6.6F, 5.6F, 6.6F, 0.6F};
		assertEquals(0, AccessoryFit.nearest(List.of(REFERENCE_HEAD, REFERENCE_HORN), crownSide));
	}

	@Test
	void hornWithoutCounterpartOnAPolledBreedIsLeftAlone() {
		assertEquals(-1, AccessoryFit.counterpart(BLACK_ANGUS_HEAD, REFERENCE_HORN));
		assertEquals(-1, AccessoryFit.nearest(List.of(), REFERENCE_HORN));
	}

	@Test
	void negativeZeroRotationIsNotARotation() {
		assertFalse(AccessoryFit.isRotated(-0.0, -0.0, 0.0));
		assertTrue(AccessoryFit.isRotated(0, Math.toRadians(-57.5), 0));
	}

	@Test
	void flatFaceKeepsItsOffset() {
		float[] tail = {-2, -11.5F, -9, 2, -11.5F, 3};
		float[] lowerTail = {-2, -12.5F, -9, 2, -12.5F, 3};
		assertEquals(-12.5F, AccessoryFit.map(tail, lowerTail, 1, -11.5F), 1.0E-4F);
	}
}
