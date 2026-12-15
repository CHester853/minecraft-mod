package io.github.chester853.treefelling;

/** One player's sneak-tap charge. All times are server ticks. */
final class Charge {
	static final int TAPS = 5, GAP = 10, ARMED = 600;

	private int taps;
	private long lastPress;
	/** Tick the arm runs out; 0 = not armed. */
	private long armedUntil;
	/** True until the first tick, so a new player (respawn) clears a ring the client may still show. */
	private boolean fresh = true;

	/** One press of sneak. Returns true if the ring changed. */
	boolean press(long now, boolean holdingAxe) {
		if (armed(now)) return false;
		if (!holdingAxe) {
			boolean changed = taps != 0;
			taps = 0;
			return changed;
		}
		taps = taps > 0 && now - lastPress <= GAP ? taps + 1 : 1;
		lastPress = now;
		if (taps >= TAPS) {
			taps = 0;
			armedUntil = now + ARMED;
		}
		return true;
	}

	/** Drops a stale count and an expired arm. Returns true if anything changed. */
	boolean tick(long now) {
		boolean changed = fresh;
		fresh = false;
		if (taps > 0 && now - lastPress > GAP) {
			taps = 0;
			changed = true;
		}
		if (armedUntil != 0 && now >= armedUntil) {
			armedUntil = 0;
			changed = true;
		}
		return changed;
	}

	boolean armed(long now) {
		return armedUntil != 0 && now < armedUntil;
	}

	void consume() {
		armedUntil = 0;
	}

	int taps() {
		return taps;
	}

	int armedTicksLeft(long now) {
		return armed(now) ? (int) (armedUntil - now) : 0;
	}
}
