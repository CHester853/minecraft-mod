package io.github.chester853.deathwaypoint;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class GuideTest {
	@BeforeAll
	static void boot() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void netherToOverworldTimesEight() {
		assertEquals(Optional.of(new BlockPos(312, 70, -88)),
				Guide.portalSpot(Level.NETHER, new BlockPos(39, 70, -11), Level.OVERWORLD));
	}

	@Test
	void overworldToNetherFloorsNegatives() {
		assertEquals(Optional.of(new BlockPos(39, 64, -1)),
				Guide.portalSpot(Level.OVERWORLD, new BlockPos(312, 64, -1), Level.NETHER));
	}

	@Test
	void sameDimensionHasNoPortalSpot() {
		assertEquals(Optional.empty(), Guide.portalSpot(Level.NETHER, BlockPos.ZERO, Level.NETHER));
	}

	@Test
	void endHasNoPortalSpot() {
		assertEquals(Optional.empty(), Guide.portalSpot(Level.END, BlockPos.ZERO, Level.OVERWORLD));
		assertEquals(Optional.empty(), Guide.portalSpot(Level.OVERWORLD, BlockPos.ZERO, Level.END));
	}

	@Test
	void arrowAheadAndSides() {
		assertEquals("↑", Guide.arrow(0, 0, 0, 0, 10));
		assertEquals("→", Guide.arrow(0, 0, 0, -10, 0));
		assertEquals("←", Guide.arrow(0, 0, 0, 10, 0));
		assertEquals("↓", Guide.arrow(0, 0, 0, 0, -10));
		assertEquals("↗", Guide.arrow(0, 0, 0, -10, 10));
	}

	@Test
	void arrowFollowsYaw() {
		assertEquals("↑", Guide.arrow(0, 0, 90, -10, 0));
		assertEquals("↑", Guide.arrow(0, 0, 90 + 360, -10, 0));
	}

	@Test
	void distanceHasSeparator() {
		assertEquals("1,840 m", Guide.distance(0, 0, 1840, 0));
		assertEquals("5 m", Guide.distance(0, 0, 3, 4));
	}

	@Test
	void clockRoundsUp() {
		assertEquals("4:12", Guide.clock(5040));
		assertEquals("0:01", Guide.clock(1));
		assertEquals("0:00", Guide.clock(0));
	}

	@Test
	void dimensionNames() {
		assertEquals("Overworld", Guide.dimensionName(Level.OVERWORLD));
		assertEquals("Nether", Guide.dimensionName(Level.NETHER));
		assertEquals("End", Guide.dimensionName(Level.END));
	}
}
