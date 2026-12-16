package io.github.chester853.autoreplant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BeetrootBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CropsTest {
	@BeforeAll
	static void boot() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static BlockState wheat(int age) {
		return Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, age);
	}

	@Test
	void seedOfEachCrop() {
		assertEquals(Items.WHEAT_SEEDS, Crops.seed(Blocks.WHEAT.defaultBlockState()));
		assertEquals(Items.CARROT, Crops.seed(Blocks.CARROTS.defaultBlockState()));
		assertEquals(Items.POTATO, Crops.seed(Blocks.POTATOES.defaultBlockState()));
		assertEquals(Items.BEETROOT_SEEDS, Crops.seed(Blocks.BEETROOTS.defaultBlockState()));
		assertEquals(Items.NETHER_WART, Crops.seed(Blocks.NETHER_WART.defaultBlockState()));
	}

	@Test
	void otherBlocksHaveNoSeed() {
		assertNull(Crops.seed(Blocks.TORCHFLOWER_CROP.defaultBlockState()));
		assertNull(Crops.seed(Blocks.PITCHER_CROP.defaultBlockState()));
		assertNull(Crops.seed(Blocks.PUMPKIN.defaultBlockState()));
		assertNull(Crops.seed(Blocks.STONE.defaultBlockState()));
	}

	@Test
	void grownOnlyAtMaxAge() {
		assertTrue(Crops.isGrown(wheat(7)));
		assertFalse(Crops.isGrown(wheat(6)));
		assertFalse(Crops.isGrown(wheat(0)));
		assertTrue(Crops.isGrown(Blocks.BEETROOTS.defaultBlockState().setValue(BeetrootBlock.AGE, 3)));
		assertFalse(Crops.isGrown(Blocks.BEETROOTS.defaultBlockState().setValue(BeetrootBlock.AGE, 2)));
		assertTrue(Crops.isGrown(Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, 3)));
		assertFalse(Crops.isGrown(Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, 2)));
		assertFalse(Crops.isGrown(Blocks.STONE.defaultBlockState()));
	}

	@Test
	void protectionBlocksOnlyYoungCrops() {
		assertTrue(Crops.blocksBreak(wheat(3), true));
		assertFalse(Crops.blocksBreak(wheat(3), false));
		assertFalse(Crops.blocksBreak(wheat(7), true));
		assertFalse(Crops.blocksBreak(Blocks.STONE.defaultBlockState(), true));
	}
}
