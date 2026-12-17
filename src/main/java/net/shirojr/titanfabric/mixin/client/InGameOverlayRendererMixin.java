package net.shirojr.titanfabric.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.Identifier;
import net.shirojr.titanfabric.access.EntityAccessor;
import net.shirojr.titanfabric.util.items.ArmorHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ScreenEffectRenderer.class)
public abstract class InGameOverlayRendererMixin {
    @Unique
    private static final Material TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace("block/soul_fire_1"));

    // From AdventureZ
    @Inject(method = "renderOverlays", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isOnFire()Z"), cancellable = true)
    private static void fireOverlayMixin(Minecraft minecraftClient, PoseStack matrixStack, CallbackInfo info) {
        if (minecraftClient.player == null) return;
        if (ArmorHelper.getEmberArmorCount(minecraftClient.player) >= 4) info.cancel();
    }

    @ModifyVariable(method = "renderFireOverlay", at = @At("STORE"), ordinal = 0)
    private static TextureAtlasSprite renderFireOverlay(TextureAtlasSprite original, Minecraft client, PoseStack matrices) {
        if(client.player == null) return original;
        if (((EntityAccessor) client.player).titanfabric$isSoulBurning()) {
            return TEXTURE.sprite();
        }
        return original;
    }
}
