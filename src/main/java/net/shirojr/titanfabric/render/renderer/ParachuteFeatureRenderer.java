package net.shirojr.titanfabric.render.renderer;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.color.TitanFabricDyeProviders;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.item.custom.misc.ParachuteItem;
import net.shirojr.titanfabric.render.model.ParachuteFeatureModel;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;

public class ParachuteFeatureRenderer<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final Map<String, Identifier> PARACHUTE_TEXTURES = createParachuteTextures();

    private static Map<String, Identifier> createParachuteTextures() {
        Map<String, Identifier> textures = new HashMap<>();
        for (DyeColor color : DyeColor.values()) {
            textures.put(color.getName(), TitanFabric.getId("textures/entity/parachute/parachute_" + color + ".png"));
        }
        return Map.copyOf(textures);
    }

    private final ParachuteFeatureModel parachuteModel;

    public ParachuteFeatureRenderer(RenderLayerParent<T, M> context, EntityModelSet loader) {
        super(context);
        this.parachuteModel = new ParachuteFeatureModel(ParachuteFeatureModel.getModelData().bakeRoot());
    }

    @Override
    public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, T entity,
                       float limbAngle, float limbDistance, float tickDelta, float animationProgress,
                       float headYaw, float headPitch) {
        if (!ParachuteItem.isParachuteActivated(entity)) {
            return;
        }
        String color = getParachuteColor(entity);
        Identifier texture = PARACHUTE_TEXTURES.getOrDefault(color, PARACHUTE_TEXTURES.get("white"));

        matrices.pushPose();
        matrices.scale(4, 4, 4);
        matrices.translate(0, -1.36, 0);
        parachuteModel.renderToBuffer(matrices, vertexConsumers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY, -1);
        matrices.popPose();
    }

    private String getParachuteColor(T entity) {
        ItemStack mainHand = entity.getMainHandItem();
        var comp = DataComponents.BASE_COLOR;
        if (mainHand.is(TitanFabricItems.PARACHUTE) && mainHand.get(comp) != null) {
            return TitanFabricDyeProviders.getColorFromNBT(mainHand);
        }
        ItemStack offHand = entity.getOffhandItem();
        if (offHand.is(TitanFabricItems.PARACHUTE) && offHand.get(comp) != null) {
            return TitanFabricDyeProviders.getColorFromNBT(offHand);
        }
        return "white";
    }
}