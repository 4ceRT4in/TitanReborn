package net.shirojr.titanfabric.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.shirojr.titanfabric.entity.SpearEntity;

/**
 * Trident-style flight orientation while retaining the thrown ItemStack's
 * dynamic model predicates (weapon effect, strength and enchantment glint).
 */
public class SpearEntityRenderer extends EntityRenderer<SpearEntity> {
    private final ItemRenderer itemRenderer;

    public SpearEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(SpearEntity spear, float yaw, float tickDelta, PoseStack matrices,
                       MultiBufferSource vertexConsumers, int light) {
        matrices.pushPose();
        float flightYaw = Mth.lerp(tickDelta, spear.yRotO, spear.getYRot());
        float flightPitch = Mth.lerp(tickDelta, spear.xRotO, spear.getXRot());
        // The item sprite is diagonal (bottom-left to top-right).  Normalize that
        // diagonal first, then align its tip with the actual projectile velocity.
        matrices.mulPose(Axis.YP.rotationDegrees(flightYaw));
        matrices.mulPose(Axis.XP.rotationDegrees(90.0f - flightPitch));
        // Renderer-only offset: the tip remains at the hit point while the shaft
        // extends back out of the block.  Physics and the entity position stay intact.
        matrices.translate(0.0f, -0.70f, 0.0f);
        matrices.mulPose(Axis.ZP.rotationDegrees(45.0f));
        matrices.scale(1.75f, 1.75f, 1.75f);
        itemRenderer.renderStatic(spear.getItem(), ItemDisplayContext.GROUND, light,
                OverlayTexture.NO_OVERLAY, matrices, vertexConsumers, spear.level(), spear.getId());
        matrices.popPose();
        super.render(spear, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(SpearEntity spear) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
