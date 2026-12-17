package net.shirojr.titanfabric.item.custom.sword;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.shirojr.titanfabric.item.custom.material.TitanFabricToolMaterials;
import java.util.function.Consumer;
import net.shirojr.titanfabric.item.custom.TitanFabricSwordItem;
import net.shirojr.titanfabric.util.SwordType;
import net.shirojr.titanfabric.util.VariationHolder;
import net.shirojr.titanfabric.util.effects.EffectHelper;
import net.shirojr.titanfabric.util.effects.WeaponEffect;

import java.util.List;

public class CitrinSwordItem extends TitanFabricSwordItem implements VariationHolder {
    public CitrinSwordItem(boolean hasWeaponEffects, TitanFabricToolMaterials toolMaterial, int attackDamage, float attackSpeed,
                           SwordType swordType, Item.Properties settings) {
        super(hasWeaponEffects, toolMaterial, attackDamage, attackSpeed, swordType, WeaponEffect.POISON, settings);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag type) {
        tooltip.accept(Component.translatable("tooltip.titanfabric.citrinSword"));
        super.appendHoverText(stack, context, display, tooltip, type);
    }

    @Override
    public List<ItemStack> getVariations() {
        return EffectHelper.generateSwordsStacks(this, true);
    }
}
