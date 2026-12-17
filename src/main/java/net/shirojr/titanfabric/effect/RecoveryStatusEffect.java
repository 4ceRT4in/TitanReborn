package net.shirojr.titanfabric.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.shirojr.titanfabric.util.effects.RecoveryProfile;

public class RecoveryStatusEffect extends MobEffect {
    private final RecoveryProfile profile;

    public RecoveryStatusEffect(MobEffectCategory category, int color, RecoveryProfile profile) {
        super(category, color);
        this.profile = profile;
    }

    public RecoveryProfile getProfile() {
        return profile;
    }
}
