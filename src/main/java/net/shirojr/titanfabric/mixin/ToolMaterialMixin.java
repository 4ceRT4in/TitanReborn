package net.shirojr.titanfabric.mixin;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.entity.attribute.ExtendedEntityAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ToolMaterial.class)
public abstract class ToolMaterialMixin {
    @Unique
    private static final Identifier BASE_CRIT_MODIFIER_ID = TitanFabric.getId("base_crit_modifier");

    @Inject(method = "createSwordAttributes", at = @At("RETURN"), cancellable = true)
    private void titanfabric$addSwordCritModifier(float attackDamage, float attackSpeed,
                                                  CallbackInfoReturnable<ItemAttributeModifiers> cir) {
        cir.setReturnValue(cir.getReturnValue().withModifierAdded(
                ExtendedEntityAttributes.GENERIC_CRIT_MODIFIER,
                new AttributeModifier(BASE_CRIT_MODIFIER_ID, 1.2, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND
        ));
    }
}
