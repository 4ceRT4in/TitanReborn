package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(MobEffects.class)
public abstract class StatusEffectsMixin {

    @ModifyConstant(method = "<clinit>", constant = @Constant(doubleValue = -4.0))
    private static double titanfabric$weaknessBalancingArgsMod(double original) {
        return -1.5;
    }

    @ModifyConstant(method = "<clinit>", constant = @Constant(doubleValue = 3.0))
    private static double titanfabric$strengthBalancingArgsMod(double original) { return 1.0; }

    @WrapOperation(
            method = "<clinit>",
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=blindness")),
            at = @At(
                    value = "NEW",
                    target = "(Lnet/minecraft/entity/effect/StatusEffectCategory;I)Lnet/minecraft/entity/effect/StatusEffect;",
                    ordinal = 0
            )
    )
    private static MobEffect adjustBlindnessAttributes(MobEffectCategory category, int color, Operation<MobEffect> original) {
        MobEffect originalEffect = original.call(category, color);
        return originalEffect.addAttributeModifier(
                Attributes.MOVEMENT_SPEED, Identifier.withDefaultNamespace("effect.slowness"), -0.10F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }
}