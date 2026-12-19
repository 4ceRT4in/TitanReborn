package net.shirojr.titanfabric.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.shirojr.titanfabric.access.StatusEffectInstanceAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Rebalances vanilla potion definitions once, before every potion item form reads them. */
@Mixin(Potions.class)
public abstract class PotionsMixin {
    @ModifyArg(
            method = "<clinit>",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/alchemy/Potions;register(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/item/alchemy/Potion;)Lnet/minecraft/core/Holder;"),
            index = 1
    )
    private static Potion titanfabric$rebalancePotionDuration(Potion potion) {
        boolean turtleMaster = potion.getEffects().stream()
                .anyMatch(effect -> effect.getEffect() == MobEffects.SLOWNESS)
                && potion.getEffects().stream()
                .anyMatch(effect -> effect.getEffect() == MobEffects.RESISTANCE);
        if (turtleMaster) {
            MobEffectInstance slowness = potion.getEffects().stream()
                    .filter(effect -> effect.getEffect() == MobEffects.SLOWNESS)
                    .findFirst().orElseThrow();
            boolean strong = slowness.getAmplifier() >= 5;
            boolean extended = !strong && slowness.getDuration() > 400;
            for (MobEffectInstance effect : potion.getEffects()) {
                int duration;
                if (effect.getEffect() == MobEffects.SLOWNESS) {
                    duration = strong ? 300 : extended ? 600 : 400;
                } else if (effect.getEffect() == MobEffects.RESISTANCE) {
                    duration = strong ? 200 : extended ? 500 : 300;
                } else {
                    duration = effect.getDuration();
                }
                ((StatusEffectInstanceAccessor) effect).titanfabric$setDuration(duration);
            }
            return potion;
        }

        for (MobEffectInstance effect : potion.getEffects()) {
            int duration = titanfabric$duration(effect.getEffect(), effect.getDuration(), effect.getAmplifier());
            ((StatusEffectInstanceAccessor) effect).titanfabric$setDuration(duration);
        }
        return potion;
    }

    private static int titanfabric$duration(Holder<MobEffect> effect, int vanillaDuration, int amplifier) {
        if (effect == MobEffects.STRENGTH || effect == MobEffects.SPEED || effect == MobEffects.FIRE_RESISTANCE) {
            return amplifier > 0 ? 900 : vanillaDuration > 3600 ? 7200 : 3600;
        }
        if (effect == MobEffects.WEAKNESS || effect == MobEffects.SLOWNESS) {
            return amplifier > 0 ? 300 : vanillaDuration > 1800 ? 3600 : 1800;
        }
        if (effect == MobEffects.POISON || effect == MobEffects.REGENERATION) {
            return amplifier > 0 ? 300 : vanillaDuration > 900 ? 1200 : 600;
        }
        if (effect == MobEffects.NIGHT_VISION || effect == MobEffects.WATER_BREATHING || effect == MobEffects.SLOW_FALLING
                || effect == MobEffects.JUMP_BOOST || effect == MobEffects.INVISIBILITY) {
            return vanillaDuration > 3600 ? 1800 : 900;
        }
        if (effect == MobEffects.RESISTANCE && vanillaDuration <= 800) {
            return amplifier > 0 ? 200 : vanillaDuration > 400 ? 600 : 300;
        }
        return vanillaDuration;
    }
}
