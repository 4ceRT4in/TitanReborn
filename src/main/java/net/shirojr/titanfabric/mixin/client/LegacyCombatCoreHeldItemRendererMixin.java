package net.shirojr.titanfabric.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applied after LegacyCombatCore so this HEAD callback precedes its bow-pose replacement. */
@Mixin(value = ItemInHandRenderer.class, priority = 900)
public abstract class LegacyCombatCoreHeldItemRendererMixin {
    @Shadow
    public abstract void renderItem(LivingEntity entity, ItemStack stack, ItemDisplayContext renderMode,
                                    boolean leftHanded, PoseStack matrices,
                                    MultiBufferSource vertexConsumers, int light);

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void titanfabric$renderVanillaOffhandBow(AbstractClientPlayer player, float tickDelta,
                                                   float pitch, InteractionHand hand, float swingProgress, ItemStack item,
                                                   float equipProgress, PoseStack matrices,
                                                   MultiBufferSource vertexConsumers, int light,
                                                   CallbackInfo ci) {
        if (hand != InteractionHand.OFF_HAND || player.isScoping() || !player.isUsingItem()
                || player.getUseItemRemainingTicks() <= 0 || player.getUsedItemHand() != hand
                || item.isEmpty() || item.getUseAnimation() != ItemUseAnimation.BOW) {
            return;
        }

        // LegacyCombatCore 1.0.0 cancels vanilla rendering and uses legacy rotations with
        // ModelTransformationMode.NONE. Its offhand pose bypasses the bow model's hand
        // transforms. Use the vanilla 1.21.1 BOW branch here, including the model context.
        HumanoidArm arm = player.getMainArm().getOpposite();
        int direction = arm == HumanoidArm.RIGHT ? 1 : -1;
        matrices.pushPose();
        matrices.translate(direction * 0.56F, -0.52F - equipProgress * 0.6F, -0.72F);
        matrices.translate(direction * -0.2785682F, 0.18344387F, 0.15731531F);
        matrices.mulPose(Axis.XP.rotationDegrees(-13.935F));
        matrices.mulPose(Axis.YP.rotationDegrees(direction * 35.3F));
        matrices.mulPose(Axis.ZP.rotationDegrees(direction * -9.785F));

        float useTicks = item.getUseDuration(player) - (player.getUseItemRemainingTicks() - tickDelta + 1.0F);
        float pull = useTicks / 20.0F;
        pull = Math.min((pull * pull + pull * 2.0F) / 3.0F, 1.0F);
        if (pull > 0.1F) {
            float shake = Mth.sin((useTicks - 0.1F) * 1.3F) * (pull - 0.1F);
            matrices.translate(0.0F, shake * 0.004F, 0.0F);
        }
        matrices.translate(0.0F, 0.0F, pull * 0.04F);
        matrices.scale(1.0F, 1.0F, 1.0F + pull * 0.2F);
        matrices.mulPose(Axis.YN.rotationDegrees(direction * 45.0F));
        this.renderItem(player, item,
                arm == HumanoidArm.RIGHT ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                arm == HumanoidArm.LEFT, matrices, vertexConsumers, light);
        matrices.popPose();
        ci.cancel();
    }
}
