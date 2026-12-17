package net.shirojr.titanfabric.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Lets ignition items replace the small plants that water and lava buckets can displace. */
public final class FirePlacementHelper {
    private FirePlacementHelper() {
    }

    public static BlockPos getPlacementPos(Level world, BlockPos clickedPos, Direction side) {
        return isIgnitionReplaceable(world.getBlockState(clickedPos))
                ? clickedPos
                : clickedPos.relative(side);
    }

    public static boolean prepareNormalFirePlacement(Level world, BlockPos pos) {
        return preparePlacement(world, pos, BaseFireBlock.getState(world, pos).canSurvive(world, pos));
    }

    public static boolean prepareSoulFirePlacement(Level world, BlockPos pos) {
        return preparePlacement(world, pos, SoulFireStateHelper.canPlaceAt(world, pos));
    }

    private static boolean preparePlacement(Level world, BlockPos pos, boolean canPlaceFire) {
        BlockState state = world.getBlockState(pos);
        if (state.isAir()) {
            return canPlaceFire;
        }
        if (!canPlaceFire || !isIgnitionReplaceable(state)) {
            return false;
        }

        if (world.isClientSide()) {
            return world.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_IMMEDIATE);
        }
        return world.destroyBlock(pos, true);
    }

    public static boolean isIgnitionReplaceable(BlockState state) {
        return state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.DEAD_BUSH)
                || state.is(Blocks.SNOW);
    }
}
