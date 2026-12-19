package net.shirojr.titanfabric.mixin;

import net.shirojr.titanfabric.util.items.FireEnchantmentBanHelper;
import net.minecraft.core.Holder;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.MerchantOffer;
import net.shirojr.titanfabric.util.effects.OverpoweredEnchantmentsHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerTrade.class)
public abstract class EnchantBookFactoryMixin {

    @Inject(method = "getOffer", at = @At("RETURN"), cancellable = true)
    private void titanfabric$filterEnchantedBookTrade(LootContext context, CallbackInfoReturnable<MerchantOffer> cir) {
        MerchantOffer offer = cir.getReturnValue();
        if (offer == null) return;
        ItemStack sell = offer.getResult();
        if (!sell.is(Items.ENCHANTED_BOOK)) return;
        OverpoweredEnchantmentsHelper.capGeneratedLevels(sell);

        if (!FireEnchantmentBanHelper.isFireEnchantmentBanEnabled(context.getLevel())) return;

        var enchantments = EnchantmentHelper.getEnchantmentsForCrafting(sell);

        for (Holder<Enchantment> enchantmentEntry : enchantments.keySet()) {
            if (FireEnchantmentBanHelper.isFireEnchantment(enchantmentEntry)) {
                cir.setReturnValue(null);
                return;
            }
        }
    }
}
