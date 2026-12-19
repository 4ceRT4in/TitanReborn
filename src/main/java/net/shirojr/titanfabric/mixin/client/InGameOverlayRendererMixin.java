package net.shirojr.titanfabric.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.shirojr.titanfabric.access.EntityAccessor;
import net.shirojr.titanfabric.util.items.ArmorHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ScreenEffectRenderer.class)
public abstract class InGameOverlayRendererMixin {
    @Shadow @Final private SpriteGetter sprites;

    private static final SpriteId SOUL_FIRE = new SpriteId(TextureAtlas.LOCATION_BLOCKS,
            Identifier.withDefaultNamespace("block/soul_fire_1"));

    @Inject(method = "submit", at = @At("HEAD"))
    private void titanfabric$hideFireWithEmberArmor(float tickDelta, net.minecraft.client.renderer.SubmitNodeCollector collector,
                                                     PlayerRenderState state, net.minecraft.client.renderer.state.level.CameraRenderState camera,
                                                     boolean renderItemActivation, CallbackInfo ci) {
        if (state.isOnFire && Minecraft.getInstance().player != null
                && ArmorHelper.getEmberArmorCount(Minecraft.getInstance().player) >= 4) {
            state.isOnFire = false;
        }
    }

    @ModifyArg(method = "submit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;submitFire(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"), index = 2)
    private TextureAtlasSprite titanfabric$soulFireOverlay(TextureAtlasSprite original) {
        if (Minecraft.getInstance().player != null
                && ((EntityAccessor) Minecraft.getInstance().player).titanfabric$isSoulBurning()) {
            return sprites.get(SOUL_FIRE);
        }
        return original;
    }
}
