package net.shirojr.titanfabric.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.SoulFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.shirojr.titanfabric.util.SoulFireStateHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoulFireBlock.class)
public abstract class SoulFireBlockMixin extends BaseFireBlock {

    public SoulFireBlockMixin(Properties settings, float damage) {
        super(settings, damage);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(
                FireBlock.AGE,
                FireBlock.NORTH,
                FireBlock.EAST,
                FireBlock.SOUTH,
                FireBlock.WEST,
                FireBlock.UP
        );
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return SoulFireStateHelper.getStateForPosition(context.getLevel(), context.getClickedPos());
    }

    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void canPlaceAt(BlockState state, LevelReader world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(SoulFireStateHelper.canPlaceAt(world, pos));
    }

    @Inject(method = "updateShape", at = @At("HEAD"), cancellable = true)
    private void titanfabric$updateDirectionalState(
            BlockState state,
            LevelReader world,
            ScheduledTickAccess ticks,
            BlockPos pos,
            net.minecraft.core.Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random,
            CallbackInfoReturnable<BlockState> cir
    ) {
        if (!SoulFireStateHelper.canPlaceAt(world, pos)) {
            cir.setReturnValue(Blocks.AIR.defaultBlockState());
            return;
        }

        BlockState updatedState = SoulFireStateHelper.getStateForPosition(world, pos);
        cir.setReturnValue(updatedState.setValue(FireBlock.AGE, state.getValue(FireBlock.AGE)));
    }
}
