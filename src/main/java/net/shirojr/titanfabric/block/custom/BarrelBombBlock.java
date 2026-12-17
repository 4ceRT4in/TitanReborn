package net.shirojr.titanfabric.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.shirojr.titanfabric.entity.BarrelBombEntity;
import net.shirojr.titanfabric.init.TitanFabricGamerules;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.init.TitanFabricBlocks;

public class BarrelBombBlock extends Block {
    private final BarrelBombEntity.Type type;
    public BarrelBombBlock(Properties settings, BarrelBombEntity.Type type) { super(settings); this.type = type; }

    @Override public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(world, pos, state, placer, stack);
        if (!world.isClientSide() && placer instanceof Player player) {
            player.getCooldowns().addCooldown(TitanFabricBlocks.CITRIN_BARREL_BOMB.asItem().getDefaultInstance(), 5 * 20);
            player.getCooldowns().addCooldown(TitanFabricBlocks.EMBER_BARREL_BOMB.asItem().getDefaultInstance(), 5 * 20);
        }
        if (world instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(TitanFabricGamerules.SELF_IGNITING_BARREL_BOMBS)) prime(world, pos, placer);
    }

    @Override protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE) || stack.is(TitanFabricItems.FLINT_AND_EMBER)) {
            if (!world.isClientSide()) {
                prime(world, pos, player);
                if (!player.getAbilities().instabuild) {
                    if (stack.is(Items.FIRE_CHARGE)) stack.shrink(1);
                    else stack.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
                }
            }
            return world.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    private void prime(Level world, BlockPos pos, LivingEntity owner) {
        if (!(world.getBlockState(pos).getBlock() instanceof BarrelBombBlock)) return;
        BarrelBombEntity bomb = new BarrelBombEntity(world, pos.getX() + .5, pos.getY(), pos.getZ() + .5, owner, type);
        world.addFreshEntity(bomb);
        world.removeBlock(pos, false);
        world.playSound(null, pos, SoundEvents.CREEPER_PRIMED, SoundSource.BLOCKS, 1.0f, 1.0f);
    }
}
