package net.shirojr.titanfabric.item.custom.armor;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.shirojr.titanfabric.util.effects.ArmorPlateType;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ArmorPlatingItem extends Item {

    private final ArmorPlateType type;

    public ArmorPlatingItem(Properties settings, ArmorPlateType type) {
        super(settings);
        this.type = type;
    }

    public ArmorPlateType getPlateType() {
        return this.type;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
        super.appendHoverText(stack, context, tooltip, type);
        ArmorPlateType plateType = getPlateType();
        if (plateType != null) {
            switch (plateType) {
                case CITRIN:
                    tooltip.add(Component.translatable("tooltip.titanfabric.citrin_armor_plating"));
                    break;
                case DIAMOND:
                    tooltip.add(Component.translatable("tooltip.titanfabric.diamond_armor_plating"));
                    break;
                case NETHERITE:
                    tooltip.add(Component.translatable("tooltip.titanfabric.netherite_armor_plating"));
                    break;
                case LEGEND:
                    tooltip.add(Component.translatable("tooltip.titanfabric.legend_armor_plating"));
                    break;
                case EMBER:
                    tooltip.add(Component.translatable("tooltip.titanfabric.ember_armor_plating"));
                    break;
                default:
                    break;
            }
        }
    }
}
