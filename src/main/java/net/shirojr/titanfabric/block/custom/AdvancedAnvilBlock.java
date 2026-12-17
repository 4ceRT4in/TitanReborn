package net.shirojr.titanfabric.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.shirojr.titanfabric.block.stats.TitanFabricStats;
import org.jetbrains.annotations.Nullable;

public class AdvancedAnvilBlock extends FallingBlock {
    public static final MapCodec<AdvancedAnvilBlock> CODEC = simpleCodec(AdvancedAnvilBlock::new);
    private static final Component TITLE = Component.translatable("block.titanfabric.netherite_anvil");
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public AdvancedAnvilBlock(Properties settings) {
        super(settings);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        return CODEC;
    }


    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getClockWise());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public DamageSource getFallDamageSource(Entity attacker) {
        return attacker.damageSources().anvil(attacker);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (world.isClientSide) return InteractionResult.SUCCESS;
        player.openMenu(state.getMenuProvider(world, pos));
        player.awardStat(TitanFabricStats.USED_ADVANCED_ANVIL);
        return InteractionResult.CONSUME;
    }

    @Override
    @Nullable
    public MenuProvider getMenuProvider(BlockState state, Level world, BlockPos pos) {
        return new SimpleMenuProvider((syncId, inventory, player) ->
                new AnvilMenu(syncId, inventory, ContainerLevelAccess.create(world, pos)), TITLE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case EAST -> Shapes.or(AdvancedAnvilBlock.SHAPE_E, AdvancedAnvilBlock.SHAPE_BASE);
            case SOUTH -> Shapes.or(AdvancedAnvilBlock.SHAPE_S, AdvancedAnvilBlock.SHAPE_BASE);
            case WEST -> Shapes.or(AdvancedAnvilBlock.SHAPE_W, AdvancedAnvilBlock.SHAPE_BASE);
            default -> Shapes.or(AdvancedAnvilBlock.SHAPE_N, AdvancedAnvilBlock.SHAPE_BASE);
        };
    }

    @Override
    public void onLand(Level world, BlockPos pos, BlockState fallingBlockState, BlockState currentStateInPos, FallingBlockEntity fallingBlockEntity) {
        super.onLand(world, pos, fallingBlockState, currentStateInPos, fallingBlockEntity);
        if (world instanceof ServerLevel serverWorld) {
            serverWorld.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 3f, 0.65f);
        }
    }

    @Override
    public void onBrokenAfterFall(Level world, BlockPos pos, FallingBlockEntity fallingBlockEntity) {
        super.onBrokenAfterFall(world, pos, fallingBlockEntity);
        if (world instanceof ServerLevel serverWorld) {
            serverWorld.playSound(null, pos, SoundEvents.ANVIL_DESTROY, SoundSource.BLOCKS, 3f, 1.2f);
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    private static final VoxelShape SHAPE_BASE = Block.box(2, 0, 2, 14, 10, 14);
    private static final VoxelShape SHAPE_N = Block.box(2, 10, 0, 14, 14, 16);
    private static final VoxelShape SHAPE_E = Block.box(0, 10, 2, 16, 14, 14);
    private static final VoxelShape SHAPE_S = Block.box(2, 10, 0, 14, 14, 16);
    private static final VoxelShape SHAPE_W = Block.box(0, 10, 2, 16, 14, 14);
}
