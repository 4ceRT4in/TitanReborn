package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.shirojr.titanfabric.block.entity.DiamondFurnaceBlockEntity;
import net.shirojr.titanfabric.init.TitanFabricTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
    @Unique
    private static final int[] TITANFABRIC_BOTTOM_SLOTS = {2, 1, 3};

    @Inject(method = "getSlotsForFace", at = @At("HEAD"), cancellable = true)
    private void titanfabric$getSlotsForFace(Direction side, CallbackInfoReturnable<int[]> cir) {
        if ((Object) this instanceof DiamondFurnaceBlockEntity && side == Direction.DOWN) {
            cir.setReturnValue(TITANFABRIC_BOTTOM_SLOTS);
        }
    }

    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void titanfabric$protectSecondOutput(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof DiamondFurnaceBlockEntity && slot == 3) {
            cir.setReturnValue(false);
        }
    }

    @WrapOperation(method = "serverTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;canBurn(Lnet/minecraft/core/NonNullList;ILnet/minecraft/world/item/ItemStack;)Z"))
    private static boolean titanfabric$canBurn(NonNullList<ItemStack> slots, int capacity, ItemStack output,
            Operation<Boolean> original, @Local(argsOnly = true) AbstractFurnaceBlockEntity furnace) {
        if (slots.get(0).is(TitanFabricTags.Items.HIGH_HEAT_SMELTING)
                && !furnace.getBlockState().is(TitanFabricTags.Blocks.HIGH_HEAT_FURNACES)) {
            return false;
        }
        if (!(furnace instanceof DiamondFurnaceBlockEntity)) {
            return original.call(slots, capacity, output);
        }
        int amount = slots.get(0).is(TitanFabricTags.Items.BETTER_SMELTING_ITEMS) ? 2 : output.getCount();
        return titanfabric$canStore(slots.get(2), output, amount, capacity)
                || titanfabric$canStore(slots.get(3), output, amount, capacity);
    }

    @WrapOperation(method = "serverTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;burn(Lnet/minecraft/core/NonNullList;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V"))
    private static void titanfabric$burn(NonNullList<ItemStack> slots, ItemStack input, ItemStack output,
            Operation<Void> original, @Local(argsOnly = true) AbstractFurnaceBlockEntity furnace) {
        if (!(furnace instanceof DiamondFurnaceBlockEntity)) {
            original.call(slots, input, output);
            return;
        }
        int amount = input.is(TitanFabricTags.Items.BETTER_SMELTING_ITEMS) ? 2 : output.getCount();
        ItemStack destination = slots.get(2);
        int destinationSlot = 2;
        if (!titanfabric$canStore(destination, output, amount, furnace.getMaxStackSize())) {
            destination = slots.get(3);
            destinationSlot = 3;
        }
        if (destination.isEmpty()) {
            ItemStack crafted = output.copy();
            crafted.setCount(amount);
            slots.set(destinationSlot, crafted);
        } else {
            destination.grow(amount);
        }
        if (input.is(Items.WET_SPONGE) && slots.get(1).is(Items.BUCKET)) {
            slots.set(1, new ItemStack(Items.WATER_BUCKET));
        }
        input.shrink(1);
    }

    @WrapOperation(method = "serverTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;getTotalCookTime(Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)I"))
    private static int titanfabric$serverCookTime(RecipeHolder<? extends AbstractCookingRecipe> recipe,
            AbstractFurnaceBlockEntity furnace, Operation<Integer> original) {
        int cookTime = original.call(recipe, furnace);
        return furnace instanceof DiamondFurnaceBlockEntity ? Math.max(1, cookTime / 2) : cookTime;
    }

    @WrapOperation(method = "setItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;getTotalCookTime(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)I"))
    private int titanfabric$setItemCookTime(ServerLevel level, AbstractFurnaceBlockEntity furnace,
            Operation<Integer> original) {
        int cookTime = original.call(level, furnace);
        return furnace instanceof DiamondFurnaceBlockEntity ? Math.max(1, cookTime / 2) : cookTime;
    }

    @Unique
    private static boolean titanfabric$canStore(ItemStack destination, ItemStack output, int amount, int capacity) {
        if (output.isEmpty()) return false;
        int limit = Math.min(capacity, output.getMaxStackSize());
        if (amount <= 0 || amount > limit) return false;
        return destination.isEmpty() || (ItemStack.isSameItemSameComponents(destination, output)
                && destination.getCount() + amount <= Math.min(limit, destination.getMaxStackSize()));
    }
}
