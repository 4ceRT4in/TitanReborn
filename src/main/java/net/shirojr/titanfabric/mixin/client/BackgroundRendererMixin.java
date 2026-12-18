package net.shirojr.titanfabric.mixin.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class BackgroundRendererMixin {

    @Inject(method = "applyFog", at = @At("HEAD"), cancellable = true)
    private static void applyFog(Camera camera, FogRenderer.FogMode fogType, float viewDistance, boolean thickFog, float tickDelta, CallbackInfo ci) {
        ci.cancel();
        FogType cameraSubmersionType = camera.getFluidInCamera();
        Entity entity = camera.getEntity();
        FogShape fogShape = FogShape.SPHERE;
        float f;
        float g;
        if (cameraSubmersionType == FogType.LAVA) {
            if (entity.isSpectator()) {
                f = -8.0F;
                g = viewDistance * 0.5F;
            } else if (entity instanceof LivingEntity && ((LivingEntity) entity).hasEffect(MobEffects.FIRE_RESISTANCE)) {
                f = 0.0F;
                g = 3.0F;
            } else {
                f = 0.25F;
                g = 1.0F;
            }
        } else if (cameraSubmersionType == FogType.POWDER_SNOW) {
            if (entity.isSpectator()) {
                f = -8.0F;
                g = viewDistance * 0.5F;
            } else {
                f = 0.0F;
                g = 2.0F;
            }
        } else if (entity instanceof LivingEntity && ((LivingEntity) entity).hasEffect(MobEffects.BLINDNESS)) {
            int i = ((LivingEntity) entity).getEffect(MobEffects.BLINDNESS).getDuration();
            int level = ((LivingEntity) entity).getEffect(MobEffects.BLINDNESS).getAmplifier();
            float h = Mth.lerp(Math.min(1.0F, (float) i / 20.0F), viewDistance, 5.0F);
            if (fogType == FogRenderer.FogMode.FOG_SKY) {
                f = 0.0F;
                g = (h * 0.8F) * (level == 0 ? 2 : 1);
            } else {
                f = cameraSubmersionType == FogType.WATER ? -4.0F : h * 0.25F;
                g = h * (level == 0 ? 2 : 1);
            }
        } else if (cameraSubmersionType == FogType.WATER) {
            f = -8.0F;
            g = 96.0F;
            if (entity instanceof LocalPlayer clientPlayerEntity) {
                g *= Math.max(0.25F, clientPlayerEntity.getWaterVision());
                Holder<Biome> registryEntry = clientPlayerEntity.level().getBiome(clientPlayerEntity.blockPosition());
                if (registryEntry.is(BiomeTags.HAS_CLOSER_WATER_FOG)) {
                    g *= 0.85F;
                }
            }

            if (g > viewDistance) {
                g = viewDistance;
                fogShape = FogShape.CYLINDER;
            }
        } else if (thickFog) {
            f = viewDistance * 0.05F;
            g = Math.min(viewDistance, 192.0F) * 0.5F;
        } else if (fogType == FogRenderer.FogMode.FOG_SKY) {
            f = 0.0F;
            g = viewDistance;
            fogShape = FogShape.CYLINDER;
        } else {
            float j = Math.clamp(viewDistance / 10.0F, 4.0F, 64.0F);
            f = viewDistance - j;
            g = viewDistance;
            fogShape = FogShape.CYLINDER;
        }

        RenderSystem.setShaderFogStart(f);
        RenderSystem.setShaderFogEnd(g);
        RenderSystem.setShaderFogShape(fogShape);
    }

}
