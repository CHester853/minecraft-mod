package io.github.chester853.warpcompass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WarpTest {
	@Test
	void unmarkedBlocksStart() {
		assertEquals(Warp.Start.UNMARKED, Warp.canStart(false, true));
		assertEquals(Warp.Start.UNMARKED, Warp.canStart(false, false));
	}

	@Test
	void otherDimensionBlocksStart() {
		assertEquals(Warp.Start.OTHER_DIMENSION, Warp.canStart(true, false));
		assertEquals(Warp.Start.OK, Warp.canStart(true, true));
	}

	@Test
	void projectileOrExplosionWithAttackerCancels() {
		assertTrue(Warp.cancels(true, 3f, false));
	}

	@Test
	void noAttackerNeverCancels() {
		assertFalse(Warp.cancels(false, 3f, false));
	}

	@Test
	void blockedOrZeroDamageDoesNotCancel() {
		assertFalse(Warp.cancels(true, 0f, false));
		assertFalse(Warp.cancels(true, 3f, true));
	}

	@Test
	void chimesOncePerSecond() {
		for (int t : new int[] {0, 20, 40, 60, 80}) assertTrue(Warp.chimeAt(t), "tick " + t);
		for (int t : new int[] {1, 19, 100}) assertFalse(Warp.chimeAt(t), "tick " + t);
	}

	@Test
	void chimePitchRises() {
		float[] expected = {0.9f, 1.1f, 1.3f, 1.5f, 1.7f};
		for (int s = 0; s < 5; s++) assertEquals(expected[s], Warp.chimePitch(s * 20), 1e-4);
	}

	@Test
	void landsOnTopOfShortFloors() {
		assertEquals(65.0, Warp.arrivalY(64, 1.0), 1e-9);
		assertEquals(64.5, Warp.arrivalY(64, 0.5), 1e-9); // bottom slab
		assertEquals(64.9375, Warp.arrivalY(64, 0.9375), 1e-9); // dirt path
	}

	@Test
	void tallFloorsNeedAThirdClearBlock() {
		assertEquals(2, Warp.headroomBlocks(1.0));
		assertEquals(2, Warp.headroomBlocks(0.5));
		assertEquals(2, Warp.headroomBlocks(0.9375));
		assertEquals(3, Warp.headroomBlocks(1.5)); // fence or wall
	}

	@Test
	void ringShrinksToFeet() {
		assertEquals(3.5, Warp.ringRadius(0), 1e-9);
		assertEquals(1.75, Warp.ringRadius(50), 1e-9);
		assertEquals(0, Warp.ringRadius(100), 1e-9);
		assertEquals(0, Warp.ringRadius(120), 1e-9);
	}
}
