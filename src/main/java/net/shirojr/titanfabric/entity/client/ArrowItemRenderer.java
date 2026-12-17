package net.shirojr.titanfabric.entity.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.shirojr.titanfabric.entity.TitanFabricArrowEntity;

@Environment(EnvType.CLIENT)
public class ArrowItemRenderer extends ArrowRenderer<TitanFabricArrowEntity> {
    public ArrowItemRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(TitanFabricArrowEntity arrowEntity) {
        return arrowEntity.getTexture();
    }
}
