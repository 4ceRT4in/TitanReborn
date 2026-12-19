package net.shirojr.titanfabric.util.items;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricGamerules;
import net.shirojr.titanfabric.item.custom.TitanFabricSwordItem;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class FireEnchantmentBanHelper {

    private FireEnchantmentBanHelper() {
        // utility class
    }

    public static boolean isFireEnchantmentBanEnabled(@Nullable Level world) {
        return world instanceof ServerLevel serverLevel
                && serverLevel.getGameRules().get(TitanFabricGamerules.DISABLE_FIRE_ENCHANTMENTS);
    }

    public static boolean isRestrictedCombatItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ItemTags.SWORDS) || stack.getItem() instanceof TitanFabricSwordItem
                || stack.getItem() instanceof BowItem;
    }

    public static boolean isFireEnchantment(Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.FLAME) || enchantment.is(Enchantments.FIRE_ASPECT);
    }

    public static boolean shouldRestrictGeneration(@Nullable Level world, ItemStack stack) {
        return isFireEnchantmentBanEnabled(world) && isRestrictedCombatItem(stack);
    }

    public static boolean shouldRestrictLootEnchantmentGeneration(@Nullable Level world, ItemStack stack) {
        return isFireEnchantmentBanEnabled(world) && (isRestrictedCombatItem(stack) || isLootBook(stack));
    }

    public static List<EnchantmentInstance> filterFireEnchantments(List<EnchantmentInstance> entries) {
        return entries.stream()
                .filter(entry -> !isFireEnchantment(entry.enchantment()))
                .toList();
    }

    public static boolean hasBlockedFireEnchantment(ItemStack stack) {
        ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
        if (hasBlockedFireEnchantment(enchantments)) return true;
        ItemEnchantments storedEnchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
        return hasBlockedFireEnchantment(storedEnchantments);
    }

    public static ItemStack getSanitizedCombatStackForEffects(@Nullable Level world, ItemStack original) {
        if (!isFireEnchantmentBanEnabled(world)) return original;
        if (!isRestrictedCombatItem(original)) return original;
        if (!hasBlockedFireEnchantment(original.get(DataComponents.ENCHANTMENTS))) return original;

        ItemStack sanitized = original.copy();
        stripFireEnchantments(sanitized);
        return sanitized;
    }

    public static ItemStack getSanitizedLootStack(@Nullable Level world, ItemStack original) {
        if (!isFireEnchantmentBanEnabled(world)) return original;
        if (!shouldSanitizeLootStack(original)) return original;
        if (original.is(Items.ENCHANTED_BOOK) && !hasStoredEnchantments(original)) {
            return original.transmuteCopy(Items.BOOK, original.getCount());
        }
        if (!hasBlockedFireEnchantment(original)) return original;

        ItemStack sanitized = original.copy();
        stripFireEnchantments(sanitized);
        if (sanitized.is(Items.ENCHANTED_BOOK) && !hasStoredEnchantments(sanitized)) {
            return sanitized.transmuteCopy(Items.BOOK, sanitized.getCount());
        }
        return sanitized;
    }

    public static boolean stripFireEnchantments(ItemStack stack) {
        if (!shouldSanitizeStack(stack)) return false;

        boolean changed = false;
        changed |= stripEnchantmentsComponent(stack, DataComponents.ENCHANTMENTS);
        changed |= stripEnchantmentsComponent(stack, DataComponents.STORED_ENCHANTMENTS);
        return changed;
    }

    private static boolean shouldSanitizeStack(ItemStack stack) {
        return stack.is(Items.ENCHANTED_BOOK) || isRestrictedCombatItem(stack);
    }

    private static boolean shouldSanitizeLootStack(ItemStack stack) {
        return shouldSanitizeStack(stack) || isLootBook(stack);
    }

    private static boolean isLootBook(ItemStack stack) {
        return stack.is(Items.BOOK) || stack.is(Items.ENCHANTED_BOOK);
    }

    private static boolean hasStoredEnchantments(ItemStack stack) {
        ItemEnchantments storedEnchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
        return storedEnchantments != null && !storedEnchantments.isEmpty();
    }

    private static boolean hasBlockedFireEnchantment(@Nullable ItemEnchantments component) {
        if (component == null || component.isEmpty()) return false;
        for (Holder<Enchantment> enchantment : component.keySet()) {
            if (isFireEnchantment(enchantment)) return true;
        }
        return false;
    }

    private static boolean stripEnchantmentsComponent(
            ItemStack stack,
            net.minecraft.core.component.DataComponentType<ItemEnchantments> componentType
    ) {
        ItemEnchantments component = stack.get(componentType);
        if (component == null || component.isEmpty()) return false;

        ItemEnchantments.Mutable builder = new ItemEnchantments.Mutable(component);
        int beforeSize = component.size();
        builder.removeIf(FireEnchantmentBanHelper::isFireEnchantment);
        ItemEnchantments updated = builder.toImmutable();
        if (updated.size() == beforeSize) return false;

        if (updated.isEmpty()) {
            stack.remove(componentType);
        } else {
            stack.set(componentType, updated);
        }
        return true;
    }
}
