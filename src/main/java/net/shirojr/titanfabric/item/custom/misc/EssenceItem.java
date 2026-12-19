package net.shirojr.titanfabric.item.custom.misc;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.util.VariationHolder;
import net.shirojr.titanfabric.util.effects.EffectHelper;
import net.shirojr.titanfabric.util.effects.WeaponEffect;
import net.shirojr.titanfabric.util.effects.WeaponEffectData;
import net.shirojr.titanfabric.util.effects.WeaponEffectType;
import net.shirojr.titanfabric.util.items.WeaponEffectCrafting;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class EssenceItem extends Item implements WeaponEffectCrafting, VariationHolder {
    public EssenceItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        stack.set(TitanFabricDataComponents.WEAPON_EFFECT, WeaponEffect.POISON);
        return stack;
    }

    public ItemStack withEffect(WeaponEffect effect) {
        ItemStack defaultStack = getDefaultInstance();
        HashSet<WeaponEffectData> effects = new HashSet<>();
        effects.add(new WeaponEffectData(WeaponEffectType.INNATE_EFFECT, effect, 1));
        defaultStack.set(TitanFabricDataComponents.WEAPON_EFFECTS, effects);
        return defaultStack;
    }

    @Override
    public Component getName(ItemStack stack) {
        Optional<WeaponEffectData> data = WeaponEffectData.get(stack, WeaponEffectType.INNATE_EFFECT);
        if (data.isEmpty() || data.get().weaponEffect() == null) return super.getName(stack);
        return switch (data.get().weaponEffect()) {
            case BLIND -> Component.translatable("item.titanfabric.blindness_essence");
            case FIRE -> Component.translatable("item.titanfabric.fire_essence");
            case POISON -> Component.translatable("item.titanfabric.poison_essence");
            case WEAK -> Component.translatable("item.titanfabric.weakness_essence");
            case WITHER -> Component.translatable("item.titanfabric.wither_essence");
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag type) {
        Optional<WeaponEffectData> data = WeaponEffectData.get(stack, WeaponEffectType.INNATE_EFFECT);
        if (data.isPresent() && data.get().weaponEffect() != null) {
            String tooltipPrefix = "tooltip.titanfabric.";
            switch (data.get().weaponEffect()) {
                case BLIND -> tooltipPrefix = tooltipPrefix + "blindnessEssenceItem";
                case FIRE -> tooltipPrefix = tooltipPrefix + "fireEssenceItem";
                case POISON -> tooltipPrefix = tooltipPrefix + "poisonEssenceItem";
                case WEAK -> tooltipPrefix = tooltipPrefix + "weaknessEssenceItem";
                case WITHER -> tooltipPrefix = tooltipPrefix + "witherEssenceItem";
            }
            tooltip.accept(Component.translatable(tooltipPrefix));
        }
        super.appendHoverText(stack, context, display, tooltip, type);
    }

    @Override
    public List<ItemStack> getVariations() {
        return EffectHelper.generateEssenceStacks(this, false);
    }
}
