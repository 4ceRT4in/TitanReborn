package net.shirojr.titanfabric.data;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import org.apache.commons.lang3.math.Fraction;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public record PotionBundleContent(List<ItemStack> stacks) {
    public static final int MAX_STORAGE = 64;
    public static final PotionBundleContent DEFAULT = new PotionBundleContent(List.of());

    private static final int potionOccupancySize = 1;

    public static final StreamCodec<RegistryFriendlyByteBuf, PotionBundleContent> PACKET_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), PotionBundleContent::stacks,
            PotionBundleContent::new
    );

    public static final Codec<PotionBundleContent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.CODEC.listOf().fieldOf("stacks").forGetter(PotionBundleContent::stacks)
    ).apply(instance, PotionBundleContent::new));

    public ItemStack get(int index) {
        return this.stacks.get(index);
    }

    public Stream<ItemStack> stream() {
        return this.stacks.stream().map(ItemStack::copy);
    }

    public Iterable<ItemStack> iterate() {
        return this.stacks;
    }

    public Iterable<ItemStack> iterateCopy() {
        return Lists.transform(this.stacks, ItemStack::copy);
    }

    public void clear() {
        this.stacks.clear();
    }

    public int size() {
        return this.stacks.size();
    }

    public List<ItemStack> nonEmptySlots() {
        return stream().filter(stack -> !stack.isEmpty()).toList();
    }

    public boolean isEmpty() {
        return this.stacks.isEmpty();
    }

    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PotionBundleContent component)) return false;
        for (int i = 0; i < component.size(); i++) {
            ItemStack left = this.stacks.get(i);
            ItemStack right = component.stacks.get(i);
            if (!ItemStack.matches(left, right)) return false;
        }
        return true;
    }

    public static Optional<PotionBundleContent> get(ItemStack stack) {
        return Optional.ofNullable(stack.get(TitanFabricDataComponents.POTION_BUNDLE_CONTENT));
    }

    public int getOccupancy() {
        int occupancy = 0;
        for (ItemStack stack : this.stacks) {
            occupancy += potionOccupancySize * stack.getCount();
        }
        return occupancy;
    }

    public boolean hasNoSpace() {
        return getAvailableSpace() <= 0;
    }

    public int getAvailableSpace() {
        return PotionBundleContent.MAX_STORAGE - this.getOccupancy();
    }

    public void savePersistent(ItemStack bundleStack) {
        if (!bundleStack.has(TitanFabricDataComponents.POTION_BUNDLE_CONTENT)) {
            throw new NullPointerException("Bundle Stack has no Bundle Content data");
        }
        bundleStack.set(TitanFabricDataComponents.POTION_BUNDLE_CONTENT, this);
    }

    // ------------------- [ util ] -------------------

    /**
     * Adds potion stack to potion bundle content and decrements original stack accordingly
     *
     * @param potionStack potion stack which will be inserted
     * @return amount of successfully inserted items
     * @apiNote make sure to call {@link #savePersistent(ItemStack)} to apply the changes!
     */
    public int addToContent(ItemStack potionStack) {
        int addedAmount = 0;
        if (potionStack.isEmpty() || !(potionStack.getItem() instanceof PotionItem) || hasNoSpace()) {
            return addedAmount;
        }
        addedAmount = Math.min(potionStack.getCount(), getAvailableSpace());
        if (addedAmount < 1) {
            return addedAmount;
        }

        for (int i = 0; i < this.stacks.size(); i++) {
            ItemStack entry = this.stacks.get(i);
            int transferCount = Math.min(potionStack.getCount(), potionStack.getMaxStackSize() - entry.getCount());
            if (entry.isEmpty()) {
                this.stacks.set(i, potionStack.split(transferCount));
                break;
            }
            if (ItemStack.isSameItemSameComponents(potionStack, entry)) {
                potionStack.shrink(transferCount);
                entry.grow(transferCount);
                break;
            }
        }
        return addedAmount;
    }

    /**
     * Removes the first entry of the potion bundle content
     *
     * @return a copy of the removed stack
     * @apiNote make sure to call {@link #savePersistent(ItemStack)} to apply the changes!
     */
    public Optional<ItemStack> removeFirst() {
        if (iterate().iterator().hasNext()) {
            ItemStack removedStack = iterate().iterator().next().copy();
            iterate().iterator().remove();
            return Optional.of(removedStack);
        }
        return Optional.empty();
    }

    /**
     * Clears potion bundle content. If a player is specified, the items will be dropped with their
     * retained ownership.
     *
     * @param player use null if only the content needs to be cleared without dropping the ItemStacks from the player
     * @apiNote make sure to call {@link #savePersistent(ItemStack)} to apply the changes!
     */
    public void dropContent(@Nullable Player player) {
        if (player instanceof ServerPlayer) {
            for (ItemStack stack : this.stacks) {
                player.drop(stack, true, Prediction.SERVER_ONLY);
            }
        }
        this.clear();
    }

    public record ToolTipData(PotionBundleContent content) implements TooltipComponent {

    }
    
    public record ToolTipComponent(PotionBundleContent content) implements ClientTooltipComponent {
        private static final Identifier BACKGROUND_TEXTURE = TitanFabric.getId("container/potion_bundle/background");

        @Override
        public int getHeight(Font font) {
            return this.getRowsHeight() + 4;
        }

        @Override
        public int getWidth(Font textRenderer) {
            return this.getColumnsWidth();
        }

        private int getColumnsWidth() {
            return this.getColumns() * 18 + 2;
        }

        private int getRowsHeight() {
            return this.getRows() * 20 + 2;
        }

        private int getColumns() {
            return Math.max(2, (int)Math.ceil(Math.sqrt(content.size() + 1.0)));
        }

        private int getRows() {
            return (int)Math.ceil((content.size() + 1.0) / this.getColumns());
        }

        @Override
        public void extractImage(Font textRenderer, int x, int y, int width, int height, GuiGraphicsExtractor context) {
            int i = this.getColumns();
            int j = this.getRows();
            context.blitSprite(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE, x, y, this.getColumnsWidth(), this.getRowsHeight());
            boolean isEmpty = this.content.getOccupancy() < 1;
            int k = 0;

            for (int l = 0; l < j; l++) {
                for (int m = 0; m < i; m++) {
                    int n = x + m * 18 + 1;
                    int o = y + l * 20 + 1;
                    this.drawSlot(n, o, k++, !isEmpty, context, textRenderer);
                }
            }
        }

        private void drawSlot(int x, int y, int index, boolean shouldBlock, GuiGraphicsExtractor context, Font textRenderer) {
            if (index >= this.content.size()) {
                this.draw(context, x, y, shouldBlock ? SlotSprite.BLOCKED_SLOT : SlotSprite.SLOT);
            } else {
                ItemStack itemStack = this.content.get(index);
                this.draw(context, x, y, SlotSprite.SLOT);
                context.item(itemStack, x + 1, y + 1, index);
                context.itemDecorations(textRenderer, itemStack, x + 1, y + 1);
                if (index == 0) {
                    context.fillGradient(x + 1, y + 1, x + 17, y + 17, 0x80FFFFFF, 0x80FFFFFF);
                }
            }
        }

        private void draw(GuiGraphicsExtractor context, int x, int y, SlotSprite sprite) {
            context.blitSprite(GuiPipeline.TEXTURED, sprite.texture, x, y, sprite.width, sprite.height);
        }

        @Environment(EnvType.CLIENT)
        enum SlotSprite {
            BLOCKED_SLOT(TitanFabric.getId("container/potion_bundle/blocked_slot"), 18, 20),
            SLOT(TitanFabric.getId("container/potion_bundle/slot"), 18, 20);

            public final Identifier texture;
            public final int width;
            public final int height;

            private SlotSprite(final Identifier texture, final int width, final int height) {
                this.texture = texture;
                this.width = width;
                this.height = height;
            }
        }
    }
}
