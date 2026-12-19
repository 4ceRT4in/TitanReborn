package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.shirojr.titanfabric.util.items.FireEnchantmentBanHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Mixin(EnchantWithLevelsFunction.class)
public abstract class EnchantWithLevelsLootFunctionMixin extends LootItemConditionalFunction {

    protected EnchantWithLevelsLootFunctionMixin(Optional<Holder<LootItemCondition>> conditions) {
        super(conditions);
    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    @WrapOperation(
            method = "run",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;enchantItem(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;ILnet/minecraft/core/HolderLookup$Provider;Ljava/util/Optional;)Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private ItemStack titanfabric$removeFireEnchantmentsFromLoot(
            RandomSource random,
            ItemStack stack,
            int level,
            HolderLookup.Provider registryManager,
            Optional<HolderSet<Enchantment>> options,
            Operation<ItemStack> original,
            @Local(argsOnly = true) LootContext lootContext
    ) {
        if (!FireEnchantmentBanHelper.shouldRestrictLootEnchantmentGeneration(lootContext.getLevel(), stack)) {
            return original.call(random, stack, level, registryManager, options);
        }

        Stream<net.minecraft.core.Holder<Enchantment>> availableEnchantments = options
                .map(HolderSet::stream)
                .orElseGet(() -> registryManager.lookupOrThrow(Registries.ENCHANTMENT).listElements().map(entry -> entry));
        ItemStack result = EnchantmentHelper.enchantItem(
                random,
                stack,
                level,
                availableEnchantments.filter(entry -> !FireEnchantmentBanHelper.isFireEnchantment(entry))
        );
        return FireEnchantmentBanHelper.getSanitizedLootStack(lootContext.getLevel(), result);
    }
}
