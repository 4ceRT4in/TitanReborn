package net.shirojr.titanfabric.item.custom;


import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.shirojr.titanfabric.util.items.Anvilable;

import java.util.List;

public class TitanFabricShieldItem extends ShieldItem implements Anvilable {

    private final Item[] repairItems;
    private final int cooldown;

    public TitanFabricShieldItem(Properties settings, int cooldown, Item... repairItems) {
        super(settings);
        this.cooldown = cooldown;
        this.repairItems = repairItems;
    }

    public int getCooldown() {
        return this.cooldown;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
        tooltip.add(Component.translatable("tooltip.titanfabric.attribute.shieldCooldown", getCooldown()));
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) {
        for (Item repairItem : repairItems) {
            if (ingredient.getItem() == repairItem) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }
}

