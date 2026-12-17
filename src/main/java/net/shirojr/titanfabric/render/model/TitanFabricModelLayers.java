package net.shirojr.titanfabric.render.model;

import com.google.common.collect.Sets;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.shirojr.titanfabric.TitanFabric;

import java.util.Set;

public class TitanFabricModelLayers {
    private static final String MAIN = "main";
    private static final Set<ModelLayerLocation> LAYERS = Sets.newHashSet();
    public static final ModelLayerLocation PARACHUTE = registerMain("parachute");

    private static ModelLayerLocation register(String id, String layer) {
        ModelLayerLocation entityModelLayer = create(id, layer);
        if (!LAYERS.add(entityModelLayer)) {
            throw new IllegalStateException("Duplicate registration for " + entityModelLayer);
        }
        return entityModelLayer;
    }

    private static ModelLayerLocation registerMain(String id) {
        return register(id, MAIN);
    }

    private static ModelLayerLocation create(String id, String layer) {
        return new ModelLayerLocation(TitanFabric.getId(id), layer);
    }
}
