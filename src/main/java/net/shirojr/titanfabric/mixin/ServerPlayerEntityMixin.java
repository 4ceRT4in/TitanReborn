package net.shirojr.titanfabric.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.effect.ImmunityEffect;
import net.shirojr.titanfabric.item.custom.spear.TitanFabricSpearItem;
import net.shirojr.titanfabric.item.custom.misc.ParachuteItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEntityMixin {

    @Inject(method = "drop(Z)V", at = @At("HEAD"), cancellable = true)
    private void titanfabric$preventDroppingThrownSpear(boolean entireStack, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (TitanFabricSpearItem.isThrowLocked(player, player.getMainHandItem())) {
            ci.cancel();
        }
    }

    @Inject(method = "doCloseContainer", at = @At("HEAD"))
    private void titanfabric$returnLockedSpearFromCursor(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        ItemStack cursor = player.containerMenu.getCarried();
        if (!TitanFabricSpearItem.isThrowLocked(player, cursor)) return;

        int emptySlot = player.getInventory().getFreeSlot();
        if (emptySlot == -1) return;
        player.getInventory().setItem(emptySlot, cursor);
        player.containerMenu.setCarried(ItemStack.EMPTY);
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void titanfabric$onDeath(DamageSource source, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        ImmunityEffect.resetImmunity(player);
    }


    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void titanfabric$preventParachuteFallDamage(ServerLevel level, DamageSource source, float amount,
                                                         CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if(ParachuteItem.isParachuteActivated(player)) {
            if (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypes.FALL)) {
                cir.setReturnValue(false);
            }
        }
    }
}
