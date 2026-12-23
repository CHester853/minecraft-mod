package io.github.chester853.warpcompass;

/** The warp's rules, kept free of Minecraft types so they can be unit tested. */
public final class Warp {
	public static final int HOLD_TICKS = 100;
	public static final int SHIMMER_TICK = 86;

	public enum Start { OK, UNMARKED, OTHER_DIMENSION }

	private Warp() {
	}

	public static Start canStart(boolean marked, boolean sameDimension) {
		if (!marked) return Start.UNMARKED;
		return sameDimension ? Start.OK : Start.OTHER_DIMENSION;
	}

	/** Only a real hit from a mob or player cancels; poison, fire, hunger and falls have no attacker. */
	public static boolean cancels(boolean hasAttacker, float damageTaken, boolean blocked) {
		return hasAttacker && damageTaken > 0 && !blocked;
	}

	public static boolean chimeAt(int ticksUsed) {
		return ticksUsed >= 0 && ticksUsed < HOLD_TICKS && ticksUsed % 20 == 0;
	}

	public static float chimePitch(int ticksUsed) {
		return 0.9f + 0.2f * (ticksUsed / 20);
	}

	/** Stand on the floor's real top, so slabs and paths don't drop you or bury your feet. */
	public static double arrivalY(int floorY, double floorTop) {
		return floorY + floorTop;
	}

	/** Blocks above the floor that a 1.8-tall player overlaps when standing on a floor this tall. */
	public static int headroomBlocks(double floorTop) {
		return (int) Math.ceil(floorTop + 1.8) - 1;
	}

	public static double ringRadius(int ticksUsed) {
		return Math.max(0, 3.5 * (1 - ticksUsed / 100.0));
	}
}
