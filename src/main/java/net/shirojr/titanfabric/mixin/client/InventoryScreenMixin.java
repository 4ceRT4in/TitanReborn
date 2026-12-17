package net.shirojr.titanfabric.mixin.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.shirojr.titanfabric.network.packet.ExtendedInventoryOpenPacket;
import net.shirojr.titanfabric.screen.custom.ExtendedInventoryScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.function.Supplier;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends EffectRenderingInventoryScreen<InventoryMenu> implements RecipeUpdateListener {
    @Shadow
    @Final
    private RecipeBookComponent recipeBook;

    @Unique
    private static final Button.CreateNarration DEFAULT_NARRATION_SUPPLIER = Supplier::get;


    public InventoryScreenMixin(InventoryMenu screenHandler, Inventory playerInventory, Component text) {
        super(screenHandler, playerInventory, text);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void titanfabric$addInventoryScreenElements(CallbackInfo ci) {
        if (this.minecraft == null || this.minecraft.player == null) return;
        int buttonX = (this.width - this.imageWidth) / 2;
        var builder = Button.builder(Component.translatable("screen.titanfabric.save_inventory_arrow1"), button -> {
            ExtendedInventoryScreen.rememberCursorPosition(this.minecraft);
            LocalPlayer player = this.minecraft.player;
            new ExtendedInventoryOpenPacket(player.getId(), Optional.of(player.getId())).sendPacket();
        });
        builder.bounds(buttonX + 2, this.height / 2 - 106, 20, 20);
        builder.createNarration(DEFAULT_NARRATION_SUPPLIER);
        Button buttonWidget = builder.build();
        this.addRenderableWidget(buttonWidget);
    }
}
