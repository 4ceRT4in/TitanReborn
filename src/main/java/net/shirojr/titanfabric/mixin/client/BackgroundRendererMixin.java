package net.shirojr.titanfabric.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.BlindnessFogEnvironment;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlindnessFogEnvironment.class)
public class BackgroundRendererMixin {
    @Inject(method = "setupFog", at = @At("TAIL"))
    private void titanfabric$extendFirstLevelBlindness(FogData fog, Camera camera, ClientLevel level,
                                                        float viewDistance, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!(camera.entity() instanceof LivingEntity living)) return;
        MobEffectInstance blindness = living.getEffect(MobEffects.BLINDNESS);
        if (blindness == null || blindness.getAmplifier() != 0) return;

        fog.environmentalEnd *= 2.0F;
        fog.skyEnd *= 2.0F;
        fog.cloudEnd *= 2.0F;
    }
}
