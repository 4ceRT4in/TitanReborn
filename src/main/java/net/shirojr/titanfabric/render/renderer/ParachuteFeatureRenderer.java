package net.shirojr.titanfabric.render.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.color.TitanFabricDyeProviders;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.render.model.ParachuteFeatureModel;

import java.util.HashMap;
import java.util.Map;

public class ParachuteFeatureRenderer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Map<String, Identifier> PARACHUTE_TEXTURES = createParachuteTextures();
    private final ParachuteFeatureModel parachuteModel;

    public ParachuteFeatureRenderer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
        this.parachuteModel = new ParachuteFeatureModel(ParachuteFeatureModel.getModelData().bakeRoot());
    }

    private static Map<String, Identifier> createParachuteTextures() {
        Map<String, Identifier> textures = new HashMap<>();
        for (DyeColor color : DyeColor.values()) {
            textures.put(color.getName(), TitanFabric.getId("textures/entity/parachute/parachute_" + color.getName() + ".png"));
        }
        return Map.copyOf(textures);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light,
                       AvatarRenderState state, float bodyYaw, float headPitch) {
        ItemStack mainHand = state.getMainHandItemStack();
        ItemStack offHand = state.mainArm == net.minecraft.world.entity.HumanoidArm.RIGHT
                ? state.leftHandItemStack : state.rightHandItemStack;
        if (!isActive(mainHand) && !isActive(offHand)) return;

        String color = getParachuteColor(mainHand, offHand);
        Identifier texture = PARACHUTE_TEXTURES.getOrDefault(color, PARACHUTE_TEXTURES.get("white"));
        pose.pushPose();
        pose.scale(4.0f, 4.0f, 4.0f);
        pose.translate(0.0f, -1.36f, 0.0f);
        // The last argument is outlineColor in 26.4; zero disables the outline.
        collector.submitModel(this.parachuteModel, state, pose, texture,
                light, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    private static boolean isActive(ItemStack stack) {
        return stack.is(TitanFabricItems.PARACHUTE)
                && stack.getOrDefault(TitanFabricDataComponents.ACTIVATED, false);
    }

    private static String getParachuteColor(ItemStack mainHand, ItemStack offHand) {
        if (mainHand.is(TitanFabricItems.PARACHUTE) && mainHand.has(DataComponents.BASE_COLOR)) {
            return TitanFabricDyeProviders.getColorFromNBT(mainHand);
        }
        if (offHand.is(TitanFabricItems.PARACHUTE) && offHand.has(DataComponents.BASE_COLOR)) {
            return TitanFabricDyeProviders.getColorFromNBT(offHand);
        }
        return "white";
    }
}
