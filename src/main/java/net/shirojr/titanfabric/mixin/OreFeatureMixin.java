package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.shirojr.titanfabric.init.TitanFabricBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;


@Mixin(OreFeature.class)
public abstract class OreFeatureMixin {

    @Redirect(method = "doPlace", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;"
    ))
    private BlockState redirectSetBlockState(LevelChunkSection instance, int x, int y, int z, BlockState state, boolean lock, @Local(argsOnly = true) RandomSource random) {
        BlockState previousState = instance.setBlockState(x, y, z, state, lock);

        if (state.getBlock() == TitanFabricBlocks.DEEPSLATE_LEGEND_ORE) {
            if (Math.random() <= 0.25) { // reduced to 25% again
                int crystalCount = Mth.nextInt(random, 1, 3);

                for (int i = 0; i < crystalCount; i++) {
                    int range = 1;
                    int nx = Math.clamp(x + Mth.nextInt(random, -range, range), 0, 15);
                    int ny = Math.clamp(y + Mth.nextInt(random, -range, range), 0, 15);
                    int nz = Math.clamp(z + Mth.nextInt(random, -range, range), 0, 15);

                    if (isValidCrystalPlacement(instance, nx, ny, nz)) {
                        Direction facing = getCrystalFacing(instance, nx, ny, nz);
                        BlockState crystalState = TitanFabricBlocks.LEGEND_CRYSTAL.defaultBlockState().setValue(BlockStateProperties.FACING, facing);
                        instance.setBlockState(nx, ny, nz, crystalState, lock);
                    }
                }
            }
        }
        return previousState;
    }

    @Unique
    private boolean isValidChunkCoordinate(int x, int y, int z) {
        return x >= 0 && x < 16 && y >= 0 && y < 16 && z >= 0 && z < 16;
    }

    @Unique
    private boolean isValidCrystalPlacement(LevelChunkSection instance, int x, int y, int z) {
        if (!isValidChunkCoordinate(x, y, z) || !instance.getBlockState(x, y, z).isAir()) return false;
        for (Direction direction : Direction.values()) {
            int nx = x + direction.getStepX();
            int ny = y + direction.getStepY();
            int nz = z + direction.getStepZ();
            if (isValidChunkCoordinate(nx, ny, nz)) {
                BlockState adjacentState = instance.getBlockState(nx, ny, nz);
                if (adjacentState.getBlock() == net.minecraft.world.level.block.Blocks.DEEPSLATE ||
                        adjacentState.getBlock() == TitanFabricBlocks.DEEPSLATE_LEGEND_ORE) {
                    return true;
                }
            }
        }
        return false;
    }

    @Unique
    private Direction getCrystalFacing(LevelChunkSection instance, int x, int y, int z) {
        for (Direction direction : Direction.values()) {
            int nx = x + direction.getStepX();
            int ny = y + direction.getStepY();
            int nz = z + direction.getStepZ();
            if (isValidChunkCoordinate(nx, ny, nz)) {
                BlockState adjacentState = instance.getBlockState(nx, ny, nz);
                if (adjacentState.getBlock() == net.minecraft.world.level.block.Blocks.DEEPSLATE ||
                        adjacentState.getBlock() == TitanFabricBlocks.DEEPSLATE_LEGEND_ORE) {
                    return direction.getOpposite();
                }
            }
        }
        return Direction.UP;
    }
}
