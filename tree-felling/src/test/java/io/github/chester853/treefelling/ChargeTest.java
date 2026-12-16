package io.github.chester853.treefelling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ChargeTest {
	/** Five axe presses 10 ticks apart, ending at tick 40. */
	private static Charge armedAt40() {
		Charge c = new Charge();
		for (long t = 0; t <= 40; t += 10) c.press(t, true);
		return c;
	}

	@Test
	void fivePressesWithinGapArm() {
		Charge c = armedAt40();
		assertTrue(c.armed(40));
		assertEquals(600, c.armedTicksLeft(40));
		assertEquals(0, c.taps());
	}

	@Test
	void slowPressRestartsCount() {
		Charge c = new Charge();
		c.press(0, true);
		c.press(10, true);
		c.press(21, true);
		assertEquals(1, c.taps());
	}

	@Test
	void pressWithoutAxeResets() {
		Charge c = new Charge();
		c.press(0, true);
		c.press(5, true);
		c.press(10, true);
		c.press(15, false);
		assertEquals(0, c.taps());
		for (long t = 20; t <= 60; t += 10) c.press(t, true);
		assertTrue(c.armed(60));
	}

	@Test
	void fiveTapsWhileArmedResetWindow() {
		Charge c = armedAt40();
		for (long t = 100; t <= 130; t += 10) assertTrue(c.press(t, true));
		assertEquals(4, c.taps());
		assertEquals(510, c.armedTicksLeft(130));
		c.press(140, true);
		assertEquals(600, c.armedTicksLeft(140));
		assertEquals(0, c.taps());
	}

	@Test
	void pressWithoutAxeWhileArmedKeepsWindow() {
		Charge c = armedAt40();
		c.press(100, true);
		c.press(105, false);
		assertEquals(0, c.taps());
		assertTrue(c.armed(105));
	}

	@Test
	void expiresAfterThirtySeconds() {
		Charge c = armedAt40();
		assertTrue(c.armed(639));
		assertFalse(c.armed(640));
		assertTrue(c.tick(640));
		assertFalse(c.tick(641));
	}

	@Test
	void staleCountClearsOnTick() {
		Charge c = new Charge();
		c.press(0, true);
		c.tick(0); // the server ticks right after each press
		assertFalse(c.tick(10));
		assertTrue(c.tick(11));
		assertEquals(0, c.taps());
	}

	/** A respawned player gets a new Charge; its first tick must report so the client's stale ring is cleared. */
	@Test
	void freshChargeReportsOnFirstTick() {
		Charge c = new Charge();
		assertTrue(c.tick(1000));
		assertFalse(c.tick(1001));
	}
}
