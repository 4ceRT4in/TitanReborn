package net.shirojr.titanfabric.mixin;

import net.shirojr.titanfabric.util.items.EnchantmentRestrictionHelper;
import net.shirojr.titanfabric.util.items.FireEnchantmentBanHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.item.custom.spear.TitanFabricSpearItem;
import net.shirojr.titanfabric.util.effects.OverpoweredEnchantmentsHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

@Mixin(EnchantmentMenu.class)
public class EnchantmentScreenHandlerMixin {
    @Final
    @Shadow
    private ContainerLevelAccess access;

    @ModifyArgs(
            method = "getEnchantmentList(Lnet/minecraft/core/HolderGetter$Provider;Lnet/minecraft/world/item/ItemStack;II)Ljava/util/List;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;selectEnchantment(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;ILjava/util/stream/Stream;)Ljava/util/List;"
            )
    )
    private void titanfabric$excludeBlockedEnchantmentsBeforeSelection(Args args) {
        ItemStack stack = args.get(1);
        Stream<Holder<Enchantment>> possibleEnchantments = args.get(3);
        Level world = titanfabric$getContextWorld();
        boolean banUnbreaking = EnchantmentRestrictionHelper.shouldBanUnbreakingFromEnchantingTable(stack);
        boolean banFireEnchantments = FireEnchantmentBanHelper.shouldRestrictGeneration(world, stack);
        boolean isSpear = stack.getItem() instanceof TitanFabricSpearItem;

        args.set(3, possibleEnchantments.filter(enchantment ->
                (!banUnbreaking || !enchantment.is(Enchantments.UNBREAKING))
                        && (!banFireEnchantments || !FireEnchantmentBanHelper.isFireEnchantment(enchantment))
                        && (!isSpear || !enchantment.is(Enchantments.FIRE_ASPECT))
        ));
    }

    @Inject(
            method = "getEnchantmentList(Lnet/minecraft/core/HolderGetter$Provider;Lnet/minecraft/world/item/ItemStack;II)Ljava/util/List;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void titanfabric$banUnbreakingOnTitanItems(HolderGetter.Provider registries, ItemStack stack, int slot, int level, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        List<EnchantmentInstance> filteredEntries = cir.getReturnValue();

        if (EnchantmentRestrictionHelper.shouldBanUnbreakingFromEnchantingTable(stack)) {
            filteredEntries = filteredEntries.stream()
                    .filter(entry -> !entry.enchantment().is(Enchantments.UNBREAKING))
                    .toList();
        }

        if (FireEnchantmentBanHelper.shouldRestrictGeneration(titanfabric$getContextWorld(), stack)) {
            filteredEntries = FireEnchantmentBanHelper.filterFireEnchantments(filteredEntries);
        }

        filteredEntries = filteredEntries.stream()
                .filter(entry -> !(stack.getItem() instanceof TitanFabricSpearItem)
                        || !entry.enchantment().is(Enchantments.FIRE_ASPECT))
                .map(EnchantmentScreenHandlerMixin::titanfabric$capTableOnlyLevel)
                .toList();

        cir.setReturnValue(filteredEntries);
    }

    @Unique
    private Level titanfabric$getContextWorld() {
        final Level[] worldRef = new Level[1];
        this.access.execute((world, pos) -> worldRef[0] = world);
        return worldRef[0];
    }

    @Unique
    private static EnchantmentInstance titanfabric$capTableOnlyLevel(EnchantmentInstance entry) {
        int maximum = OverpoweredEnchantmentsHelper.getNormalMaximum(entry.enchantment());
        return entry.level() <= maximum ? entry : new EnchantmentInstance(entry.enchantment(), maximum);
    }
}
