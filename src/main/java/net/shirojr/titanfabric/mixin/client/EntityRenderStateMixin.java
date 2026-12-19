package net.shirojr.titanfabric.mixin.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.shirojr.titanfabric.access.SoulFireRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements SoulFireRenderState {
    @Unique private boolean titanfabric$soulBurning;

    @Override
    public boolean titanfabric$isSoulBurning() {
        return titanfabric$soulBurning;
    }

    @Override
    public void titanfabric$setSoulBurning(boolean burning) {
        titanfabric$soulBurning = burning;
    }
}
