package net.shirojr.titanfabric.util.effects;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class OverpoweredEnchantmentsHelper {

    public static int getSupportedOverpoweredLevel(Holder<Enchantment> enchantment) {
        int normalMaximum = getNormalMaximum(enchantment);
        return normalMaximum == Integer.MAX_VALUE ? -1 : normalMaximum + 1;
    }

    public static boolean isSupportedOverpoweredCombination(Holder<Enchantment> enchantment, int inputLevel, int resultLevel) {
        int supportedLevel = getSupportedOverpoweredLevel(enchantment);
        return supportedLevel == resultLevel && inputLevel == resultLevel - 1;
    }

    public static int getNormalMaximum(Holder<Enchantment> enchantment) {
        if (enchantment.is(Enchantments.SHARPNESS)
                || enchantment.is(Enchantments.POWER)) {
            return 5;
        }
        if (enchantment.is(Enchantments.PROTECTION)) {
            return 4;
        }
        return Integer.MAX_VALUE;
    }

    /** Caps every non-anvil generation path to the ordinary vanilla maximum. */
    public static ItemStack capGeneratedLevels(ItemStack stack) {
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        if (enchantments.isEmpty()) return stack;

        ItemEnchantments.Mutable builder = new ItemEnchantments.Mutable(enchantments);
        boolean changed = false;
        for (Holder<Enchantment> entry : enchantments.keySet()) {
            int level = enchantments.getLevel(entry);
            int maximum = getNormalMaximum(entry);
            if (level <= maximum) continue;
            builder.set(entry, maximum);
            changed = true;
        }
        if (changed) EnchantmentHelper.setEnchantments(stack, builder.toImmutable());
        return stack;
    }

    /**
     * A new overpowered level must be produced from two copies of the preceding level.
     * Existing overpowered levels may be transferred in the Netherite Anvil, and existing items may
     * still be renamed or repaired without losing the enchantment.
     */
    public static boolean isValidNetheriteAnvilCombination(ItemStack base, ItemStack sacrifice, ItemStack result) {
        ItemEnchantments resultEnchantments = getEffectiveEnchantments(result);
        ItemEnchantments baseEnchantments = getEffectiveEnchantments(base);
        ItemEnchantments sacrificeEnchantments = getEffectiveEnchantments(sacrifice);

        for (Holder<Enchantment> entry : resultEnchantments.keySet()) {
            int normalMaximum = getNormalMaximum(entry);
            int resultLevel = resultEnchantments.getLevel(entry);
            if (normalMaximum == Integer.MAX_VALUE || resultLevel <= normalMaximum) continue;

            int baseLevel = baseEnchantments.getLevel(entry);
            if (baseLevel >= resultLevel) continue;
            int sacrificeLevel = sacrificeEnchantments.getLevel(entry);
            boolean transfersExistingOverpoweredEnchantment = resultLevel == normalMaximum + 1
                    && sacrificeLevel == resultLevel;
            boolean combinesTwoNormalMaximums = baseLevel == sacrificeLevel
                    && isSupportedOverpoweredCombination(entry, baseLevel, resultLevel);
            if (!transfersExistingOverpoweredEnchantment && !combinesTwoNormalMaximums) {
                return false;
            }
        }
        return true;
    }

    private static ItemEnchantments getEffectiveEnchantments(ItemStack stack) {
        if (stack.getItem() instanceof EnchantedBookItem) {
            ItemEnchantments storedEnchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
            return storedEnchantments == null ? ItemEnchantments.EMPTY : storedEnchantments;
        }
        return EnchantmentHelper.getEnchantmentsForCrafting(stack);
    }

    public static boolean isOverpowered(ItemStack stack) {
        if (stack.isEnchanted()) {
            ItemEnchantments enchantments = stack.getEnchantments();
            for (Holder<Enchantment> enchantmentEntry : enchantments.keySet()) {
                Optional<ResourceKey<Enchantment>> keyOptional = enchantmentEntry.unwrapKey();
                if (keyOptional.isEmpty()) continue;

                ResourceKey<Enchantment> key = keyOptional.get();
                int level = enchantments.getLevel(enchantmentEntry);

                if ((key.equals(Enchantments.SHARPNESS) && level >= 6)
                        || (key.equals(Enchantments.PROTECTION) && level >= 5)
                        || (key.equals(Enchantments.POWER) && level >= 6)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isOverpoweredEnchantmentBook(ItemStack stack) {
        if (stack.getItem() instanceof EnchantedBookItem) {
            ItemEnchantments storedEnchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
            if (storedEnchantments != null) {
                for (Holder<Enchantment> enchantmentEntry : storedEnchantments.keySet()) {
                    Optional<ResourceKey<Enchantment>> keyOptional = enchantmentEntry.unwrapKey();
                    if (keyOptional.isEmpty()) continue;

                    ResourceKey<Enchantment> key = keyOptional.get();
                    int level = storedEnchantments.getLevel(enchantmentEntry);

                    if ((key.equals(Enchantments.SHARPNESS) && level >= 6)
                            || (key.equals(Enchantments.PROTECTION) && level >= 5)
                            || (key.equals(Enchantments.POWER) && level >= 6)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
