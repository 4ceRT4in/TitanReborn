package net.shirojr.titanfabric.item.custom.misc;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.cca.component.DiamondAbsorptionComponent;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;
import net.shirojr.titanfabric.util.effects.DiamondAbsorptionHelper;

public class DiamondAppleItem extends Item {
    private static final int REGENERATION_DURATION = 100;
    private static final int REGENERATION_AMPLIFIER = 1;

    private final int diamondAbsorptionAmplifier;
    private final int diamondAbsorptionDuration;

    public DiamondAppleItem(Properties settings, int diamondAbsorptionAmplifier, int diamondAbsorptionDuration) {
        super(settings);
        this.diamondAbsorptionAmplifier = diamondAbsorptionAmplifier;
        this.diamondAbsorptionDuration = diamondAbsorptionDuration;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        consumeFood(world, user, stack);

        if (!world.isClientSide()) {
            applyDiamondAbsorption(user, this.diamondAbsorptionAmplifier, this.diamondAbsorptionDuration);
            user.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGENERATION_DURATION, REGENERATION_AMPLIFIER));
        }

        stack.consume(1, user);
        return stack;
    }

    protected void consumeFood(Level world, LivingEntity user, ItemStack stack) {
        FoodProperties foodComponent = stack.get(DataComponents.FOOD);
        if (foodComponent == null) return;
        foodComponent.onConsume(world, user, stack.copy(), stack.get(DataComponents.CONSUMABLE));
    }

    protected void applyDiamondAbsorption(LivingEntity user, int amplifier, int duration) {
        user.addEffect(new MobEffectInstance(TitanFabricStatusEffects.DIAMOND_ABSORPTION, duration, amplifier));
        DiamondAbsorptionHelper.applyMaxAbsorptionModifier(user, amplifier);

        float targetAbsorption = DiamondAbsorptionHelper.getAbsorptionAmount(amplifier);
        user.setAbsorptionAmount(Math.max(user.getAbsorptionAmount(), targetAbsorption));
        DiamondAbsorptionComponent component = DiamondAbsorptionComponent.get(user);
        float effectAmount = Math.min(user.getAbsorptionAmount(), targetAbsorption);
        component.setDiamondAbsorptionAmount(effectAmount, true);
        component.setEffectAbsorptionAmount(effectAmount, true);
    }
}
