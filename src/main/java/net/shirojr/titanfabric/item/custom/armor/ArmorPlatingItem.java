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
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag type) {
        super.appendHoverText(stack, context, display, tooltip, type);
        ArmorPlateType plateType = getPlateType();
        if (plateType != null) {
            switch (plateType) {
                case CITRIN:
                    tooltip.accept(Component.translatable("tooltip.titanfabric.citrin_armor_plating"));
                    break;
                case DIAMOND:
                    tooltip.accept(Component.translatable("tooltip.titanfabric.diamond_armor_plating"));
                    break;
                case NETHERITE:
                    tooltip.accept(Component.translatable("tooltip.titanfabric.netherite_armor_plating"));
                    break;
                case LEGEND:
                    tooltip.accept(Component.translatable("tooltip.titanfabric.legend_armor_plating"));
                    break;
                case EMBER:
                    tooltip.accept(Component.translatable("tooltip.titanfabric.ember_armor_plating"));
                    break;
                default:
                    break;
            }
        }
    }
}
