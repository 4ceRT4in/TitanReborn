package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.shirojr.titanfabric.access.EntityAccessor;
import net.shirojr.titanfabric.util.items.ArmorHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BaseFireBlock.class)
public abstract class AbstractFireBlockMixin extends Block {

    public AbstractFireBlockMixin(Properties settings) {
        super(settings);
    }

    @Inject(method = "onEntityCollision", at = @At("HEAD"))
    private void onEntityCollisionMixin(BlockState state, Level world, BlockPos pos, Entity entity, CallbackInfo ci) {
        boolean soulFire = state.is(Blocks.SOUL_FIRE);
        boolean fire = state.is(Blocks.FIRE);

        // Predict the visual state on the client immediately. The server writes the
        // same tracked value and remains authoritative for subsequent synchronization.
        if (soulFire) {
            ((EntityAccessor) entity).titanfabric$setSoulBurning(true);
        } else if (fire) {
            ((EntityAccessor) entity).titanfabric$setSoulBurning(false);
        }
    }

    @WrapOperation(
            method = "onEntityCollision",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setFireTicks(I)V")
    )
    private void titanfabric$setSoulFireTicks(
            Entity instance,
            int fireTicks,
            Operation<Void> original,
            BlockState state,
            Level world,
            BlockPos pos,
            Entity entity
    ) {
        if (state.is(Blocks.SOUL_FIRE)) {
            if (entity instanceof Player player && player.getAbilities().instabuild) {
                original.call(instance, 1);
                return;
            }
            if (fireTicks > 0) {
                fireTicks = Math.max(fireTicks, titanfabric$getSoulFireBaseTicks(entity));
            }
        }
        original.call(instance, fireTicks);
    }

    @WrapOperation(
            method = "onEntityCollision",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setOnFireFor(F)V")
    )
    private void titanfabric$skipVanillaSoulFireOnFireFor(
            Entity instance,
            float seconds,
            Operation<Void> original,
            BlockState state,
            Level world,
            BlockPos pos,
            Entity entity
    ) {
        if (state.is(Blocks.SOUL_FIRE)) {
            original.call(instance, titanfabric$getSoulFireBaseTicks(entity) / 20.0F);
            return;
        }
        original.call(instance, seconds);
    }

    @Unique
    private int titanfabric$getSoulFireBaseTicks(Entity entity) {
        int baseTicks = 320;
        if (!(entity instanceof LivingEntity livingEntity)) {
            return baseTicks;
        }

        int emberArmorCount = ArmorHelper.getEmberArmorCount(livingEntity);
        if (emberArmorCount <= 0) {
            return baseTicks;
        }

        float durationMultiplier = Math.max(0.0f, 1.0f - (0.25f * emberArmorCount));
        return Math.max(0, Math.round(baseTicks * durationMultiplier));
    }

}
