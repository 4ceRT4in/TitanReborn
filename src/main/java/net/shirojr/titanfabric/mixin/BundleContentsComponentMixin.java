package net.shirojr.titanfabric.mixin;

import com.mojang.serialization.DataResult;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.component.BundleContents;
import org.apache.commons.lang3.math.Fraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BundleContents.class)
public abstract class BundleContentsComponentMixin implements TooltipComponent {
    @Unique
    private static final Fraction BIG = Fraction.getFraction(1, 18);
    @Unique
    private static final Fraction MEDIUM = Fraction.getFraction(1, 12);
    @Unique
    private static final Fraction SMALL = Fraction.getFraction(1, 6);
    @Unique
    private static final Fraction POTION = Fraction.getFraction(1, 9);


    @Inject(method = "getWeight", at = @At("RETURN"), cancellable = true)
    private static void getOccupancy(ItemInstance stack, CallbackInfoReturnable<DataResult<Fraction>> cir) {
        cir.setReturnValue(cir.getReturnValue().map(weight -> weight.multiplyBy(BIG)));
    }
}
