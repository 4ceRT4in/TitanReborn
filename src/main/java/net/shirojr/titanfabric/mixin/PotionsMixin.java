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
            at = @At(value = "INVOKE", target = "Lnet/minecraft/potion/Potions;register(Ljava/lang/String;Lnet/minecraft/potion/Potion;)Lnet/minecraft/registry/entry/RegistryEntry;"),
            index = 1
    )
    private static Potion titanfabric$rebalancePotionDuration(Potion potion) {
        boolean turtleMaster = potion.getEffects().stream()
                .anyMatch(effect -> effect.getEffect() == MobEffects.MOVEMENT_SLOWDOWN)
                && potion.getEffects().stream()
                .anyMatch(effect -> effect.getEffect() == MobEffects.DAMAGE_RESISTANCE);
        if (turtleMaster) {
            MobEffectInstance slowness = potion.getEffects().stream()
                    .filter(effect -> effect.getEffect() == MobEffects.MOVEMENT_SLOWDOWN)
                    .findFirst().orElseThrow();
            boolean strong = slowness.getAmplifier() >= 5;
            boolean extended = !strong && slowness.getDuration() > 400;
            for (MobEffectInstance effect : potion.getEffects()) {
                int duration;
                if (effect.getEffect() == MobEffects.MOVEMENT_SLOWDOWN) {
                    duration = strong ? 300 : extended ? 600 : 400;
                } else if (effect.getEffect() == MobEffects.DAMAGE_RESISTANCE) {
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
        if (effect == MobEffects.DAMAGE_BOOST || effect == MobEffects.MOVEMENT_SPEED || effect == MobEffects.FIRE_RESISTANCE) {
            return amplifier > 0 ? 900 : vanillaDuration > 3600 ? 7200 : 3600;
        }
        if (effect == MobEffects.WEAKNESS || effect == MobEffects.MOVEMENT_SLOWDOWN) {
            return amplifier > 0 ? 300 : vanillaDuration > 1800 ? 3600 : 1800;
        }
        if (effect == MobEffects.POISON || effect == MobEffects.REGENERATION) {
            return amplifier > 0 ? 300 : vanillaDuration > 900 ? 1200 : 600;
        }
        if (effect == MobEffects.NIGHT_VISION || effect == MobEffects.WATER_BREATHING || effect == MobEffects.SLOW_FALLING
                || effect == MobEffects.JUMP || effect == MobEffects.INVISIBILITY) {
            return vanillaDuration > 3600 ? 1800 : 900;
        }
        if (effect == MobEffects.DAMAGE_RESISTANCE && vanillaDuration <= 800) {
            return amplifier > 0 ? 200 : vanillaDuration > 400 ? 600 : 300;
        }
        return vanillaDuration;
    }
}
