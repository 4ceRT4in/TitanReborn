package net.shirojr.titanfabric.mixin.client;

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

    @Inject(method = "hurtTo",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;lastHurt:F",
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

    @Inject(method = "tick", at = @At("HEAD"))
    private void titanfabric$disableSwimmingClient(CallbackInfo ci) {
        if (!DisableSwimmingPacket.isClientEnabled()) return;
        if (this.isSwimming()) {
            this.setSwimming(false);
        }
        if ((this.isInWater() || this.isUnderWater()) && this.isSprinting()) {
            this.setSprinting(false);
        }
    }

    @Inject(method = "isSlowDueToUsingItem", at = @At("RETURN"), cancellable = true)
    private void addMultiBowUsageSlowness(CallbackInfoReturnable<Boolean> cir) {
        ItemStack multiBowStack = this.getMainHandItem();
        if (!(multiBowStack.getItem() instanceof MultiBowItem)) multiBowStack = this.getOffhandItem();
        if (multiBowStack.getItem() instanceof MultiBowItem
                && ((ArrowShootingHandler) this).titanfabric$isShootingArrows()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "canStartSprinting", at = @At("RETURN"), cancellable = true)
    private void titanfabric$disableWaterSprint(CallbackInfoReturnable<Boolean> cir) {
        if (!DisableSwimmingPacket.isClientEnabled()) return;
        if (this.isInWater() || this.isUnderWater()) {
            cir.setReturnValue(false);
        }
    }
}
