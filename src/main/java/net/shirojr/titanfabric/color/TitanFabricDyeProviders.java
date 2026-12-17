package net.shirojr.titanfabric.color;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.item.custom.misc.ParachuteItem;

import java.util.List;

public class TitanFabricDyeProviders {

    public static void applyExtendedTooltip(List<Component> tooltip, String translateKey) {
        String key = I18n.get(translateKey);
        for (String line : key.split("\\\\n")) {
            tooltip.add(Component.nullToEmpty(line));
        }
    }

    public static void applyColorTooltip(List<Component> tooltip, ItemStack stack) {
        var comp = stack.get(DataComponents.BASE_COLOR);
        if (comp != null) {
            for (DyeColor dyes : DyeColor.values()) {
                if (comp.getName().equals(dyes.getName())) {
                    tooltip.add(Component.translatable("tooltip.titanfabric.color." + dyes.getName()));
                    return;
                }
            }
        }

        if (stack.getItem() instanceof ParachuteItem) {
            tooltip.add(Component.translatable("tooltip.titanfabric.color.white"));
        }
    }

    public static String getColorFromNBT(ItemStack stack) {
        var comp = stack.get(DataComponents.BASE_COLOR);
        if (comp != null) {
            for (DyeColor dyes : DyeColor.values()) {
                if (comp.getName().equals(dyes.getName())) {
                    return dyes.getName();
                }
            }
        }
        return "white";
    }
}
