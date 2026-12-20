package net.shirojr.titanfabric.mixin.client;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.shirojr.titanfabric.color.GlintContext;
import net.shirojr.titanfabric.color.GlintRenderTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderTypes.class)
public class RenderTypesGlintMixin {
    // Special item models (for example shields) choose their RenderType while the item state is submitted.
    @Inject(method = "entitySolidGlint", at = @At("RETURN"), cancellable = true)
    private static void titanfabric$entityGlint(Identifier texture, CallbackInfoReturnable<RenderType> cir) {
        cir.setReturnValue(GlintRenderTypes.recolor(cir.getReturnValue(), GlintContext.get()));
    }

    @Inject(method = "patternedShieldGlint", at = @At("RETURN"), cancellable = true)
    private static void titanfabric$shieldGlint(CallbackInfoReturnable<RenderType> cir) {
        cir.setReturnValue(GlintRenderTypes.recolor(cir.getReturnValue(), GlintContext.get()));
    }
}
