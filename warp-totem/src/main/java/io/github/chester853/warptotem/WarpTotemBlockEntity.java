package io.github.chester853.warptotem;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Lives on the lower half only. */
public class WarpTotemBlockEntity extends BlockEntity {
	public WarpTotemBlockEntity(BlockPos pos, BlockState state) {
		super(WarpTotemMod.BLOCK_ENTITY, pos, state);
	}
}
