package net.shirojr.titanfabric.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.util.effects.EffectHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Allows unbreakable, unenchanted weapons with additional effects into either grindstone input slot. */
@Mixin(targets = {
        "net.minecraft.world.inventory.GrindstoneMenu$2",
        "net.minecraft.world.inventory.GrindstoneMenu$3"
})
public abstract class GrindstoneInputSlotMixin extends Slot {
    protected GrindstoneInputSlotMixin(Container inventory, int index, int x, int y) {
        super(inventory, index, x, y, Slot.Section.INPUT);
    }

    @Inject(method = "mayPlace", at = @At("RETURN"), cancellable = true)
    private void titanfabric$allowAdditionalEffects(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && EffectHelper.hasAdditionalWeaponEffects(stack)) {
            cir.setReturnValue(true);
        }
    }
}
