package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Tuple;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.alchemy.PotionContents;
import net.shirojr.titanfabric.effect.RecoveryStatusEffect;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;
import net.shirojr.titanfabric.util.effects.RecoveryProfile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

@Mixin(PotionContents.class)
public class PotionContentsComponentMixin {

    @ModifyExpressionValue(method = "buildTooltip(Ljava/lang/Iterable;Ljava/util/function/Consumer;FF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/effect/StatusEffectInstance;getAmplifier()I", ordinal = 1))
    private static int bigAmplifierPrintingBugFix(int original, @Local MobEffectInstance instance) {
        // translation only holds amp up to 5, but code allows for bigger. This solution prevents additional whitespace insertion
        if (instance.getAmplifier() > 5) return 0;
        return original;
    }

    @WrapOperation(method = "buildTooltip(Ljava/lang/Iterable;Ljava/util/function/Consumer;FF)V", at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z"))
    private static boolean appendFrostburnHealth(List<Tuple<Holder<Attribute>, AttributeModifier>> instance, Operation<Boolean> original,
                                                 @Local(argsOnly = true) Iterable<MobEffectInstance> effects, @Local(argsOnly = true) Consumer<Component> tooltip) {
        boolean originalEvaluation = original.call(instance);

        boolean hasEffect = false;
        double amplifier = -1;
        for (MobEffectInstance effect : effects) {
            if (effect.getEffect() == null || !effect.getEffect().equals(TitanFabricStatusEffects.FROSTBURN))
                continue;
            hasEffect = true;
            amplifier = effect.getAmplifier();
            break;
        }
        if (hasEffect) {
            tooltip.accept(CommonComponents.EMPTY);
            tooltip.accept(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));
            tooltip.accept(Component.translatable("tooltip.titanfabric.potion.frostburn", amplifier).withStyle(ChatFormatting.RED));
        }

        appendRecoveryTooltip(effects, tooltip);
        return originalEvaluation;
    }

    private static void appendRecoveryTooltip(Iterable<MobEffectInstance> effects, Consumer<Component> tooltip) {
        for (MobEffectInstance effect : effects) {
            if (!(effect.getEffect().value() instanceof RecoveryStatusEffect recoveryStatusEffect)) continue;

            RecoveryProfile profile = recoveryStatusEffect.getProfile();

            tooltip.accept(CommonComponents.EMPTY);
            tooltip.accept(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));
            tooltip.accept(Component.translatable(
                    "tooltip.titanfabric.potion.recovery.health",
                    String.format(Locale.ROOT, "%.1f", profile.getMaxBufferAmount())
            ).withStyle(ChatFormatting.BLUE));
            return;
        }
    }
}
