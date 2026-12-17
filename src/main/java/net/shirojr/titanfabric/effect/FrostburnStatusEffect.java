package net.shirojr.titanfabric.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.shirojr.titanfabric.cca.component.FrostburnComponent;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;

public class FrostburnStatusEffect extends MobEffect {

    public FrostburnStatusEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        if (entity.hasEffect(TitanFabricStatusEffects.IMMUNITY)) return;
        FrostburnComponent frostburnComponent = FrostburnComponent.get(entity);
        frostburnComponent.setFrostburnLimit(amplifier, true);
    }
}
