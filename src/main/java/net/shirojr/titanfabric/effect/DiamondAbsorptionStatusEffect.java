package net.shirojr.titanfabric.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.shirojr.titanfabric.util.effects.DiamondAbsorptionHelper;

public class DiamondAbsorptionStatusEffect extends MobEffect {
    public DiamondAbsorptionStatusEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public void addAttributeModifiers(AttributeMap attributeContainer, int amplifier) {
        super.addAttributeModifiers(attributeContainer, amplifier);
        DiamondAbsorptionHelper.applyMaxAbsorptionModifier(attributeContainer, DiamondAbsorptionHelper.getAbsorptionAmount(amplifier));
    }
}
