package io.github.chester853.mapdistance;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.level.saveddata.maps.MapId;
import org.junit.jupiter.api.Test;

class TargetPayloadTest {
	private static final TargetPayload A = new TargetPayload(7, "Treasure", 100, 200);

	@Test
	void showsWhileTargetMapInMainHand() {
		assertTrue(A.heldIn(new MapId(7), null));
	}

	@Test
	void showsWhileTargetMapInOffhand() {
		assertTrue(A.heldIn(null, new MapId(7)));
	}

	@Test
	void hidesWhenSwitchedToAnotherMap() {
		assertFalse(A.heldIn(new MapId(8), null));
	}

	@Test
	void hidesWhenTargetMapLeftBothHands() {
		assertFalse(A.heldIn(null, new MapId(8)));
	}

	@Test
	void noneNeverShows() {
		assertFalse(TargetPayload.NONE.heldIn(new MapId(0), new MapId(0)));
	}
}
