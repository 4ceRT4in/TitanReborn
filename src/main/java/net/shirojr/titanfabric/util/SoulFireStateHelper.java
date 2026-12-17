package net.shirojr.titanfabric.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.SoulFireBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Builds soul-fire states with the same directional properties as normal fire. */
public final class SoulFireStateHelper {
    private SoulFireStateHelper() {
    }

    public static boolean canPlaceAt(LevelReader world, BlockPos pos) {
        return SoulFireBlock.canSurviveOnBlock(world.getBlockState(pos.below()))
                || Blocks.FIRE.defaultBlockState().canSurvive(world, pos);
    }

    public static BlockState getStateForPosition(BlockGetter world, BlockPos pos) {
        BlockState soulFire = Blocks.SOUL_FIRE.defaultBlockState();
        BlockState normalFire = BaseFireBlock.getState(world, pos);
        if (!normalFire.is(Blocks.FIRE)) {
            return soulFire;
        }

        return soulFire
                .setValue(FireBlock.AGE, normalFire.getValue(FireBlock.AGE))
                .setValue(FireBlock.NORTH, normalFire.getValue(FireBlock.NORTH))
                .setValue(FireBlock.EAST, normalFire.getValue(FireBlock.EAST))
                .setValue(FireBlock.SOUTH, normalFire.getValue(FireBlock.SOUTH))
                .setValue(FireBlock.WEST, normalFire.getValue(FireBlock.WEST))
                .setValue(FireBlock.UP, normalFire.getValue(FireBlock.UP));
    }
}
