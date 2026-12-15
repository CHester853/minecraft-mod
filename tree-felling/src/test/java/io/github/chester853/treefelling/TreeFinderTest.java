package io.github.chester853.treefelling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import org.junit.jupiter.api.Test;

class TreeFinderTest {
	private static final BlockPos START = BlockPos.ZERO;

	private static List<BlockPos> find(Set<BlockPos> logs, Set<BlockPos> leaves) {
		return TreeFinder.find(START, logs::contains, leaves::contains);
	}

	private static Set<BlockPos> column(int x, int z, int fromY, int toY) {
		Set<BlockPos> s = new HashSet<>();
		for (int y = fromY; y <= toY; y++) s.add(new BlockPos(x, y, z));
		return s;
	}

	private static int chebyshev(BlockPos p) {
		return Math.max(Math.abs(p.getX()), Math.max(Math.abs(p.getY()), Math.abs(p.getZ())));
	}

	@Test
	void straightTrunk() {
		List<BlockPos> r = find(column(0, 0, 0, 5), Set.of(new BlockPos(1, 5, 0)));
		assertEquals(5, r.size());
		assertEquals(new BlockPos(0, 1, 0), r.get(0));
	}

	@Test
	void diagonalBranchIncluded() {
		Set<BlockPos> logs = column(0, 0, 0, 3);
		logs.add(new BlockPos(1, 4, 1));
		List<BlockPos> r = find(logs, Set.of(new BlockPos(2, 4, 1)));
		assertTrue(r.contains(new BlockPos(1, 4, 1)));
	}

	@Test
	void noNaturalLeafIsNotATree() {
		Set<BlockPos> wall = new HashSet<>();
		for (int x = 0; x < 3; x++) for (int y = 0; y < 3; y++) wall.add(new BlockPos(x, y, 0));
		assertTrue(find(wall, Set.of()).isEmpty());
	}

	@Test
	void capIsInclusive() {
		assertEquals(255, find(column(0, 0, 0, 255), Set.of(new BlockPos(0, 256, 0))).size());
		assertTrue(find(column(0, 0, 0, 256), Set.of(new BlockPos(0, 257, 0))).isEmpty());
	}

	@Test
	void nearestFirst() {
		Set<BlockPos> logs = column(0, 0, 0, 4);
		for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) logs.add(new BlockPos(dx, 5, dz));
		logs.add(new BlockPos(2, 6, 0));
		List<BlockPos> r = find(logs, Set.of(new BlockPos(2, 7, 0)));
		assertEquals(logs.size() - 1, r.size());
		for (int i = 1; i < r.size(); i++) assertTrue(chebyshev(r.get(i - 1)) <= chebyshev(r.get(i)), r.toString());
	}

	@Test
	void treesSharingLeavesStaySeparate() {
		Set<BlockPos> logs = column(0, 0, 0, 4);
		logs.addAll(column(3, 0, 0, 4));
		Set<BlockPos> leaves = new HashSet<>();
		for (int x = -1; x <= 4; x++) for (int y = 4; y <= 5; y++) {
			BlockPos p = new BlockPos(x, y, 0);
			if (!logs.contains(p)) leaves.add(p);
		}
		List<BlockPos> r = find(logs, leaves);
		assertEquals(4, r.size());
		assertTrue(r.stream().allMatch(p -> p.getX() == 0));
	}

	@Test
	void naturalLeafStates() {
		boot();
		assertTrue(TreeFinder.isNaturalLeaf(Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, false)));
		assertFalse(TreeFinder.isNaturalLeaf(Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true)));
		assertTrue(TreeFinder.isNaturalLeaf(Blocks.NETHER_WART_BLOCK.defaultBlockState()));
		assertTrue(TreeFinder.isNaturalLeaf(Blocks.WARPED_WART_BLOCK.defaultBlockState()));
		assertTrue(TreeFinder.isNaturalLeaf(Blocks.SHROOMLIGHT.defaultBlockState()));
		assertFalse(TreeFinder.isNaturalLeaf(Blocks.OAK_LOG.defaultBlockState()));
	}

	private static boolean booted;

	private static void boot() {
		if (booted) return;
		booted = true;
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}
}
