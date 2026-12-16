package io.github.chester853.autoreplant;

import java.util.Map;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The five crops this mod replants, and the seed each one needs. */
public final class Crops {
	private static final Map<Block, Item> SEEDS = Map.of(
			Blocks.WHEAT, Items.WHEAT_SEEDS,
			Blocks.CARROTS, Items.CARROT,
			Blocks.POTATOES, Items.POTATO,
			Blocks.BEETROOTS, Items.BEETROOT_SEEDS,
			Blocks.NETHER_WART, Items.NETHER_WART);

	private Crops() {}

	/** Seed for one of the five crops, or {@code null} for any other block. */
	public static Item seed(BlockState state) {
		return SEEDS.get(state.getBlock());
	}

	public static boolean isGrown(BlockState state) {
		if (seed(state) == null) return false;
		if (state.getBlock() instanceof CropBlock crop) return crop.isMaxAge(state);
		return state.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE;
	}

	/** True when protection should stop this break: a young crop with protection on. */
	public static boolean blocksBreak(BlockState state, boolean protectOn) {
		return protectOn && seed(state) != null && !isGrown(state);
	}
}
