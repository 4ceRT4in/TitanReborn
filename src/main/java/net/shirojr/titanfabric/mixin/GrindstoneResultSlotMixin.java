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

@Mixin(targets = "net.minecraft.screen.GrindstoneScreenHandler$4")
public abstract class GrindstoneResultSlotMixin extends Slot {
    @Unique
    private GrindstoneMenu owner;

    public GrindstoneResultSlotMixin(Container inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void init(GrindstoneMenu grindstoneScreenHandler, Container inventory, int i, int j, int k, net.minecraft.world.inventory.ContainerLevelAccess screenHandlerContext, CallbackInfo ci) {
        this.owner = grindstoneScreenHandler;
    }

    @ModifyReturnValue(method = "getExperience(Lnet/minecraft/world/World;)I", at = @At("RETURN"))
    private int getExperience(int original) {
        return ((GrindstoneScreenHandlerAccessor) owner).titanfabric$isPlatingAction() ? 0 : original;
    }

    @Inject(method = "onTakeItem", at = @At("TAIL"))
    public void onTakeItem(Player player, ItemStack stack, CallbackInfo ci) {
        ((GrindstoneScreenHandlerAccessor) owner).titanfabric$setPlatingAction(false);
    }
}
