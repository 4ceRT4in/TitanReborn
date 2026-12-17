package net.shirojr.titanfabric.screen.custom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.screen.handler.ExtendedInventoryScreenHandler;
import org.lwjgl.glfw.GLFW;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;

public class ExtendedInventoryScreen extends EffectRenderingInventoryScreen<ExtendedInventoryScreenHandler> implements RecipeUpdateListener {
    public static final Identifier TEXTURE = TitanFabric.getId("textures/gui/extended_inventory.png");

    private static boolean cursorPositionPending;
    private static double pendingCursorX;
    private static double pendingCursorY;

    private static class FakeRecipeBookWidget extends RecipeBookComponent {
        private boolean open;
        private boolean narrow;
        private int parentWidth;
        private int parentHeight;
        private final int panelWidth = 147;
        private int panelTop;
        private int panelLeft;
        @Override
        public void init(int parentWidth, int parentHeight, Minecraft client, boolean narrow, RecipeBookMenu<?, ?> handler) {
            this.width = parentWidth;
            this.height = parentHeight;
            this.widthTooNarrow = narrow;
            this.visible = false;
            this.recomputePanelPos();
        }
        private void recomputePanelPos() {
            this.panelTop = (this.height - 166) / 2;
            this.panelLeft = this.widthTooNarrow ? 0 : (this.width - 176) / 2 - this.panelWidth;
        }
        @Override
        public void toggleVisibility() {
            this.visible = !this.visible;
        }
        @Override
        public boolean isVisible() {
            return this.visible;
        }
        @Override
        public int updateScreenPosition(int parentWidth, int backgroundWidth) {
            return (parentWidth - backgroundWidth) / 2 + ((this.visible && !this.widthTooNarrow) ? 0 : 0);
        }
        @Override
        public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        }
        @Override
        public void renderGhostRecipe(GuiGraphics context, int left, int top, boolean bl, float delta) {
        }
        @Override
        public void renderTooltip(GuiGraphics context, int left, int top, int mouseX, int mouseY) {
        }
        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return false;
        }
        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            return false;
        }
        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            return false;
        }
        @Override
        public boolean charTyped(char chr, int modifiers) {
            return false;
        }
        @Override
        public void slotClicked(Slot slot) {
        }
        @Override
        public void setupGhostRecipe(RecipeHolder<?> recipe, List<Slot> slots) {
        }
        @Override
        public void recipesUpdated() {
        }
        @Override
        public boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int backgroundWidth, int backgroundHeight, int button) {
            if (!this.visible) return false;
            int x0 = this.widthTooNarrow ? 0 : this.panelLeft;
            int y0 = this.panelTop;
            int x1 = x0 + this.panelWidth;
            int y1 = y0 + 166;
            return mouseX < x0 || mouseX >= x1 || mouseY < y0 || mouseY >= y1;
        }
    }

    private final FakeRecipeBookWidget recipeBook = new FakeRecipeBookWidget();
    private boolean narrow;
    private boolean mouseDown;

    public ExtendedInventoryScreen(ExtendedInventoryScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title == null ? Component.nullToEmpty("") : title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    public static void rememberCursorPosition(Minecraft client) {
        if (client.mouseHandler == null) return;
        pendingCursorX = client.mouseHandler.xpos();
        pendingCursorY = client.mouseHandler.ypos();
        cursorPositionPending = true;
    }

    private void restoreCursorPosition() {
        if (!cursorPositionPending || this.minecraft == null || this.minecraft.mouseHandler == null) return;
        cursorPositionPending = false;
        this.minecraft.mouseHandler.cursorEntered();
        InputConstants.grabOrReleaseMouse(
                this.minecraft.getWindow().getWindow(),
                GLFW.GLFW_CURSOR_NORMAL,
                pendingCursorX,
                pendingCursorY
        );
    }

    @Override
    protected void init() {
        super.init();
        this.restoreCursorPosition();
        this.titleLabelX = 86;
        this.titleLabelY = 6;
        this.inventoryLabelX = this.titleLabelX;
        if (minecraft == null || this.minecraft.player == null || this.minecraft.gameMode == null) return;
        if (this.minecraft.gameMode.hasInfiniteItems()) {
            this.minecraft.setScreen(new CreativeModeInventoryScreen(this.minecraft.player, this.minecraft.player.connection.enabledFeatures(), this.minecraft.options.operatorItemsTab().get()));
            return;
        }
        this.narrow = this.width < 379;
        this.recipeBook.init(this.width, this.height, this.minecraft, this.narrow, null);
        this.leftPos = this.recipeBook.updateScreenPosition(this.width, this.imageWidth);
        this.addRenderableWidget(new ImageButton(this.leftPos + 104, this.height / 2 - 22, 20, 18, RecipeBookComponent.RECIPE_BUTTON_SPRITES, button -> {
            this.recipeBook.toggleVisibility();
            this.leftPos = this.recipeBook.updateScreenPosition(this.width, this.imageWidth);
            button.setPosition(this.leftPos + 104, this.height / 2 - 22);
            this.mouseDown = true;
        }));
        Button buttonWidget = Button.builder(Component.translatable("screen.titanfabric.save_inventory_arrow2"), button -> {
            this.minecraft.setScreen(new InventoryScreen(this.minecraft.player));
        }).bounds(this.leftPos + 2, this.height / 2 - 106, 20, 20).build();
        this.addRenderableWidget(buttonWidget);
    }

    @Override
    protected void renderBg(GuiGraphics context, float delta, int mouseX, int mouseY) {
        if (this.minecraft == null || this.minecraft.player == null) return;
        context.blit(TEXTURE, leftPos, topPos, 0, 0, this.imageWidth, this.imageHeight);
        InventoryScreen.renderEntityInInventoryFollowsMouse(context, leftPos + 26, topPos + 8, leftPos + 75, topPos + 78, 30, 0.0625F, mouseX, mouseY, this.minecraft.player);
    }

    @Override
    protected void renderLabels(GuiGraphics context, int mouseX, int mouseY) {
        context.drawString(this.font, Component.translatable("screen.titanfabric.extended_inventory.title"), this.titleLabelX, this.titleLabelY, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        this.recipeBook.render(context, mouseX, mouseY, delta);
        if (!this.recipeBook.isVisible() || !this.narrow) {
            this.recipeBook.renderGhostRecipe(context, this.leftPos, this.topPos, false, delta);
        }
        this.renderBg(context, delta, mouseX, mouseY);
        this.recipeBook.renderTooltip(context, this.leftPos, this.topPos, mouseX, mouseY);
        super.render(context, mouseX, mouseY, delta);
        this.renderTooltip(context, mouseX, mouseY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return this.recipeBook.keyPressed(keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        return this.recipeBook.charTyped(chr, modifiers) || super.charTyped(chr, modifiers);
    }

    @Override
    protected boolean isHovering(int x, int y, int width, int height, double pointX, double pointY) {
        return (!this.narrow || !this.recipeBook.isVisible()) && super.isHovering(x, y, width, height, pointX, pointY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.recipeBook.mouseClicked(mouseX, mouseY, button)) {
            this.setFocused(this.recipeBook);
            return true;
        } else {
            return (!this.narrow || !this.recipeBook.isVisible()) && super.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.mouseDown) {
            this.mouseDown = false;
            return true;
        } else {
            return super.mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        return mouseX < (double)left || mouseY < (double)top || mouseX >= (double)(left + this.imageWidth) || mouseY >= (double)(top + this.imageHeight);
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int button, ContainerInput actionType) {
        super.slotClicked(slot, slotId, button, actionType);
        this.recipeBook.slotClicked(slot);
    }

    @Override
    public void recipesUpdated() {
        this.recipeBook.recipesUpdated();
    }

    @Override
    public RecipeBookComponent getRecipeBookComponent() {
        return this.recipeBook;
    }
}
