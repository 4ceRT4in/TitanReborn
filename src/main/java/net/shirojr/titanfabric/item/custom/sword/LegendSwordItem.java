package net.shirojr.titanfabric.item.custom.sword;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.item.custom.material.TitanFabricToolMaterials;
import net.shirojr.titanfabric.item.custom.TitanFabricSwordItem;
import net.shirojr.titanfabric.util.SwordType;
import net.shirojr.titanfabric.util.VariationHolder;
import net.shirojr.titanfabric.util.effects.EffectHelper;

import java.util.List;

public class LegendSwordItem extends TitanFabricSwordItem implements VariationHolder {
    public LegendSwordItem(boolean hasWeaponEffects, TitanFabricToolMaterials toolMaterial, int attackDamage, float attackSpeed,
                           SwordType swordType, Item.Properties settings) {
        super(hasWeaponEffects, toolMaterial, attackDamage, attackSpeed, swordType, null, settings);
    }

    @Override
    public List<ItemStack> getVariations() {
        return EffectHelper.generateSwordsStacks(this, true);
    }
}
