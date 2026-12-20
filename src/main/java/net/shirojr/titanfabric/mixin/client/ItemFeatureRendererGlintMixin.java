package net.shirojr.titanfabric.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.shirojr.titanfabric.color.GlintColorAccess;
import net.shirojr.titanfabric.color.GlintRenderTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemFeatureRenderer.class)
public class ItemFeatureRendererGlintMixin {
    @ModifyExpressionValue(method = "prepareMainSubmit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;itemGlintRenderType()Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    private RenderType titanfabric$regularGlint(RenderType original, ItemFeatureRenderer.Submit submit) {
        return GlintRenderTypes.recolor(original, ((GlintColorAccess) (Object) submit).titanfabric$getGlintColor());
    }

    @ModifyExpressionValue(method = "prepareMainSubmit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;itemGlintSpecialRenderType()Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    private RenderType titanfabric$specialGlint(RenderType original, ItemFeatureRenderer.Submit submit) {
        return GlintRenderTypes.recolor(original, ((GlintColorAccess) (Object) submit).titanfabric$getGlintColor());
    }
}
