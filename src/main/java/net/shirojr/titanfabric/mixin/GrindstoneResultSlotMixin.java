package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.access.GrindstoneScreenHandlerAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public abstract class GrindstoneResultSlotMixin extends Slot {
    @Unique
    private GrindstoneMenu owner;

    public GrindstoneResultSlotMixin(Container inventory, int index, int x, int y) {
        super(inventory, index, x, y, Slot.Section.RESULT);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void init(GrindstoneMenu grindstoneScreenHandler, Container inventory, int i, int j, int k,
                      Slot.Section section, net.minecraft.world.inventory.ContainerLevelAccess screenHandlerContext, CallbackInfo ci) {
        this.owner = grindstoneScreenHandler;
    }

    @ModifyReturnValue(method = "getExperienceAmount(Lnet/minecraft/world/level/Level;)I", at = @At("RETURN"))
    private int getExperience(int original) {
        return ((GrindstoneScreenHandlerAccessor) owner).titanfabric$isPlatingAction() ? 0 : original;
    }

    @Inject(method = "onTake", at = @At("TAIL"))
    public void onTakeItem(Player player, ItemStack stack, CallbackInfo ci) {
        ((GrindstoneScreenHandlerAccessor) owner).titanfabric$setPlatingAction(false);
    }
}
