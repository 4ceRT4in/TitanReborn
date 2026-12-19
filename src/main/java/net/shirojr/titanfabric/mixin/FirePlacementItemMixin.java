package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.util.FirePlacementHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({FlintAndSteelItem.class, FireChargeItem.class})
public abstract class FirePlacementItemMixin {
    @WrapOperation(
            method = "useOn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/core/BlockPos;relative(Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;"
            )
    )
    private BlockPos titanfabric$targetReplaceablePlant(
            BlockPos clickedPos,
            Direction side,
            Operation<BlockPos> original,
            UseOnContext context
    ) {
        return FirePlacementHelper.getPlacementPos(context.getLevel(), clickedPos, side);
    }

    @WrapOperation(
            method = "useOn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/BaseFireBlock;canBePlacedAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"
            )
    )
    private boolean titanfabric$useBucketPlacementBehavior(
            Level world,
            BlockPos pos,
            Direction direction,
            Operation<Boolean> original
    ) {
        return original.call(world, pos, direction)
                || FirePlacementHelper.prepareNormalFirePlacement(world, pos);
    }
}
