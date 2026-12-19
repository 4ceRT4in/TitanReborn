package net.shirojr.titanfabric.item.custom.misc;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.util.FirePlacementHelper;
import net.shirojr.titanfabric.util.SoulFireStateHelper;

public class FlintAndEmberItem extends FlintAndSteelItem {
    public FlintAndEmberItem(Properties settings) {
        super(settings.repairable(TagKey.create(Registries.ITEM, TitanFabric.getId("repair_materials/ember"))));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = world.getBlockState(pos);
        ItemStack stack = context.getItemInHand();

        if (CampfireBlock.canLight(state) || CandleBlock.canLight(state) || CandleCakeBlock.canLight(state)) {
            world.playSound(player, pos, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 1.0f, world.getRandom().nextFloat() * 0.4f + 0.8f);
            world.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), Block.UPDATE_ALL | Block.UPDATE_IMMEDIATE);
            world.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
            if (player != null) {
                stack.hurtAndBreak(1, player, context.getHand());
            }
            return world.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
        }

        BlockPos firePos = FirePlacementHelper.getPlacementPos(world, pos, context.getClickedFace());
        if (!BaseFireBlock.canBePlacedAt(world, firePos, Direction.UP)) {
            if (!FirePlacementHelper.prepareSoulFirePlacement(world, firePos)) return InteractionResult.FAIL;
        }

        world.playSound(player, firePos, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 1.0f, world.getRandom().nextFloat() * 0.4f + 0.8f);

        int placed = tryPlaceSoulFire(world, firePos, player);
        if (player != null && placed > 0) {
            stack.hurtAndBreak(placed, player, context.getHand());
        }

        if (player instanceof ServerPlayer && placed > 0) {
            CriteriaTriggers.PLACED_BLOCK.trigger((ServerPlayer) player, firePos, stack);
        }
        return world.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
    }

    private int tryPlaceSoulFire(Level world, BlockPos pos, Player player) {
        if (world.getBlockState(pos).isAir() && SoulFireStateHelper.canPlaceAt(world, pos)) {
            BlockState soul = SoulFireStateHelper.getStateForPosition(world, pos);
            world.setBlock(pos, soul, Block.UPDATE_ALL | Block.UPDATE_IMMEDIATE);
            world.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
            return 1;
        }
        return 0;
    }

}
