package net.shirojr.titanfabric.mixin;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.entity.attribute.ExtendedEntityAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SwordItem.class)
public abstract class SwordItemMixin extends TieredItem {
    @Unique
    private static final Identifier BASE_CRIT_MODIFIER_ID = TitanFabric.getId("base_crit_modifier");

    public SwordItemMixin(Tier material, Properties settings) {
        super(material, settings);
    }

    @Inject(method = "createAttributeModifiers", at = @At("RETURN"), cancellable = true)
    private static void createAttributeModifiers(Tier material, int baseAttackDamage, float attackSpeed, CallbackInfoReturnable<ItemAttributeModifiers> cir) {
        ItemAttributeModifiers original = cir.getReturnValue();
        ItemAttributeModifiers result = original.withModifierAdded(
                ExtendedEntityAttributes.GENERIC_CRIT_MODIFIER,
                new AttributeModifier(BASE_CRIT_MODIFIER_ID, 1.2, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND
        );
        cir.setReturnValue(result);

    }
}
