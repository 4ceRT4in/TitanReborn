package net.shirojr.titanfabric.screen.custom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.screen.handler.ExtendedInventoryScreenHandler;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;

public class ExtendedInventoryScreen extends AbstractContainerScreen<ExtendedInventoryScreenHandler> {
    public static final Identifier TEXTURE = TitanFabric.getId("textures/gui/extended_inventory.png");

    private static boolean cursorPositionPending;
    private static float pendingCursorX;
    private static float pendingCursorY;

    private final EffectsInInventory effects;
    private boolean narrow;
    private boolean recipeBookOpen;
    private boolean mouseDown;

    public ExtendedInventoryScreen(ExtendedInventoryScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title == null ? Component.empty() : title, 176, 166);
        this.effects = new EffectsInInventory(this);
    }

    public static void rememberCursorPosition(Minecraft client) {
        if (client.mouseHandler == null || client.getWindow() == null) return;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer x = stack.mallocFloat(1);
            FloatBuffer y = stack.mallocFloat(1);
            SDLMouse.SDL_GetMouseState(x, y);
            pendingCursorX = x.get(0);
            pendingCursorY = y.get(0);
            cursorPositionPending = true;
        }
    }

    private void restoreCursorPosition() {
        if (!cursorPositionPending || this.minecraft == null || this.minecraft.mouseHandler == null) return;
        cursorPositionPending = false;
        SDLMouse.SDL_WarpMouseInWindow(this.minecraft.getWindow().handle(), pendingCursorX, pendingCursorY);
        this.minecraft.mouseHandler.resyncMousePosition();
    }

    @Override
    protected void init() {
        super.init();
        this.restoreCursorPosition();
        this.titleLabelX = 86;
        this.titleLabelY = 6;
        this.inventoryLabelX = this.titleLabelX;
        if (this.minecraft == null || this.minecraft.player == null || this.minecraft.gameMode == null) return;
        if (this.minecraft.player.hasInfiniteMaterials()) {
            this.minecraft.setScreenAndShow(new CreativeModeInventoryScreen(
                    this.minecraft.player,
                    this.minecraft.player.connection.enabledFeatures(),
                    this.minecraft.options.operatorItemsTab().get()));
            return;
        }
        this.narrow = this.width < 379;
        this.addRenderableWidget(new ImageButton(
                this.leftPos + 104, this.height / 2 - 22, 20, 18,
                RecipeBookComponent.RECIPE_BUTTON_SPRITES,
                button -> {
                    this.recipeBookOpen = !this.recipeBookOpen;
                    this.mouseDown = true;
                }
        ));
        Button backButton = Button.builder(Component.translatable("screen.titanfabric.save_inventory_arrow2"),
                button -> this.minecraft.setScreenAndShow(new InventoryScreen(this.minecraft.player)))
                .bounds(this.leftPos + 2, this.height / 2 - 106, 20, 20)
                .build();
        this.addRenderableWidget(backButton);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        this.effects.extractRenderState(graphics);
        super.extractRenderState(graphics);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        if (this.minecraft == null || this.minecraft.player == null) return;
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0,
                this.imageWidth, this.imageHeight, 256, 256);
        EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics,
                this.leftPos + 26, this.topPos + 8, this.leftPos + 75, this.topPos + 78,
                30, 0.0625F, this.minecraft.player);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        graphics.text(this.font, Component.translatable("screen.titanfabric.extended_inventory.title"),
                this.titleLabelX, this.titleLabelY, 0x404040, false);
    }

    @Override
    protected boolean isHovering(int x, int y, int width, int height, double pointX, double pointY) {
        return (!this.narrow || !this.recipeBookOpen)
                && super.isHovering(x, y, width, height, pointX, pointY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.narrow && this.recipeBookOpen) {
            boolean recipeButton = event.x() >= this.leftPos + 104
                    && event.x() < this.leftPos + 124
                    && event.y() >= this.height / 2 - 22
                    && event.y() < this.height / 2 - 4;
            if (!recipeButton) return false;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.mouseDown) {
            this.mouseDown = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY) {
        return mouseX < this.leftPos || mouseY < this.topPos
                || mouseX >= this.leftPos + this.imageWidth
                || mouseY >= this.topPos + this.imageHeight;
    }

    @Override
    protected void slotClicked(SlotWidget slot, int slotId, int button, ContainerInput actionType) {
        super.slotClicked(slot, slotId, button, actionType);
    }
}
