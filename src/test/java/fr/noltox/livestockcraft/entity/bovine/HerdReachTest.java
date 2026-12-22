package fr.noltox.livestockcraft.entity.bovine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HerdReachTest {

	/** A mount moving east at a trot. */
	private static final double MOVE_X = 0.3;

	@Test
	void bovineAheadOfAMovingRiderIsPushed() {
		assertTrue(HerdReach.isPushed(3.0, 0.0, 1.0, MOVE_X, 0.0, HerdReach.PUSH_RADIUS));
		assertTrue(HerdReach.isPushed(9.5, 0.0, 0.0, MOVE_X, 0.0, HerdReach.PUSH_RADIUS));
	}

	@Test
	void bovineBesideTheRiderIsPushed() {
		assertTrue(HerdReach.isPushed(0.0, 0.0, 6.0, MOVE_X, 0.0, HerdReach.PUSH_RADIUS));
		// Level with the horse's hindquarters, still beside it.
		assertTrue(HerdReach.isPushed(-HerdReach.FLANK, 0.0, 2.0, MOVE_X, 0.0, HerdReach.PUSH_RADIUS));
	}

	@Test
	void bovineBehindTheRiderIsNotPushed() {
		assertFalse(HerdReach.isPushed(-3.0, 0.0, 1.0, MOVE_X, 0.0, HerdReach.PUSH_RADIUS));
	}

	@Test
	void bovineOutOfReachIsNotPushed() {
		assertFalse(HerdReach.isPushed(11.0, 0.0, 0.0, MOVE_X, 0.0, HerdReach.PUSH_RADIUS));
		assertTrue(HerdReach.isPushed(11.0, 0.0, 0.0, MOVE_X, 0.0, HerdReach.KEEP_RADIUS));
		assertFalse(HerdReach.isPushed(12.5, 0.0, 0.0, MOVE_X, 0.0, HerdReach.KEEP_RADIUS));
		assertFalse(HerdReach.isPushed(2.0, HerdReach.MAX_HEIGHT + 1.0, 0.0, MOVE_X, 0.0, HerdReach.PUSH_RADIUS));
	}

	@Test
	void reachIncludesExactDistanceAndHeightButRequiresMovementAboveTheThreshold() {
		assertTrue(HerdReach.isPushed(6.0, -HerdReach.MAX_HEIGHT, 8.0, MOVE_X, 0.0, HerdReach.PUSH_RADIUS));
		assertTrue(HerdReach.isPushed(0.0, HerdReach.MAX_HEIGHT, HerdReach.KEEP_RADIUS, 0.0, MOVE_X, HerdReach.KEEP_RADIUS));
		assertFalse(HerdReach.isPushed(2.0, 0.0, 0.0, HerdReach.MIN_SPEED, 0.0, HerdReach.PUSH_RADIUS));
	}

	@Test
	void standingRiderPushesNothing() {
		assertFalse(HerdReach.isPushed(2.0, 0.0, 0.0, 0.0, 0.0, HerdReach.PUSH_RADIUS));
	}
}
