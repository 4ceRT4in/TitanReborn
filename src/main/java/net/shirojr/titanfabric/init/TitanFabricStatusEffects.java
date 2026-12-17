package net.shirojr.titanfabric.init;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.effect.DiamondAbsorptionStatusEffect;
import net.shirojr.titanfabric.effect.FrostburnStatusEffect;
import net.shirojr.titanfabric.effect.ImmunityEffect;
import net.shirojr.titanfabric.effect.IndestructibileStatusEffect;
import net.shirojr.titanfabric.effect.RecoveryStatusEffect;
import net.shirojr.titanfabric.effect.SafeFallingStatusEffect;
import net.shirojr.titanfabric.util.effects.RecoveryProfile;

public interface TitanFabricStatusEffects {
    Holder<MobEffect> INDESTRUCTIBILITY = registerStatusEffect(
            "indestructibility",
            new IndestructibileStatusEffect(MobEffectCategory.BENEFICIAL, 0x8379E0)
    );
    Holder<MobEffect> FROSTBURN = registerStatusEffect(
            "frostburn",
            new FrostburnStatusEffect(MobEffectCategory.HARMFUL, 0x9DBFE8)
    );
    Holder<MobEffect> IMMUNITY = registerStatusEffect(
            "immunity",
            new ImmunityEffect(MobEffectCategory.BENEFICIAL, 0xC3FF00)
    );
    Holder<MobEffect> SAFE_FALLING = registerStatusEffect(
            "safe_falling",
            new SafeFallingStatusEffect(MobEffectCategory.BENEFICIAL, 0x34ABEB)
    );
    Holder<MobEffect> DIAMOND_ABSORPTION = registerStatusEffect(
            "diamond_absorption",
            new DiamondAbsorptionStatusEffect(MobEffectCategory.BENEFICIAL, 0x4ACBFF)
    );
    Holder<MobEffect> RECOVERY = registerStatusEffect(
            "recovery",
            new RecoveryStatusEffect(MobEffectCategory.BENEFICIAL, 0xDF7536, RecoveryProfile.BASE)
    );
    Holder<MobEffect> STRONG_RECOVERY = registerStatusEffect(
            "strong_recovery",
            new RecoveryStatusEffect(MobEffectCategory.BENEFICIAL, 0x9C4130, RecoveryProfile.STRONG)
    );
    Holder<MobEffect> LONG_RECOVERY = registerStatusEffect(
            "long_recovery",
            new RecoveryStatusEffect(MobEffectCategory.BENEFICIAL, 0xC77A5E, RecoveryProfile.LONG)
    );
    Holder<MobEffect> STRONG_WEAKNESS = registerStatusEffect(
            "strong_weakness",
            new MobEffect(MobEffectCategory.HARMFUL, 0x484D48) {}
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE, Identifier.fromNamespaceAndPath("titanfabric", "effect.strong_weakness"), -6.0, AttributeModifier.Operation.ADD_VALUE)
    );

    private static Holder<MobEffect> registerStatusEffect(String name, MobEffect statusEffect) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, TitanFabric.getId(name), statusEffect);
    }

    static void initialize() {
        // static initialisation
    }
}
