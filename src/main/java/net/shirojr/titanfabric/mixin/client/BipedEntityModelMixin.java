package net.shirojr.titanfabric.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.shirojr.titanfabric.item.custom.misc.ParachuteItem;

@Environment(EnvType.CLIENT)
@Mixin(HumanoidModel.class)
public abstract class BipedEntityModelMixin<T extends LivingEntity> extends AgeableListModel<T> {

    @Shadow
    @Mutable
    @Final
    public ModelPart rightArm;
    @Shadow
    @Mutable
    @Final
    public ModelPart leftArm;
    @Shadow
    @Mutable
    @Final
    public ModelPart rightLeg;
    @Shadow
    @Mutable
    @Final
    public ModelPart leftLeg;
    @Unique
    private float waveLegs = 0.0f;

    @Inject(method = "setAngles*", at = @At("TAIL"))
    private void setAnglesMixin(T livingEntity, float f, float g, float h, float i, float j, CallbackInfo info) {
        if (livingEntity instanceof Player player) {
            if (ParachuteItem.isParachuteActivated(player)) {
                this.leftLeg.xRot = 0.0f;
                this.rightLeg.xRot = 0.0f;

                this.waveLegs += 0.01f;
                this.leftLeg.zRot = -0.2f + Mth.cos(waveLegs) * 0.02f;
                this.rightLeg.zRot = 0.2f + Mth.cos(waveLegs) * 0.02f;

                this.rightArm.xRot = 3.14f;
                this.leftArm.xRot = 3.14f;
                // If arm spreading is wanted
                // this.rightArm.roll = -0.7f;
                // this.leftArm.roll = 0.7f;
            }
        }
    }

}
