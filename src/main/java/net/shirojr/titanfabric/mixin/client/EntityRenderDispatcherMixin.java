package net.shirojr.titanfabric.mixin.client;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.shirojr.titanfabric.access.EntityAccessor;
import net.shirojr.titanfabric.access.SoulFireRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "extractEntity", at = @At("RETURN"))
    private <E extends Entity> void titanfabric$extractSoulFire(E entity, float partialTick,
                                                                CallbackInfoReturnable<EntityRenderState> cir) {
        ((SoulFireRenderState) cir.getReturnValue()).titanfabric$setSoulBurning(
                ((EntityAccessor) entity).titanfabric$isSoulBurning());
    }
}
