package net.shirojr.titanfabric.item.custom.sword;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.shirojr.titanfabric.item.custom.TitanFabricSwordItem;
import net.shirojr.titanfabric.util.SwordType;
import net.shirojr.titanfabric.util.VariationHolder;
import net.shirojr.titanfabric.util.effects.EffectHelper;
import net.shirojr.titanfabric.util.effects.WeaponEffect;
import net.shirojr.titanfabric.util.items.WeaponEffectCrafting;

import java.util.List;

public class DiamondSwordItem extends TitanFabricSwordItem implements WeaponEffectCrafting, VariationHolder {
    private final boolean registerBaseVersion;

    public DiamondSwordItem(boolean hasWeaponEffects, Tier toolMaterial, int attackDamage, float attackSpeed,
                            SwordType swordType, WeaponEffect baseEffect, Properties settings, boolean registerBaseVersion) {
        super(hasWeaponEffects, toolMaterial, attackDamage, attackSpeed, swordType, baseEffect, settings);
        this.registerBaseVersion = registerBaseVersion;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
        tooltip.add(Component.translatable("tooltip.titanfabric.diamond_sword"));
        super.appendHoverText(stack, context, tooltip, type);
    }

    @Override
    public List<ItemStack> getVariations() {
        return EffectHelper.generateSwordsStacks(this, registerBaseVersion);
    }
}
