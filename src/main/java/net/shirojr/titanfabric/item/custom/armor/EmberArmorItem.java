package net.shirojr.titanfabric.item.custom.armor;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.shirojr.titanfabric.init.TitanFabricArmorMaterials;

import java.util.List;

public class EmberArmorItem extends ArmorItem {
    public EmberArmorItem(Type type, Properties settings) {
        super(TitanFabricArmorMaterials.EMBER.getRegistryEntry(), type,
                settings.durability(TitanFabricArmorMaterials.EMBER.getDurability(type)));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
        tooltip.add(Component.translatable("tooltip.titanfabric.netherArmor"));
        super.appendHoverText(stack, context, tooltip, type);
    }
}
