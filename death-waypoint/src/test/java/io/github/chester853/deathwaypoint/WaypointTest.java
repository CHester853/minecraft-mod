package io.github.chester853.deathwaypoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class WaypointTest {
	private static final UUID A = new UUID(0, 1), B = new UUID(0, 2), C = new UUID(0, 3);

	@BeforeAll
	static void boot() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static Waypoint ab() {
		return new Waypoint(Level.NETHER, new BlockPos(39, 70, -11), List.of(A, B));
	}

	@Test
	void timerIsSmallestKnown() {
		Waypoint w = ab();
		w.update(A, 3000, true);
		w.update(B, 1200, true);
		assertEquals(1200, w.ticksLeft());
		assertFalse(w.paused());
	}

	@Test
	void pausedWhenSmallestItemUnloaded() {
		Waypoint w = ab();
		w.update(A, 3000, true);
		w.update(B, 1200, false);
		assertEquals(1200, w.ticksLeft());
		assertTrue(w.paused());
	}

	@Test
	void countsWhenUnloadedItemIsNotSmallest() {
		Waypoint w = ab();
		w.update(A, 1200, true);
		w.update(B, 3000, false);
		assertFalse(w.paused());
	}

	@Test
	void markUnloadedKeepsTimeAndPauses() {
		Waypoint w = ab();
		w.update(A, 1200, true);
		w.markUnloaded(A);
		assertEquals(1200, w.ticksLeft());
		assertTrue(w.paused());
	}

	@Test
	void unknownTimerIsMinusOne() {
		assertEquals(-1, ab().ticksLeft());
	}

	@Test
	void updateForUnknownItemIsIgnored() {
		Waypoint w = ab();
		w.update(C, 10, true);
		assertEquals(-1, w.ticksLeft());
		assertEquals(Set.of(A, B), w.items());
	}

	@Test
	void allPickedUpIsRecovered() {
		Waypoint w = ab();
		w.pickedUp(A);
		assertEquals(Waypoint.Outcome.ACTIVE, w.outcome());
		w.pickedUp(B);
		assertEquals(Waypoint.Outcome.RECOVERED, w.outcome());
	}

	@Test
	void anyLostIsLost() {
		Waypoint w = ab();
		w.pickedUp(A);
		w.lost(B);
		assertEquals(Waypoint.Outcome.LOST, w.outcome());
	}

	@Test
	void mergeKeepsSurvivorAndCountsNothingLost() {
		Waypoint w = ab();
		w.merged(A, B);
		assertEquals(Set.of(B), w.items());
		w.pickedUp(B);
		assertEquals(Waypoint.Outcome.RECOVERED, w.outcome());
	}

	@Test
	void mergeIntoUntrackedEntityTracksIt() {
		Waypoint w = ab();
		w.merged(A, C);
		assertEquals(Set.of(B, C), w.items());
	}

	@Test
	void codecRoundTrip() {
		Waypoint w = ab();
		w.update(A, 3000, true);
		w.update(B, 1200, false);
		w.lost(A);
		Tag tag = Waypoint.CODEC.encodeStart(NbtOps.INSTANCE, w).getOrThrow();
		Waypoint r = Waypoint.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
		assertEquals(Level.NETHER, r.dimension());
		assertEquals(new BlockPos(39, 70, -11), r.pos());
		assertEquals(Set.of(B), r.items());
		assertEquals(1200, r.ticksLeft());
		assertTrue(r.paused());
		r.pickedUp(B);
		assertEquals(Waypoint.Outcome.LOST, r.outcome());
	}
}
