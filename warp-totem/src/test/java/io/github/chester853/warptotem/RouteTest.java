package io.github.chester853.warptotem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class RouteTest {
	@Test
	void costRoundsToNearestThousand() {
		assertEquals(2, Route.drumsticks(2400));
		assertEquals(3, Route.drumsticks(2550));
		assertEquals(3, Route.drumsticks(2500));
		assertEquals(1, Route.drumsticks(1499));
	}

	@Test
	void costIsAtLeastOne() {
		assertEquals(1, Route.drumsticks(0));
		assertEquals(1, Route.drumsticks(100));
	}

	@Test
	void costCapsAtFive() {
		assertEquals(5, Route.drumsticks(4500));
		assertEquals(5, Route.drumsticks(9000));
	}

	@Test
	void foodCostIsDoubleDrumsticks() {
		assertEquals(6, Route.foodCost(2550));
	}

	@Test
	void exactFoodIsEnough() {
		assertTrue(Route.canAfford(false, 6, 6));
	}

	@Test
	void oneShortIsTooHungry() {
		assertFalse(Route.canAfford(false, 5, 6));
	}

	@Test
	void rideExtras() {
		assertEquals(0, Route.rideExtra(Route.RideKind.NONE));
		assertEquals(1, Route.rideExtra(Route.RideKind.VEHICLE));
		assertEquals(2, Route.rideExtra(Route.RideKind.ANIMAL));
	}

	@Test
	void horseAndTwoSheepAtFiveThousand() {
		assertEquals(9, Route.partyDrumsticks(5000, Route.RideKind.ANIMAL, 2));
	}

	@Test
	void boatOnly() {
		assertEquals(2, Route.partyDrumsticks(100, Route.RideKind.VEHICLE, 0));
	}

	@Test
	void noRideNoLeadsMatchesDistanceCost() {
		assertEquals(3, Route.partyDrumsticks(2550, Route.RideKind.NONE, 0));
	}

	@Test
	void extrasStackAboveCap() {
		assertEquals(11, Route.partyDrumsticks(9000, Route.RideKind.ANIMAL, 4));
		assertEquals(22, Route.partyFoodCost(9000, Route.RideKind.ANIMAL, 4));
		assertFalse(Route.canAfford(false, 20, Route.partyFoodCost(9000, Route.RideKind.ANIMAL, 4)));
	}

	@Test
	void rideIsNotAlsoALead() {
		// Documents the contract: the caller must leave the ride out of leashedCount.
		assertEquals(3, Route.partyDrumsticks(1000, Route.RideKind.ANIMAL, 0));
	}

	@Test
	void creativeIsFree() {
		assertTrue(Route.canAfford(true, 0, 10));
	}

	@Test
	void namesAreTrimmedAndCapped() {
		assertEquals("Home", Route.cleanName("  Home  "));
		assertEquals("", Route.cleanName("   "));
		assertEquals(32, Route.cleanName("x".repeat(40)).length());
	}

	@Test
	void cutNeverLeavesTrailingSpace() {
		String cleaned = Route.cleanName("x".repeat(31) + " " + "abc");
		assertEquals(31, cleaned.length());
		assertFalse(cleaned.endsWith(" "));
	}

	@Test
	void nameClashIgnoresCase() {
		assertTrue(Route.nameTaken("home", List.of("Home")));
		assertFalse(Route.nameTaken("Mine", List.of("Home")));
	}

	@Test
	void defaultNameSkipsTaken() {
		assertEquals("Warp Totem", Route.defaultName(List.of()));
		assertEquals("Warp Totem 2", Route.defaultName(List.of("warp totem")));
		assertEquals("Warp Totem 3", Route.defaultName(List.of("Warp Totem", "Warp Totem 2")));
	}

	@Test
	void firstSafeSideInOrder() {
		assertEquals(1, Route.firstSafeSide(new boolean[] {false, true, true, false}));
		assertEquals(-1, Route.firstSafeSide(new boolean[] {false, false, false, false}));
	}

	@Test
	void facesAwayFromTotem() {
		assertEquals(180f, Route.yawFacingAway(0), 1e-4);
		assertEquals(-90f, Route.yawFacingAway(1), 1e-4);
		assertEquals(0f, Route.yawFacingAway(2), 1e-4);
		assertEquals(90f, Route.yawFacingAway(3), 1e-4);
	}
}
