package io.github.chester853.treefelling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Finds the rest of a tree from the log the player broke. */
final class TreeFinder {
	static final int CAP = 256;

	private TreeFinder() {
	}

	/**
	 * Logs connected to {@code start} (26 neighbours), excluding {@code start}, nearest first.
	 * Empty if no log touches a natural leaf (a building) or the group has more than {@link #CAP} logs.
	 */
	static List<BlockPos> find(BlockPos start, Predicate<BlockPos> isLog, Predicate<BlockPos> isNaturalLeaf) {
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		List<BlockPos> logs = new ArrayList<>();
		boolean leaf = false;
		start = start.immutable();
		seen.add(start);
		queue.add(start);
		while (!queue.isEmpty()) {
			BlockPos log = queue.poll();
			if (seen.size() > CAP) return List.of();
			for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dy == 0 && dz == 0) continue;
				BlockPos n = log.offset(dx, dy, dz);
				if (seen.contains(n)) continue;
				if (isLog.test(n)) {
					seen.add(n);
					queue.add(n);
					logs.add(n);
					if (seen.size() > CAP) return List.of();
				} else if (!leaf && isNaturalLeaf.test(n)) {
					leaf = true;
				}
			}
		}
		return leaf ? logs : List.of();
	}

	static boolean isLog(BlockState s) {
		return s.is(BlockTags.LOGS);
	}

	/** Player-placed leaves are persistent; nether "leaves" have no such marker, so they always count. */
	static boolean isNaturalLeaf(BlockState s) {
		// Class check, not BlockTags.LEAVES: same blocks, and it works without loaded tags (unit tests).
		if (s.getBlock() instanceof LeavesBlock) return !s.getValue(LeavesBlock.PERSISTENT);
		return s.is(Blocks.NETHER_WART_BLOCK) || s.is(Blocks.WARPED_WART_BLOCK) || s.is(Blocks.SHROOMLIGHT);
	}
}
