package net.shirojr.titanfabric.entity.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;
import net.shirojr.titanfabric.entity.TitanFabricArrowEntity;

@Environment(EnvType.CLIENT)
public class ArrowItemRenderer extends ArrowRenderer<TitanFabricArrowEntity, ArrowItemRenderer.State> {
    public ArrowItemRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TitanFabricArrowEntity arrowEntity, State state, float tickDelta) {
        super.extractRenderState(arrowEntity, state, tickDelta);
        state.texture = arrowEntity.getTexture();
    }

    @Override
    protected Identifier getTextureLocation(State state) {
        return state.texture;
    }

    public static class State extends ArrowRenderState {
        private Identifier texture = Identifier.withDefaultNamespace("textures/entity/projectiles/arrow.png");
    }
}
