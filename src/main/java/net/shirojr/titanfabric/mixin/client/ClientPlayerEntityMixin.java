package net.shirojr.titanfabric.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.item.custom.armor.LegendArmorItem;
import net.shirojr.titanfabric.item.custom.bow.MultiBowItem;
import net.shirojr.titanfabric.network.packet.DisableSwimmingPacket;
import net.shirojr.titanfabric.util.DamageTiltAvoider;
import net.shirojr.titanfabric.util.handler.ArrowShootingHandler;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class ClientPlayerEntityMixin extends AbstractClientPlayer implements DamageTiltAvoider {
    private ClientPlayerEntityMixin(ClientLevel world, GameProfile profile) {
        super(world, profile);
    }

    @Shadow
    public abstract void startUsingItem(InteractionHand hand);

    @Unique
    ItemStack armorStackBuffer;

    @Override
    public @Nullable ItemStack titanReborn$getArmorStackBuffer() {
        return this.armorStackBuffer;
    }

    @Override
    public void titanReborn$setArmorStackBuffer(@Nullable ItemStack stack) {
        this.armorStackBuffer = stack;
    }

    @Inject(method = "updateHealth",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;lastDamageTaken:F",
                    opcode = Opcodes.PUTFIELD
            ),
            cancellable = true
    )
    private void avoidDamageTiltByArmorUnequip(float health, CallbackInfo ci) {
        ItemStack bufferStack = titanReborn$getArmorStackBuffer();
        if (bufferStack == null || !(bufferStack.getItem() instanceof LegendArmorItem)) return;

        titanReborn$setArmorStackBuffer(null);
        setHealth(health);

        ci.cancel();
    }

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void titanfabric$disableSwimmingClient(CallbackInfo ci) {
        if (!DisableSwimmingPacket.isClientEnabled()) return;
        if (this.isSwimming()) {
            this.setSwimming(false);
        }
        if ((this.isInWater() || this.isUnderWater()) && this.isSprinting()) {
            this.setSprinting(false);
        }
    }

    @WrapOperation(method = "tickMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"))
    private boolean addMultiBowUsageSlowness(LocalPlayer player, Operation<Boolean> original) {
        boolean originalEvaluation = original.call(player);

        ItemStack multiBowStack = player.getMainHandItem();
        if (!(multiBowStack.getItem() instanceof MultiBowItem)) multiBowStack = player.getOffhandItem();
        if (!(multiBowStack.getItem() instanceof MultiBowItem)) return originalEvaluation;
        //TODO: nbt is not available on client side

        return originalEvaluation || ((ArrowShootingHandler) player).titanfabric$isShootingArrows();
    }

    @ModifyExpressionValue(
            method = "canStartSprinting",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;hasStatusEffect(Lnet/minecraft/registry/entry/RegistryEntry;)Z"
            )
    )
    private boolean sprintableBlindness(boolean original) {
        return false;
    }

    @Inject(method = "canStartSprinting", at = @At("RETURN"), cancellable = true)
    private void titanfabric$disableWaterSprint(CallbackInfoReturnable<Boolean> cir) {
        if (!DisableSwimmingPacket.isClientEnabled()) return;
        if (this.isInWater() || this.isUnderWater()) {
            cir.setReturnValue(false);
        }
    }
}
