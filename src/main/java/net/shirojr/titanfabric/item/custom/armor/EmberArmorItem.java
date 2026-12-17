package net.shirojr.titanfabric.item.custom.armor;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import net.shirojr.titanfabric.init.TitanFabricArmorMaterials;

import java.util.function.Consumer;

public class EmberArmorItem extends Item {
    public EmberArmorItem(ArmorType type, Properties settings) {
        super(settings.humanoidArmor(TitanFabricArmorMaterials.EMBER.material(), type)
                .durability(TitanFabricArmorMaterials.EMBER.getDurability(type)));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag type) {
        tooltip.accept(Component.translatable("tooltip.titanfabric.netherArmor"));
        super.appendHoverText(stack, context, display, tooltip, type);
    }
}
