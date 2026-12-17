package net.shirojr.titanfabric.event.custom;

import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.player.Player;
import net.shirojr.titanfabric.render.renderer.ParachuteFeatureRenderer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ParachuteFeatureRendererEventHandler {
    private boolean isEquiped = false;
    private @Nullable Player player = null;

    //region getter & setter
    public boolean getEquiped() {
        return this.isEquiped;
    }

    public void setEquiped(boolean isEquiped) {
        this.isEquiped = isEquiped;
    }

    public @Nullable Player getPlayer() {
        return this.player;
    }

    public void setPlayer(@NotNull Player player) {
        this.player = player;
    }

    //endregion

    public static void register() {
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof AvatarRenderer) {
                registrationHelper.register(new ParachuteFeatureRenderer(entityRenderer, context.getModelSet()));
            }
        });
    }
}
