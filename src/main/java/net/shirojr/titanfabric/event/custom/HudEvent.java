package net.shirojr.titanfabric.event.custom;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.render.renderer.ArrowSelectionHudRenderer;
import net.shirojr.titanfabric.render.renderer.FrostburnHudRenderer;
import net.shirojr.titanfabric.render.renderer.RecoveryBufferHudRenderer;

public class HudEvent {
    public static void register() {
        HudElementRegistry.addLast(TitanFabric.getId("selected_arrow_hud"), new ArrowSelectionHudRenderer());
        HudElementRegistry.addLast(TitanFabric.getId("frostburn_hud"), FrostburnHudRenderer.getInstance());
        HudElementRegistry.addLast(TitanFabric.getId("recovery_buffer_hud"), new RecoveryBufferHudRenderer());
    }
}
