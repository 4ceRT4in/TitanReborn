package net.shirojr.titanfabric.item.custom;


import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.TooltipDisplay;
import net.shirojr.titanfabric.util.items.Anvilable;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class TitanFabricShieldItem extends ShieldItem implements Anvilable {

    private final int cooldown;

    public TitanFabricShieldItem(Properties settings, int cooldown, TagKey<Item> repairItems) {
        // ShieldItem itself no longer supplies blocking; mirror the vanilla
        // component after damage type tags have been bound.
        super(settings.enchantable(1).repairable(repairItems)
                .equippableUnswappable(EquipmentSlot.OFFHAND)
                .dispensed(DispenseBehaviorIds.EQUIPMENT)
                .delayedComponent(DataComponents.BLOCKS_ATTACKS, registries -> new BlocksAttacks(
                        0.25f, 1.0f,
                        List.of(new BlocksAttacks.DamageReduction(90.0f, Optional.empty(), 0.0f, 1.0f)),
                        new BlocksAttacks.ItemDamageFunction(3.0f, 1.0f, 1.0f),
                        Optional.of(registries.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                        Optional.of(SoundEvents.SHIELD_BLOCK), Optional.of(SoundEvents.SHIELD_BREAK)))
                .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK));
        this.cooldown = cooldown;
    }

    public int getCooldown() {
        return this.cooldown;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag type) {
        tooltip.accept(Component.translatable("tooltip.titanfabric.attribute.shieldCooldown", getCooldown()));
    }
}

