package net.shirojr.titanfabric.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricItems;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(HumanoidModel.class)
public abstract class BipedEntityModelMixin {
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;
    @Unique private float titanfabric$waveLegs;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void titanfabric$parachutePose(HumanoidRenderState state, CallbackInfo ci) {
        if (!(state instanceof AvatarRenderState)
                || !(titanfabric$isActiveParachute(state.leftHandItemStack)
                || titanfabric$isActiveParachute(state.rightHandItemStack))) return;

        leftLeg.xRot = 0.0F;
        rightLeg.xRot = 0.0F;
        titanfabric$waveLegs += 0.01F;
        leftLeg.zRot = -0.2F + Mth.cos(titanfabric$waveLegs) * 0.02F;
        rightLeg.zRot = 0.2F + Mth.cos(titanfabric$waveLegs) * 0.02F;
        rightArm.xRot = 3.14F;
        leftArm.xRot = 3.14F;
    }

    @Unique
    private static boolean titanfabric$isActiveParachute(ItemStack stack) {
        return stack != null && stack.is(TitanFabricItems.PARACHUTE)
                && stack.getOrDefault(TitanFabricDataComponents.ACTIVATED, false);
    }
}
