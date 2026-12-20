package net.shirojr.titanfabric.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.DyeColor;
import net.shirojr.titanfabric.color.GlintColorAccess;
import net.shirojr.titanfabric.color.GlintContext;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStackRenderState.class)
public class ItemStackRenderStateGlintMixin implements GlintColorAccess {
    @Unique private DyeColor titanfabric$glintColor;
    @Unique private DyeColor titanfabric$previousGlintColor;

    @Override public void titanfabric$setGlintColor(@Nullable DyeColor color) { titanfabric$glintColor = color; }
    @Override public DyeColor titanfabric$getGlintColor() { return titanfabric$glintColor; }

    @Inject(method = "clear", at = @At("HEAD"))
    private void titanfabric$clearColor(CallbackInfo ci) { titanfabric$glintColor = null; }

    @Inject(method = "submit", at = @At("HEAD"))
    private void titanfabric$beginSubmit(PoseStack pose, SubmitNodeCollector collector,
            int light, int overlay, int outline, CallbackInfo ci) {
        titanfabric$previousGlintColor = GlintContext.get();
        GlintContext.set(titanfabric$glintColor);
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private void titanfabric$endSubmit(PoseStack pose, SubmitNodeCollector collector,
            int light, int overlay, int outline, CallbackInfo ci) {
        GlintContext.set(titanfabric$previousGlintColor);
    }
}
