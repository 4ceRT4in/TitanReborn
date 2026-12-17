package net.shirojr.titanfabric.item.custom.armor;

import com.google.common.base.Suppliers;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Unbreakable;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.init.TitanFabricArmorMaterials;
import net.shirojr.titanfabric.util.items.Anvilable;

import java.util.List;
import java.util.function.Supplier;

public class LegendArmorItem extends ArmorItem implements Anvilable {
    private final float extraHealth;
    private final Supplier<ItemAttributeModifiers> attributeModifiers;

    public LegendArmorItem(Type type, Properties settings, float extraHealth) {
        super(TitanFabricArmorMaterials.LEGEND.getRegistryEntry(), type,
                settings.durability(TitanFabricArmorMaterials.LEGEND.getDurability(type))
                        .component(DataComponents.UNBREAKABLE, new Unbreakable(true))
        );
        this.extraHealth = extraHealth;

        this.attributeModifiers = Suppliers.memoize(() -> {
            Identifier identifier = TitanFabric.getId("armor." + getEquipmentSlot().getName());
            ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
            EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(this.getEquipmentSlot());

            builder.add(Attributes.MAX_HEALTH, new AttributeModifier(identifier, this.getExtraValue(), AttributeModifier.Operation.ADD_VALUE), slot);
            builder.add(Attributes.ARMOR, new AttributeModifier(identifier, this.getDefense(), AttributeModifier.Operation.ADD_VALUE), slot);
            builder.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(identifier, this.getToughness(), AttributeModifier.Operation.ADD_VALUE), slot);
            return builder.build();
        });
    }

    public float getExtraValue() {
        return extraHealth;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        return this.attributeModifiers.get();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
        tooltip.add(Component.translatable("tooltip.titanfabric.legendArmorHealth", this.getExtraValue()).withStyle(ChatFormatting.DARK_PURPLE));
        super.appendHoverText(stack, context, tooltip, type);
    }
}
