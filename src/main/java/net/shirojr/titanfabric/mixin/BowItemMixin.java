package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricTags;
import net.shirojr.titanfabric.item.custom.bow.NetheriteBowItem;
import net.shirojr.titanfabric.util.items.FireEnchantmentBanHelper;
import net.shirojr.titanfabric.util.items.ArrowSelectionHelper;
import net.shirojr.titanfabric.util.items.SelectableArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Predicate;

@Mixin(BowItem.class)
public abstract class BowItemMixin implements SelectableArrow {

    @Shadow public abstract int getMaxUseTime(ItemStack stack, LivingEntity user);

    @Inject(method = "getProjectiles", at = @At("HEAD"), cancellable = true)
    private void titanfabric$getProjectiles(CallbackInfoReturnable<Predicate<ItemStack>> cir) {
        BowItem bowItem = (BowItem) (Object) this;
        if (!(bowItem instanceof SelectableArrow weaponWithSelectableArrow)) return;
        Predicate<ItemStack> validArrowItem = stack -> {
            for (Item arrow : weaponWithSelectableArrow.titanFabric$supportedArrows()) {
                if (stack.getItem().equals(arrow)) return true;
            }
            return BowItem.ARROW_ONLY.test(stack);
        };
        cir.setReturnValue(validArrowItem);
    }

    @WrapOperation(
            method = "onStoppedUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;getProjectileType(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/ItemStack;"
            )
    )
    private ItemStack titanFabric$getProjectileTypeWrap(Player instance, ItemStack stack, Operation<ItemStack> original) {
        ItemStack originalResult = original.call(instance, stack);
        if (originalResult.isEmpty() && instance.getAbilities().instabuild) {
            return new ItemStack(Items.ARROW);
        }
        return originalResult;
    }

    @WrapOperation(
            method = "onStoppedUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/BowItem;shootAll(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/item/ItemStack;Ljava/util/List;FFZLnet/minecraft/entity/LivingEntity;)V"
            )
    )
    private void titanfabric$removeFlameEffect(
            BowItem instance,
            ServerLevel world,
            LivingEntity shooter,
            InteractionHand hand,
            ItemStack bowStack,
            List<ItemStack> projectiles,
            float speed,
            float divergence,
            boolean critical,
            LivingEntity target,
            Operation<Void> original
    ) {
        // NetheriteBowItem sanitizes projectile creation itself, keeping durability on the real stack.
        ItemStack sanitizedBowStack = instance instanceof NetheriteBowItem ? bowStack
                : FireEnchantmentBanHelper.getSanitizedCombatStackForEffects(world, bowStack);
        original.call(instance, world, shooter, hand, sanitizedBowStack, projectiles, speed, divergence, critical, target);
    }

    @Inject(method = "use", at = @At("HEAD"))
    private void titanFabric$use(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!world.isClientSide()) ArrowSelectionHelper.cleanUpProjectileSelection(user, user.getItemInHand(hand));
    }

    @Override
    public List<Item> titanFabric$supportedArrows() {
        return BuiltInRegistries.ITEM.stream().filter(item -> item.getDefaultInstance().is(TitanFabricTags.Items.DEFAULT_ARROWS)).toList();
    }
}
