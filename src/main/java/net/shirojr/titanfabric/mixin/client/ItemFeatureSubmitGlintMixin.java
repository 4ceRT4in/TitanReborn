package net.shirojr.titanfabric.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.shirojr.titanfabric.color.GlintColorAccess;
import net.shirojr.titanfabric.color.GlintContext;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ItemFeatureRenderer.Submit.class)
public class ItemFeatureSubmitGlintMixin implements GlintColorAccess {
    @Unique private DyeColor titanfabric$glintColor;

    @Override public void titanfabric$setGlintColor(@Nullable DyeColor color) { titanfabric$glintColor = color; }
    @Override public DyeColor titanfabric$getGlintColor() { return titanfabric$glintColor; }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void titanfabric$captureColor(PoseStack.Pose pose, ItemDisplayContext context,
            int light, int overlay, int outline, int[] tints, List<BakedQuad> quads,
            ItemStackRenderState.FoilType foil, CallbackInfo ci) {
        titanfabric$glintColor = GlintContext.get();
    }
}
