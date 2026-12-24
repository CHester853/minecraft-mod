package io.github.chester853.mapdistance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;

import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class TargetTest {
	@BeforeAll
	static void boot() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static MapDecorations.Entry entry(Holder<MapDecorationType> type, double x, double z) {
		return new MapDecorations.Entry(type, x, z, 180f);
	}

	@Test
	void picksTreasure() {
		var e = List.of(entry(MapDecorationTypes.RED_X, 100, 200));
		assertEquals(Optional.of(new Target("Treasure", 100, 200)), Target.pick(e, 0, 0));
	}

	@Test
	void picksCamp() {
		assertEquals("Camp", Target.pick(List.of(entry(MapDecorationTypes.ABANDONED_CAMP, 5, 5)), 0, 0).get().label());
	}

	@Test
	void ignoresOtherMarkers() {
		assertEquals(Optional.empty(), Target.pick(List.of(entry(MapDecorationTypes.OCEAN_MONUMENT, 5, 5),
				entry(MapDecorationTypes.WOODLAND_MANSION, 9, 9)), 0, 0));
	}

	@Test
	void picksNearest() {
		var e = List.of(entry(MapDecorationTypes.RED_X, 1000, 0), entry(MapDecorationTypes.ABANDONED_CAMP, 10, 0));
		assertEquals("Camp", Target.pick(e, 0, 0).get().label());
	}

	@Test
	void negativeCoordinates() {
		assertEquals(300, new Target("Treasure", -300, 0).blocks(0.5, 0.5));
	}

	@Test
	void text() {
		assertEquals("Treasure: 342 blocks", new Target("Treasure", 342, 0).text(0.5, 0.5));
		assertEquals("Camp: 1,208 blocks", new Target("Camp", 0, 1208).text(0.5, 0.5));
		assertEquals("Treasure: 1 block", new Target("Treasure", 1, 0).text(0.5, 0.5));
		assertEquals("Treasure: 0 blocks", new Target("Treasure", 0, 0).text(0.5, 0.5));
	}
}
