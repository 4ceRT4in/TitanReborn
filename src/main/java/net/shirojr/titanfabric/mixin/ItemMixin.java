package net.shirojr.titanfabric.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.Equippable;
import net.shirojr.titanfabric.util.effects.ArmorPlateType;
import net.shirojr.titanfabric.util.effects.ArmorPlatingHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(Item.class)
public abstract class ItemMixin {
    @Inject(method = "appendHoverText", at = @At("TAIL"))
    private void titanfabric$appendTooltip(ItemStack stack, Item.TooltipContext context,
                                           TooltipDisplay display, Consumer<Component> tooltip,
                                           TooltipFlag type, CallbackInfo ci) {
        if (stack.is(Items.SHIELD)) {
            tooltip.accept(Component.translatable("tooltip.titanfabric.attribute.shieldCooldown", "5"));
        }

        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && switch (equippable.slot()) {
            case HEAD, CHEST, LEGS, FEET -> true;
            default -> false;
        }) {
            if (stack.is(Items.NETHERITE_HELMET) || stack.is(Items.NETHERITE_CHESTPLATE)
                    || stack.is(Items.NETHERITE_LEGGINGS) || stack.is(Items.NETHERITE_BOOTS)) {
                tooltip.accept(Component.translatable("tooltip.titanfabric.netherite_effect"));
            }
            if (stack.is(Items.DIAMOND_HELMET) || stack.is(Items.DIAMOND_CHESTPLATE)
                    || stack.is(Items.DIAMOND_LEGGINGS) || stack.is(Items.DIAMOND_BOOTS)) {
                tooltip.accept(Component.translatable("tooltip.titanfabric.diamondArmor"));
            }
            ArmorPlateType plateType = ArmorPlatingHelper.getArmorPlatingType(stack);
            if (plateType != null) {
                String key = switch (plateType) {
                    case CITRIN -> "citrin";
                    case DIAMOND -> "diamond";
                    case NETHERITE -> "netherite";
                    case LEGEND -> "legend";
                    case EMBER -> "ember";
                };
                tooltip.accept(Component.translatable("tooltip.titanfabric." + key + "_armor_plating_equipped"));
            }
        }

        if (stack.is(Items.DIAMOND_SWORD)) {
            tooltip.accept(Component.translatable("tooltip.titanfabric.diamond_sword"));
        }
    }
}
