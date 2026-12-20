package net.shirojr.titanfabric.mixin.client;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.color.GlintColorAccess;
import net.shirojr.titanfabric.color.GlintColors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemModelResolver.class)
public class ItemModelResolverGlintMixin {
    @Inject(method = "appendItemLayers", at = @At("RETURN"))
    private void titanfabric$storeGlintColor(ItemStackRenderState state, ItemStack stack,
            ItemDisplayContext context, Level level, ItemOwner owner, int seed, CallbackInfo ci) {
        ((GlintColorAccess) state).titanfabric$setGlintColor(GlintColors.forStack(stack));
    }
}
