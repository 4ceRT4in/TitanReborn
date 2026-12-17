package net.shirojr.titanfabric.item.custom;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.util.items.ArrowSelectionHelper;
import net.shirojr.titanfabric.util.items.SelectableArrow;

import java.util.function.Predicate;

public abstract class TitanFabricBowItem extends BowItem implements SelectableArrow {

    public TitanFabricBowItem(Properties settings) {
        super(settings);
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return stack -> {
            for (Item supportedArrowItem : this.titanFabric$supportedArrows()) {
                if (stack.getItem().equals(supportedArrowItem)) {
                    return true;
                }
            }
            return stack.is(ItemTags.ARROWS);
        };
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        if (!world.isClientSide()) ArrowSelectionHelper.cleanUpProjectileSelection(user, user.getItemInHand(hand));
        return super.use(world, user, hand);
    }
}
