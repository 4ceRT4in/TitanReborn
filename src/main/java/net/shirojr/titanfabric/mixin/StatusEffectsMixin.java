package net.shirojr.titanfabric.mixin;

import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEffects.class)
public abstract class StatusEffectsMixin {

    @ModifyConstant(method = "<clinit>", constant = @Constant(doubleValue = -4.0))
    private static double titanfabric$weaknessBalancingArgsMod(double original) {
        return -1.5;
    }

    @ModifyConstant(method = "<clinit>", constant = @Constant(doubleValue = 3.0))
    private static double titanfabric$strengthBalancingArgsMod(double original) { return 1.0; }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void titanfabric$adjustBlindnessAttributes(CallbackInfo ci) {
        MobEffects.BLINDNESS.value().addAttributeModifier(
                Attributes.MOVEMENT_SPEED, Identifier.withDefaultNamespace("effect.slowness"), -0.10F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }
}
