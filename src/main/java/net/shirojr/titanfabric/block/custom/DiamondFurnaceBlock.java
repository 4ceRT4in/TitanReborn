package net.shirojr.titanfabric.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.shirojr.titanfabric.block.entity.DiamondFurnaceBlockEntity;
import net.shirojr.titanfabric.init.TitanFabricBlockEntities;
import org.jetbrains.annotations.Nullable;

public class DiamondFurnaceBlock extends AbstractFurnaceBlock {
    public static final MapCodec<DiamondFurnaceBlock> CODEC = simpleCodec(DiamondFurnaceBlock::new);

    public DiamondFurnaceBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends AbstractFurnaceBlock> codec() {
        return CODEC;
    }

    @Override
    protected void openContainer(Level world, BlockPos pos, Player player) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (!(blockEntity instanceof DiamondFurnaceBlockEntity)) return;

        MenuProvider screenHandlerFactory = world.getBlockState(pos).getMenuProvider(world, pos);
        player.openMenu(screenHandlerFactory);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, TitanFabricBlockEntities.DIAMOND_FURNACE, AbstractFurnaceBlockEntity::serverTick);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DiamondFurnaceBlockEntity(pos, state);
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (!state.getValue(LIT)) return;

        double xOrigin = (double) pos.getX() + 0.5;
        double yOrigin = pos.getY();
        double zOrigin = (double) pos.getZ() + 0.5;
        if (random.nextDouble() < 0.1) {
            world.playLocalSound(xOrigin, yOrigin, zOrigin, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS,
                    1.0f, 1.0f, false);
        }
        Direction direction = state.getValue(FACING);
        Direction.Axis axis = direction.getAxis();
        double g = 0.52;
        double h = random.nextDouble() * 0.6 - 0.3;
        double i = axis == Direction.Axis.X ? (double) direction.getStepX() * g : h;
        double j = random.nextDouble() * 6.0 / 16.0;
        double k = axis == Direction.Axis.Z ? (double) direction.getStepZ() * g : h;
        world.addParticle(ParticleTypes.SMOKE, xOrigin + i, yOrigin + j, zOrigin + k, 0.0, 0.0, 0.0);
        world.addParticle(ParticleTypes.FLAME, xOrigin + i, yOrigin + j, zOrigin + k, 0.0, 0.0, 0.0);
    }
}
