package net.shirojr.titanfabric.item.custom.armor;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.util.Unit;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.init.TitanFabricArmorMaterials;
import net.shirojr.titanfabric.util.items.Anvilable;

import java.util.function.Consumer;

public class LegendArmorItem extends Item implements Anvilable {
    private final float extraHealth;

    public LegendArmorItem(ArmorType type, Properties settings, float extraHealth) {
        super(settings.humanoidArmor(TitanFabricArmorMaterials.LEGEND.material(), type)
                .enchantable(TitanFabricArmorMaterials.LEGEND.material().enchantmentValue())
                .attributes(attributes(type, extraHealth))
                .component(DataComponents.UNBREAKABLE, Unit.INSTANCE));
        this.extraHealth = extraHealth;
    }

    private static ItemAttributeModifiers attributes(ArmorType type, float extraHealth) {
        Identifier identifier = TitanFabric.getId("armor." + type.getSlot().getName());
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(type.getSlot());
        return TitanFabricArmorMaterials.LEGEND.material().createAttributes(type)
                .withModifierAdded(Attributes.MAX_HEALTH,
                        new AttributeModifier(identifier, extraHealth, AttributeModifier.Operation.ADD_VALUE), slot);
    }

    public float getExtraValue() {
        return extraHealth;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag type) {
        tooltip.accept(Component.translatable("tooltip.titanfabric.legendArmorHealth", this.getExtraValue()).withStyle(ChatFormatting.DARK_PURPLE));
        super.appendHoverText(stack, context, display, tooltip, type);
    }
}
