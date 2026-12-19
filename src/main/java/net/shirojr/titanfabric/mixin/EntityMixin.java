package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.shirojr.titanfabric.access.EntityAccessor;
import net.shirojr.titanfabric.util.items.ArmorHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin implements EntityAccessor {

    @Unique
    private static final EntityDataAccessor<Boolean> TITANFABRIC_SOUL_BURNING =
            SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);

    @ModifyArg(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;defineSynchedData(Lnet/minecraft/network/syncher/SynchedEntityData$Builder;)V"
            ),
            index = 0
    )
    private SynchedEntityData.Builder titanfabric$trackSoulBurning(SynchedEntityData.Builder builder) {
        builder.define(TITANFABRIC_SOUL_BURNING, false);
        return builder;
    }

    @Override
    public boolean titanfabric$isSoulBurning() {
        return ((Entity) (Object) this).getEntityData().get(TITANFABRIC_SOUL_BURNING);
    }

    @Override
    public void titanfabric$setSoulBurning(boolean value) {
        ((Entity) (Object) this).getEntityData().set(TITANFABRIC_SOUL_BURNING, value);
    }

    @ModifyArg(
            method = "baseTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"
            ),
            index = 2
    )
    private float baseTick(float amount) {
        return titanfabric$isSoulBurning() ? 2.0F : amount;
    }

    @Inject(method = "baseTick", at = @At("HEAD"))
    private void baseTick(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self.level().isClientSide()) return;

        boolean touchingSoulFire = self.level().getBlockState(self.blockPosition()).is(Blocks.SOUL_FIRE);
        if (touchingSoulFire) {
            titanfabric$setSoulBurning(true);
        } else if (!self.isOnFire()) {
            titanfabric$setSoulBurning(false);
        }
    }

    @ModifyExpressionValue(method = "displayFireAnimation", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isOnFire()Z"))
    private boolean isOnFire(boolean original) {
        Entity self = (Entity) (Object) this;
        boolean soulFire = titanfabric$isSoulBurning();
        if (!(self instanceof LivingEntity livingEntity)) return original || soulFire;
        return (original || soulFire) && ArmorHelper.getEmberArmorCount(livingEntity) < 4;
    }

    @Inject(method = "updateFluidInteraction", at = @At("HEAD"))
    private void updateFluidInteraction(CallbackInfoReturnable<Boolean> cir) {
        Entity entity = (Entity)(Object)this;
        Level world = entity.level();
        if (world.isClientSide()) return;
        if (!world.getFluidState(entity.blockPosition()).is(FluidTags.LAVA)) return;
        titanfabric$setSoulBurning(false);
    }
}
