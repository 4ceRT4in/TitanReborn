package net.shirojr.titanfabric.item.custom;


import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.component.TooltipDisplay;
import net.shirojr.titanfabric.util.items.Anvilable;

import java.util.function.Consumer;

public class TitanFabricShieldItem extends ShieldItem implements Anvilable {

    private final int cooldown;

    public TitanFabricShieldItem(Properties settings, int cooldown, TagKey<Item> repairItems) {
        super(settings.enchantable(1).repairable(repairItems));
        this.cooldown = cooldown;
    }

    public int getCooldown() {
        return this.cooldown;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag type) {
        tooltip.accept(Component.translatable("tooltip.titanfabric.attribute.shieldCooldown", getCooldown()));
    }
}

