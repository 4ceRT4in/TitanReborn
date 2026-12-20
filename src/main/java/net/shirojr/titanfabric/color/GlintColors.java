package net.shirojr.titanfabric.color;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.util.effects.ArmorPlateType;
import net.shirojr.titanfabric.util.effects.ArmorPlatingHelper;
import net.shirojr.titanfabric.util.effects.OverpoweredEnchantmentsHelper;
import org.jetbrains.annotations.Nullable;

public final class GlintColors {
    private GlintColors() {}

    @Nullable
    public static DyeColor forStack(ItemStack stack) {
        ArmorPlateType plating = ArmorPlatingHelper.getArmorPlatingType(stack);
        if (plating != null) {
            return switch (plating) {
                case CITRIN -> DyeColor.YELLOW;
                case DIAMOND -> DyeColor.BLUE;
                case EMBER -> DyeColor.RED;
                case NETHERITE -> DyeColor.BLACK;
                case LEGEND -> DyeColor.CYAN;
            };
        }
        return OverpoweredEnchantmentsHelper.isOverpowered(stack)
                || OverpoweredEnchantmentsHelper.isOverpoweredEnchantmentBook(stack)
                ? DyeColor.ORANGE : null;
    }
}
