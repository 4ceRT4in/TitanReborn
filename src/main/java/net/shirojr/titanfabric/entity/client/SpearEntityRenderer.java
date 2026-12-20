package net.shirojr.titanfabric.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.shirojr.titanfabric.entity.SpearEntity;

/**
 * Trident-style flight orientation while retaining the thrown ItemStack's
 * dynamic model predicates (weapon effect, strength and enchantment glint).
 */
public class SpearEntityRenderer extends EntityRenderer<SpearEntity, SpearEntityRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public SpearEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SpearEntity spear, State state, float tickDelta) {
        super.extractRenderState(spear, state, tickDelta);
        state.flightYaw = Mth.lerp(tickDelta, spear.yRotO, spear.getYRot());
        state.flightPitch = Mth.lerp(tickDelta, spear.xRotO, spear.getXRot());
        this.itemModelResolver.updateForNonLiving(state.item, spear.getItem(), ItemDisplayContext.GROUND, spear);
    }

    @Override
    public void submit(State state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera) {
        matrices.pushPose();
        // The sprite's tip is at the upper left and its shaft at the lower right.
        // Rotate that diagonal onto the local +Y axis before aligning it with
        // the projectile velocity. The opposite rotation made it point sideways.
        matrices.rotateDegrees(Axis.YP, state.flightYaw);
        matrices.rotateDegrees(Axis.XP, 90.0f - state.flightPitch);
        // Renderer-only offset: the tip remains at the hit point while the shaft
        // extends back out of the block.  Physics and the entity position stay intact.
        matrices.translate(0.0f, -0.70f, 0.0f);
        matrices.rotateDegrees(Axis.ZP, -45.0f);
        matrices.scale(1.75f, 1.75f, 1.75f);
        state.item.submit(matrices, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        matrices.popPose();
        super.submit(state, matrices, collector, camera);
    }

    public static class State extends EntityRenderState {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public float flightYaw;
        public float flightPitch;
    }
}
