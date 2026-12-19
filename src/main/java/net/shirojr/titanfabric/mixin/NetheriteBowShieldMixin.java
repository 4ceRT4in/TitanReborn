package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.shirojr.titanfabric.item.custom.bow.NetheriteBowItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class NetheriteBowShieldMixin {
    @ModifyArg(method = "applyItemBlocking", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/BlocksAttacks;hurtBlockingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;F)V"), index = 4)
    private float titanfabric$damageShieldForBlockedHalf(float blockedDamage,
                                                          @Local(argsOnly = true) DamageSource source) {
        return NetheriteBowItem.isNetheriteBowArrow(source) ? blockedDamage * 0.5F : blockedDamage;
    }

    @ModifyReturnValue(method = "applyItemBlocking", at = @At("RETURN"))
    private Optional<Float> titanfabric$passHalfThroughShield(Optional<Float> blocked,
                                                               ServerLevel level, DamageSource source, float amount) {
        if (!NetheriteBowItem.isNetheriteBowArrow(source)) return blocked;
        return blocked.map(value -> value * 0.5F);
    }

    @Inject(method = "hurtServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/BlocksAttacks;onBlocked(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;)V",
            shift = At.Shift.AFTER))
    private void titanfabric$notifyDamageThroughShield(ServerLevel level, DamageSource source, float amount,
                                                        CallbackInfoReturnable<Boolean> cir) {
        if (amount > 0.0F && NetheriteBowItem.isNetheriteBowArrow(source)) {
            level.broadcastDamageEvent((LivingEntity) (Object) this, source);
        }
    }
}
