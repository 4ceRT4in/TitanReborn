package net.shirojr.titanfabric.item.custom;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.entity.TitanFabricArrowEntity;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.util.LoggerUtil;
import net.shirojr.titanfabric.util.VariationHolder;
import net.shirojr.titanfabric.util.effects.EffectHelper;
import net.shirojr.titanfabric.util.effects.WeaponEffect;
import net.shirojr.titanfabric.util.effects.WeaponEffectData;
import net.shirojr.titanfabric.util.effects.WeaponEffectType;
import net.shirojr.titanfabric.util.items.WeaponEffectCrafting;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public class TitanFabricArrowItem extends ArrowItem implements WeaponEffectCrafting, VariationHolder {

    public TitanFabricArrowItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public List<WeaponEffect> supportedEffects() {
        return Arrays.stream(WeaponEffect.values()).toList();
    }

    @Override
    public Component getName(ItemStack stack) {
        var data = stack.get(TitanFabricDataComponents.WEAPON_EFFECTS);
        if (data == null) return super.getName(stack);
        WeaponEffect weaponEffect = null;
        for (WeaponEffectData entry : data) {
            if (!entry.type().equals(WeaponEffectType.INNATE_EFFECT)) continue;
            weaponEffect = entry.weaponEffect();
            break;
        }
        if (weaponEffect == null) return super.getName(stack);
        return switch (weaponEffect) {
            case BLIND -> Component.translatable("item.titanfabric.blindness_arrow");
            case FIRE -> Component.translatable("item.titanfabric.fire_arrow");
            case POISON -> Component.translatable("item.titanfabric.poison_arrow");
            case WEAK -> Component.translatable("item.titanfabric.weakness_arrow");
            case WITHER -> Component.translatable("item.titanfabric.wither_arrow");
            default -> {
                LoggerUtil.devLogger("couldn't find weapon effect for arrow", true, null);
                yield Component.translatable("item.titanfabric.arrow");
            }
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag type) {
        HashSet<WeaponEffectData> data = stack.get(TitanFabricDataComponents.WEAPON_EFFECTS);
        if (data == null) {
            super.appendHoverText(stack, context, display, tooltip, type);
            return;
        }
        WeaponEffect weaponEffect = null;
        for (WeaponEffectData entry : data) {
            if (!entry.type().equals(WeaponEffectType.INNATE_EFFECT)) continue;
            weaponEffect = entry.weaponEffect();
            break;
        }
        if (weaponEffect == null) {
            super.appendHoverText(stack, context, display, tooltip, type);
            return;
        }
        String tooltipPrefix = "tooltip.titanfabric.";
        switch (weaponEffect) {
            case BLIND -> tooltipPrefix = tooltipPrefix + "blindnessArrowEffect";
            case FIRE -> tooltipPrefix = tooltipPrefix + "fireArrowEffect";
            case POISON -> tooltipPrefix = tooltipPrefix + "poisonArrowEffect";
            case WEAK -> tooltipPrefix = tooltipPrefix + "weaknessArrowEffect";
            case WITHER -> tooltipPrefix = tooltipPrefix + "witherArrowEffect";
        }
        tooltip.accept(Component.translatable(tooltipPrefix));
        super.appendHoverText(stack, context, display, tooltip, type);
    }

    @Override
    public AbstractArrow createArrow(Level world, ItemStack stack, LivingEntity shooter, @Nullable ItemStack shotFrom) {
        var comp = stack.get(TitanFabricDataComponents.WEAPON_EFFECTS);
        if(comp == null) return super.createArrow(world, stack, shooter, shotFrom);
        WeaponEffect weaponEffect = null;
        for (WeaponEffectData entry : comp) {
            if (!entry.type().equals(WeaponEffectType.INNATE_EFFECT)) continue;
            weaponEffect = entry.weaponEffect();
            break;
        }
        if(weaponEffect == null) return super.createArrow(world, stack, shooter, shotFrom);
        return new TitanFabricArrowEntity(world, shooter, weaponEffect, stack);
    }

    @Override
    public List<ItemStack> getVariations() {
        return EffectHelper.generateArrowStacks(this, false);
    }
}
