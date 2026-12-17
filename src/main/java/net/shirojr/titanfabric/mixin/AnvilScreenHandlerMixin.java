package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.access.AnvilScreenHandlerAccessor;
import net.shirojr.titanfabric.init.TitanFabricBlocks;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.util.effects.ArmorPlatingHelper;
import net.shirojr.titanfabric.util.effects.OverpoweredEnchantmentsHelper;
import net.shirojr.titanfabric.util.items.Anvilable;
import net.shirojr.titanfabric.util.items.FireEnchantmentBanHelper;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Debug(export = true)
@Mixin(AnvilMenu.class)
public abstract class AnvilScreenHandlerMixin extends ItemCombinerMenu implements AnvilScreenHandlerAccessor {
    @Shadow
    @Final
    private DataSlot levelCost;
    @Unique
    private boolean isNetherite;
    @Unique
    private boolean requiresNetherite;
    @Unique
    private boolean hasPlating;
    @Unique
    private boolean fireEnchantmentBanEnabled;

    public AnvilScreenHandlerMixin(@Nullable MenuType<?> type, int syncId, Inventory playerInventory, ContainerLevelAccess context) {
        super(type, syncId, playerInventory, context);
    }

    @Inject(method = "updateResult", at = @At("HEAD"))
    private void cacheAnvilType(CallbackInfo ci) {
        isNetherite = false;
        fireEnchantmentBanEnabled = false;
        access.execute((world, pos) -> {
            isNetherite = world.getBlockState(pos).is(TitanFabricBlocks.NETHERITE_ANVIL);
            fireEnchantmentBanEnabled = FireEnchantmentBanHelper.isFireEnchantmentBanEnabled(world);
        });
        requiresNetherite = false;
        hasPlating = false;
    }

    @ModifyExpressionValue(method = "updateResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isDamageable()Z", ordinal = 1))
    private boolean titanfabric$modifyIsDamageableCheck(boolean original) {
        ItemStack itemStack = this.inputSlots.getItem(0).copy();
        return original || itemStack.getItem() instanceof Anvilable;
    }

    @Inject(method = "updateResult", at = @At("RETURN"))
    private void updateResultReturn(CallbackInfo ci) {
        ItemStack result = this.resultSlots.getItem(0);
        ItemStack baseInput = this.inputSlots.getItem(0);
        ItemStack sacrificeInput = this.inputSlots.getItem(1);

        if (!result.isEmpty()
                && baseInput.is(TitanFabricItems.ENCHANTED_DIAMOND_APPLE)
                && sacrificeInput.is(TitanFabricItems.ENCHANTED_DIAMOND_APPLE)
                && result.getDamageValue() < baseInput.getDamageValue()) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            this.levelCost.set(0);
            this.broadcastChanges();
            return;
        }

        if (fireEnchantmentBanEnabled && !result.isEmpty()) {
            if (FireEnchantmentBanHelper.isRestrictedCombatItem(baseInput)
                    && FireEnchantmentBanHelper.hasBlockedFireEnchantment(sacrificeInput)) {
                this.resultSlots.setItem(0, ItemStack.EMPTY);
                this.levelCost.set(0);
                this.broadcastChanges();
                return;
            }

            if (FireEnchantmentBanHelper.stripFireEnchantments(result)) {
                this.resultSlots.setItem(0, result);
                this.broadcastChanges();
            }
        }

        if (!result.isEmpty() && ArmorPlatingHelper.hasArmorPlating(result)) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            this.levelCost.set(0);
            hasPlating = true;
            this.broadcastChanges();
            return;
        }
        boolean hasOverpoweredEnchantment = OverpoweredEnchantmentsHelper.isOverpowered(result)
                || OverpoweredEnchantmentsHelper.isOverpoweredEnchantmentBook(result);
        if (isNetherite && !result.isEmpty() && hasOverpoweredEnchantment
                && !OverpoweredEnchantmentsHelper.isValidNetheriteAnvilCombination(baseInput, sacrificeInput, result)) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            this.levelCost.set(0);
            this.broadcastChanges();
            return;
        }
        if (!isNetherite) {
            if (!result.isEmpty() && EnchantmentHelper.canStoreEnchantments(result)) {
                if (hasOverpoweredEnchantment) {
                    this.resultSlots.setItem(0, ItemStack.EMPTY);
                    this.levelCost.set(0);
                    requiresNetherite = true;
                    this.broadcastChanges();
                    return;
                }
            }
        }
        hasPlating = false;
        requiresNetherite = false;
    }

    @WrapOperation(method = "onTakeOutput", at = @At(value = "INVOKE", target = "Lnet/minecraft/screen/ScreenHandlerContext;run(Ljava/util/function/BiConsumer;)V"))
    private void titanFabric$changedWorldEventHandlerForAnvil(ContainerLevelAccess ctx, BiConsumer<Level, BlockPos> fn, Operation<Void> original) {
        if (!isNetherite) {
            original.call(ctx, fn);
        } else {
            access.execute((world, pos) -> player.level().playSound(null, pos, SoundEvents.TRIDENT_RETURN, SoundSource.BLOCKS, 1f, 1f));
        }
    }

    @WrapOperation(method = "updateResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/screen/Property;set(I)V", ordinal = 4))
    private void reduceXpCost(DataSlot instance, int originalXp, Operation<Void> original) {
        int xp = isNetherite ? Math.max(1, originalXp / 2) : originalXp;
        original.call(instance, xp);
    }

    @Inject(method = "updateResult", at = @At("TAIL"))
    private void updateResult(CallbackInfo ci) {
        int raw = levelCost.get();
        if (raw == 0) return;
        int display = isNetherite ? Math.max(1, raw / 2) : raw;
        levelCost.set(display);
    }

    @ModifyReturnValue(method = "getLevelCost", at = @At("RETURN"))
    private int getLevelCost(int original) {
        return isNetherite ? Math.max(0, original / 2) : original;
    }

    @Override
    public boolean titanfabric$requiresNetherite() {
        return requiresNetherite;
    }

    @Override
    public boolean titanfabric$hasPlating() {
        return hasPlating;
    }
}
