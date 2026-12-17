package net.shirojr.titanfabric.mixin;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.util.effects.EffectHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Netherite spears deliberately lose both innate and added weapon-effect data. */
@Mixin(SmithingTransformRecipe.class)
public class SmithingTransformRecipeMixin {
    @Inject(method = "craft", at = @At("RETURN"))
    private void titanfabric$clearNetheriteSpearEffects(
            SmithingRecipeInput input,
            HolderLookup.Provider lookup,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        ItemStack result = cir.getReturnValue();
        if (result.is(TitanFabricItems.NETHERITE_SPEAR)) {
            EffectHelper.removeEffectsFromStack(result);
        }
    }
}
