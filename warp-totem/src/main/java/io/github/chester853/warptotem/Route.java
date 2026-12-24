package io.github.chester853.warptotem;

import java.util.Collection;

/** The warp totem's rules, kept free of Minecraft types so they can be unit tested. */
public final class Route {
	public static final int MAX_NAME = 32;
	public static final double USE_RANGE = 6.0;
	private static final String DEFAULT_NAME = "Warp Totem";

	private Route() {
	}

	/** Cost in drumsticks: distance in blocks / 1000, rounded half up, between 1 and 5. */
	public static int drumsticks(double distance) {
		return Math.clamp((long) Math.floor(distance / 1000 + 0.5), 1, 5);
	}

	public static int foodCost(double distance) {
		return drumsticks(distance) * 2;
	}

	public static boolean canAfford(boolean freeWarp, int foodLevel, int foodCost) {
		return freeWarp || foodLevel >= foodCost;
	}

	public enum RideKind { NONE, VEHICLE, ANIMAL }

	public static int rideExtra(RideKind kind) {
		return switch (kind) {
			case NONE -> 0;
			case VEHICLE -> 1;
			case ANIMAL -> 2;
		};
	}

	/** Drumsticks above the cap: ride extra plus one per leashed animal (caller excludes the ride from leashedCount). */
	public static int partyDrumsticks(double distance, RideKind ride, int leashedCount) {
		return drumsticks(distance) + rideExtra(ride) + leashedCount;
	}

	public static int partyFoodCost(double distance, RideKind ride, int leashedCount) {
		return partyDrumsticks(distance, ride, leashedCount) * 2;
	}

	/** Trimmed and cut to MAX_NAME characters; empty when blank. */
	public static String cleanName(String raw) {
		String trimmed = raw.trim();
		// Trim again: the cut can land right after a space.
		return trimmed.length() > MAX_NAME ? trimmed.substring(0, MAX_NAME).trim() : trimmed;
	}

	public static boolean nameTaken(String name, Collection<String> existing) {
		return existing.stream().anyMatch(other -> other.equalsIgnoreCase(name));
	}

	/** "Warp Totem", then "Warp Totem 2", "Warp Totem 3", ... taking the first free one. */
	public static String defaultName(Collection<String> existing) {
		if (!nameTaken(DEFAULT_NAME, existing)) return DEFAULT_NAME;
		for (int n = 2; ; n++) {
			String candidate = DEFAULT_NAME + " " + n;
			if (!nameTaken(candidate, existing)) return candidate;
		}
	}

	/** Index of the first safe side in north, east, south, west order, or -1. */
	public static int firstSafeSide(boolean[] safeNorthEastSouthWest) {
		for (int i = 0; i < safeNorthEastSouthWest.length; i++) {
			if (safeNorthEastSouthWest[i]) return i;
		}
		return -1;
	}

	/** Yaw that faces away from the totem: north 180, east -90, south 0, west 90. */
	public static float yawFacingAway(int side) {
		return switch (side) {
			case 0 -> 180f;
			case 1 -> -90f;
			case 2 -> 0f;
			case 3 -> 90f;
			default -> throw new IllegalArgumentException("side " + side);
		};
	}
}
