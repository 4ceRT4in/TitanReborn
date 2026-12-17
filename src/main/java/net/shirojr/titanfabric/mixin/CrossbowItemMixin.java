package net.shirojr.titanfabric.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricTags;
import net.shirojr.titanfabric.item.custom.bow.TitanCrossBowItem;
import net.shirojr.titanfabric.util.items.ArrowSelectionHelper;
import net.shirojr.titanfabric.util.items.SelectableArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(CrossbowItem.class)
public class CrossbowItemMixin implements SelectableArrow {
    @Inject(method = "use", at = @At("HEAD"))
    private void titanFabric$use(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!world.isClientSide()) ArrowSelectionHelper.cleanUpProjectileSelection(user, user.getItemInHand(hand));
    }

    @Override
    public List<Item> titanFabric$supportedArrows() {
        return BuiltInRegistries.ITEM.stream().filter(item -> item.getDefaultInstance().is(TitanFabricTags.Items.DEFAULT_CROSSBOW_ARROWS)).toList();
    }

    @Inject(method = "getSpeed", at = @At("HEAD"), cancellable = true)
    private static void getPotionSpeed(ChargedProjectiles stack, CallbackInfoReturnable<Float> cir) {
        for (ItemStack projectile : stack.getItems()) {
            Item projectileItem = projectile.getItem();
            if (projectileItem instanceof PotionItem) {
                cir.setReturnValue(TitanCrossBowItem.getPotionSpeed());
                return;
            }
        }
    }
}
