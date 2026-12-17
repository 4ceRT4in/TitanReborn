package net.shirojr.titanfabric.util.effects;

import com.google.common.collect.Iterables;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.item.custom.TitanFabricSwordItem;
import net.shirojr.titanfabric.util.LoggerUtil;
import net.shirojr.titanfabric.util.items.WeaponEffectCrafting;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Helper class for TitanFabric {@linkplain WeaponEffect}
 */
public final class EffectHelper {
    private EffectHelper() {
        // private constructor to avoid instantiating this utility class
    }

    /**
     * Returns {@linkplain WeaponEffect TitanFabric WeaponEffect} strength. It does not translate directly to StatusEffect's amplifier!<br><br>
     * Used for StatusEffect duration and amplifier calculation
     *
     * @return Strength of the Weapon Effect
     */
    public static int getEffectStrength(ItemStack itemStack, WeaponEffectType type) {
        HashSet<WeaponEffectData> effectSet = itemStack.get(TitanFabricDataComponents.WEAPON_EFFECTS);
        if (effectSet == null) return -1;
        for (WeaponEffectData entry : effectSet) {
            if (!entry.type().equals(type)) continue;
            return entry.strength();
        }
        return -1;
    }

    public static int getColor(WeaponEffect weaponEffect) {
        Holder<MobEffect> effect = weaponEffect.getOutputEffect();
        if (effect == null) return -1;
        return effect.value().getColor();
    }

    /**
     * Sets the valid {@linkplain WeaponEffectData TitanFabric WeaponEffectData}. This will overwrite old
     * {@linkplain WeaponEffectData TitanFabric WeaponEffectData} on the stack!
     */
    public static ItemStack getStackWithEffects(ItemStack itemStack, List<WeaponEffectData> effectDataList, boolean overwrite) {
        if (itemStack.getItem() instanceof TitanFabricSwordItem titanFabricSwordItem) {
            if (!titanFabricSwordItem.canHaveWeaponEffects()) return itemStack;
        }
        if (!(itemStack.getItem() instanceof WeaponEffectCrafting weaponEffectHandler)) {
            return itemStack;
        }
        HashSet<WeaponEffectData> candidates = new HashSet<>(effectDataList);
        if (!overwrite) {
            HashSet<WeaponEffectData> originalEffects = itemStack.get(TitanFabricDataComponents.WEAPON_EFFECTS);
            if (originalEffects != null) {
                candidates.addAll(originalEffects);
            }
        }
        HashSet<WeaponEffectData> validEffects = new HashSet<>();
        for (WeaponEffectData entry : candidates) {
            if (entry == null || entry.weaponEffect() == null) continue;
            if (!weaponEffectHandler.supportedEffects().contains(entry.weaponEffect())) continue;
            validEffects.add(entry);
        }
        if (validEffects.isEmpty()) {
            itemStack.remove(TitanFabricDataComponents.WEAPON_EFFECTS);
        } else {
            itemStack.set(TitanFabricDataComponents.WEAPON_EFFECTS, validEffects);
        }
        return itemStack;
    }

    public static ItemStack applyEffectToStack(ItemStack itemStack, WeaponEffectData effectData, boolean overwrite) {
        return getStackWithEffects(itemStack, List.of(effectData), overwrite);
    }

    public static boolean hasWeaponEffects(ItemStack itemStack) {
        HashSet<WeaponEffectData> effects = itemStack.get(TitanFabricDataComponents.WEAPON_EFFECTS);
        return effects != null && !effects.isEmpty();
    }

    public static boolean hasAdditionalWeaponEffects(ItemStack itemStack) {
        HashSet<WeaponEffectData> effects = itemStack.get(TitanFabricDataComponents.WEAPON_EFFECTS);
        if (effects == null || effects.isEmpty()) return false;
        return effects.stream().anyMatch(entry -> entry.type().equals(WeaponEffectType.ADDITIONAL_EFFECT));
    }

    public static void removeAdditionalEffectsFromStack(ItemStack itemStack) {
        HashSet<WeaponEffectData> effects = itemStack.get(TitanFabricDataComponents.WEAPON_EFFECTS);
        if (effects == null || effects.isEmpty()) return;
        HashSet<WeaponEffectData> filteredEffects = new HashSet<>(
                effects.stream()
                        .filter(entry -> entry.type().equals(WeaponEffectType.INNATE_EFFECT))
                        .toList()
        );
        if (filteredEffects.isEmpty()) {
            itemStack.remove(TitanFabricDataComponents.WEAPON_EFFECTS);
        } else {
            itemStack.set(TitanFabricDataComponents.WEAPON_EFFECTS, filteredEffects);
        }
    }

    public static ItemStack createStackWithoutAdditionalEffects(ItemStack itemStack) {
        ItemStack output = itemStack.is(TitanFabricItems.DIAMOND_SWORD)
                ? itemStack.transmuteCopy(Items.DIAMOND_SWORD, itemStack.getCount())
                : itemStack.copy();
        removeAdditionalEffectsFromStack(output);
        return output;
    }

    public static void removeEffectsFromStack(ItemStack itemStack) {
        if (!itemStack.has(TitanFabricDataComponents.WEAPON_EFFECTS)) return;
        itemStack.remove(TitanFabricDataComponents.WEAPON_EFFECTS);
    }

    @Nullable
    public static WeaponEffect getWeaponEffectFromPotion(ItemStack stack) {
        PotionContents potionComponent = stack.get(DataComponents.POTION_CONTENTS);
        if (potionComponent == null) return null;
        if (Iterables.size(potionComponent.getAllEffects()) > 1) {
            LoggerUtil.devLogger("Potion had more then one StatusEffect", true, null);
            return null;
        }
        for (var entry : WeaponEffect.values()) {
            if (entry.getIngredientEffect() == null) continue;
            if (entry.getIngredientEffect().equals(potionComponent.getAllEffects().iterator().next().getEffect())) {
                return entry;
            }
        }
        LoggerUtil.devLogger("Couldn't find matching potion effect to map to WeaponEffect");
        return null;
    }

    public static ItemStack getPotionFromWeaponEffect(WeaponEffect weaponEffect) {
        if (weaponEffect.getIngredientEffect() == null) {
            LoggerUtil.devLogger("WeaponEffect has no associated IngredientEffect", true, null);
            return ItemStack.EMPTY;
        }

        if (weaponEffect.getIngredientEffect() == MobEffects.NIGHT_VISION || weaponEffect.getIngredientEffect() == MobEffects.BLINDNESS) {
            return PotionContents.createItemStack(Items.POTION, Potions.NIGHT_VISION);
        } else if (weaponEffect.getIngredientEffect() == MobEffects.FIRE_RESISTANCE) {
            return PotionContents.createItemStack(Items.POTION, Potions.FIRE_RESISTANCE);
        } else if (weaponEffect.getIngredientEffect() == MobEffects.POISON) {
            return PotionContents.createItemStack(Items.POTION, Potions.POISON);
        } else if (weaponEffect.getIngredientEffect() == MobEffects.WEAKNESS) {
            return PotionContents.createItemStack(Items.POTION, Potions.WEAKNESS);
        } else if (weaponEffect.getIngredientEffect() == MobEffects.INSTANT_DAMAGE || weaponEffect.getIngredientEffect() == MobEffects.WITHER) {
            return PotionContents.createItemStack(Items.POTION, Potions.HARMING);
        } else {
            LoggerUtil.devLogger("No matching StatusEffect for WeaponEffect: " + weaponEffect.name());
            return ItemStack.EMPTY;
        }
    }

    public static boolean shouldEffectApply(RandomSource random, int strength) {
        return random.nextInt(100) < (25 * strength);
    }

    public static <T extends SwordItem> List<ItemStack> generateSwordsStacks(T swordItem, boolean addBaseItem) {
        return generateWeaponEffectStacks(swordItem, addBaseItem);
    }

    /** Creates the creative/recipe-view variants for every weapon that accepts essence effects. */
    public static List<ItemStack> generateWeaponEffectStacks(Item item, boolean addBaseItem) {
        if (!(item instanceof WeaponEffectCrafting weaponEffectHandler)) return List.of(item.getDefaultInstance());
        List<ItemStack> stacks = new ArrayList<>();
        if (addBaseItem) {
            stacks.add(item.getDefaultInstance());
        }
        for (WeaponEffect weaponEffect : weaponEffectHandler.supportedEffects()) {
            for (int effectStrength = 1; effectStrength < 3; effectStrength++) {
                ItemStack swordStack = item.getDefaultInstance();
                if (weaponEffectHandler.getBaseEffect() != null) {
                    EffectHelper.applyEffectToStack(swordStack, weaponEffectHandler.getBaseEffect(), false);
                }
                WeaponEffectData additionalEffectData = new WeaponEffectData(WeaponEffectType.ADDITIONAL_EFFECT, weaponEffect, effectStrength);
                EffectHelper.applyEffectToStack(swordStack, additionalEffectData, false);
                stacks.add(swordStack);
            }
        }
        return stacks;
    }

    public static <T extends ArrowItem> List<ItemStack> generateArrowStacks(T arrowItem, boolean addBaseItem) {
        if (!(arrowItem instanceof WeaponEffectCrafting weaponEffectHandler)) {
            return List.of(arrowItem.getDefaultInstance());
        }
        ItemStack defaultStack = arrowItem.getDefaultInstance();
        List<ItemStack> stacks = new ArrayList<>();
        if (addBaseItem) {
            stacks.add(defaultStack);
        }

        for (WeaponEffect weaponEffect : weaponEffectHandler.supportedEffects()) {
            WeaponEffectData additionalEffectData = new WeaponEffectData(WeaponEffectType.INNATE_EFFECT, weaponEffect, 2);
            ItemStack effectItemStack = EffectHelper.applyEffectToStack(arrowItem.getDefaultInstance(), additionalEffectData, false);
            stacks.add(effectItemStack);
        }
        return stacks;
    }

    public static <T extends Item> List<ItemStack> generateEssenceStacks(T essenceStack, boolean addBaseItem) {
        if (!(essenceStack instanceof WeaponEffectCrafting weaponEffectHandler)) {
            return List.of(essenceStack.getDefaultInstance());
        }
        ItemStack defaultStack = essenceStack.getDefaultInstance();
        List<ItemStack> stacks = new ArrayList<>();
        if (addBaseItem) {
            stacks.add(defaultStack);
        }

        for (WeaponEffect weaponEffect : weaponEffectHandler.supportedEffects()) {
            WeaponEffectData additionalEffectData = new WeaponEffectData(WeaponEffectType.INNATE_EFFECT, weaponEffect, 1);
            ItemStack effectItemStack = EffectHelper.applyEffectToStack(essenceStack.getDefaultInstance(), additionalEffectData, false);
            stacks.add(effectItemStack);
        }
        return stacks;
    }

    public static void applyWeaponEffectsOnTarget(Level world, ItemStack itemStack, LivingEntity target) {
        var weaponEffects = itemStack.get(TitanFabricDataComponents.WEAPON_EFFECTS);
        if (weaponEffects == null) return;
        Map<WeaponEffect, Integer> combinedStrengths = new EnumMap<>(WeaponEffect.class);
        for (WeaponEffectData entry : weaponEffects) {
            if (entry == null || entry.weaponEffect() == null) continue;
            combinedStrengths.merge(entry.weaponEffect(), entry.strength(), Integer::sum);
        }
        boolean fromArrow = itemStack.getItem() instanceof ArrowItem;
        for (Map.Entry<WeaponEffect, Integer> entry : combinedStrengths.entrySet()) {
            applyWeaponEffectOnTarget(
                    new WeaponEffectData(WeaponEffectType.ADDITIONAL_EFFECT, entry.getKey(), entry.getValue()),
                    world, target, fromArrow, fromArrow
            );
        }
    }

    private static void applyWeaponEffectOnTarget(WeaponEffectData data, Level world, LivingEntity target, boolean ignoreChance, boolean isFromArrow) {
        if (world.isClientSide() || data == null) return;
        WeaponEffect effect = data.weaponEffect();
        int effectStrength = data.strength();
        if (!ignoreChance) {
            if (world.getRandom().nextInt(100) >= (25 * effectStrength)) return;
        }
        //maximum effect strength of swords is 0, and of arrows is 1
        final int potionEffectStrength = isFromArrow ? 1 : 0;
        switch (effect) {
            case BLIND -> {
                if (target.hasEffect(MobEffects.BLINDNESS)) return;
                target.addEffect(new MobEffectInstance(
                        effect.getOutputEffect(), 100, potionEffectStrength)
                );
            }
            case FIRE -> {
                if (target.isOnFire()) return;
                target.igniteForSeconds(5);
            }
            case POISON -> {
                if (target.hasEffect(MobEffects.POISON)) return;
                target.addEffect(new MobEffectInstance(
                        effect.getOutputEffect(), 100, potionEffectStrength)
                );
            }
            case WEAK -> {
                if (target.hasEffect(MobEffects.WEAKNESS)) return;
                target.addEffect(new MobEffectInstance(
                        effect.getOutputEffect(), 100, potionEffectStrength)
                );
            }
            case WITHER -> {
                if (target.hasEffect(MobEffects.WITHER)) return;
                target.addEffect(new MobEffectInstance(
                        effect.getOutputEffect(), 100, potionEffectStrength)
                );
            }
        }
    }

    public static List<WeaponEffect> getAllPossibleEffects(Item baseItem) {
        if (!(baseItem instanceof WeaponEffectCrafting baseItemEffects)) return List.of();
        return baseItemEffects.supportedEffects();
    }
}
