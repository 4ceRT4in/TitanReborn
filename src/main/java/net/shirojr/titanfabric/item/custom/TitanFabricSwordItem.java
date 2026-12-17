package net.shirojr.titanfabric.item.custom;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.entity.attribute.ExtendedEntityAttributes;
import net.shirojr.titanfabric.util.SwordType;
import net.shirojr.titanfabric.util.effects.EffectHelper;
import net.shirojr.titanfabric.util.effects.WeaponEffect;
import net.shirojr.titanfabric.util.effects.WeaponEffectData;
import net.shirojr.titanfabric.util.effects.WeaponEffectType;
import net.shirojr.titanfabric.util.items.Anvilable;
import net.shirojr.titanfabric.util.items.ToolTipHelper;
import net.shirojr.titanfabric.util.items.WeaponEffectCrafting;
import net.shirojr.titanfabric.item.custom.material.TitanFabricToolMaterials;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;

public class TitanFabricSwordItem extends Item implements WeaponEffectCrafting, Anvilable {
    protected final boolean canHaveWeaponEffects;
    private final WeaponEffect baseEffect;
    private final SwordType swordType;
    private static final Identifier BASE_CRIT_MODIFIER_ID = TitanFabric.getId("base_crit_modifier");

    public TitanFabricSwordItem(boolean canHaveWeaponEffects, TitanFabricToolMaterials toolMaterial, int attackDamage,
                                float attackSpeed, SwordType swordType, WeaponEffect baseEffect, Item.Properties settings) {
        super(settings.sword(toolMaterial.toToolMaterial(), attackDamage, attackSpeed)
                .attributes(createAttributeModifiers(toolMaterial, attackDamage, attackSpeed, swordType.getCritMultiplier())));
        this.canHaveWeaponEffects = canHaveWeaponEffects;
        this.baseEffect = baseEffect;
        this.swordType = swordType;
    }

    public static ItemAttributeModifiers createAttributeModifiers(TitanFabricToolMaterials material, int baseAttackDamage, float attackSpeed, float critModifier) {
        return ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, (double)((float)baseAttackDamage + material.getAttackDamageBonus()), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, (double)attackSpeed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(ExtendedEntityAttributes.GENERIC_CRIT_MODIFIER,
                        new AttributeModifier(BASE_CRIT_MODIFIER_ID, critModifier, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND).build();
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        if (this.getBaseEffect() != null) {
            EffectHelper.applyEffectToStack(stack, this.getBaseEffect(), false);
        }
        return stack;
    }

    public boolean canHaveWeaponEffects() {
        return this.canHaveWeaponEffects;
    }

    public float getCritMultiplier() {
        return this.swordType.getCritMultiplier();
    }

    public int getCooldownTicks() {
        return this.swordType.getCooldownTicks();
    }

    @Nullable
    @Override
    public WeaponEffectData getBaseEffect() {
        if (this.baseEffect == null) return null;
        return new WeaponEffectData(WeaponEffectType.INNATE_EFFECT, this.baseEffect, 2);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag type) {
        List<Component> lines = new ArrayList<>();
        ToolTipHelper.appendSwordToolTip(lines, stack);
        lines.forEach(tooltip);
        super.appendHoverText(stack, context, display, tooltip, type);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        EffectHelper.applyWeaponEffectsOnTarget(target.level(), stack, target);
        super.hurtEnemy(stack, target, attacker);
    }

    public SwordType getSwordType() {
        return this.swordType;
    }
}
