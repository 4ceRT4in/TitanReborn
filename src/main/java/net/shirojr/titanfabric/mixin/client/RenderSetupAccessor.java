package net.shirojr.titanfabric.mixin.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.function.Function;

@Mixin(RenderSetup.class)
public interface RenderSetupAccessor {
    @Accessor("pipelineProvider") Function<OitStage, RenderPipeline> titanfabric$getPipelineProvider();
    @Accessor("textures") Map<String, ?> titanfabric$getTextures();
    @Accessor("textureTransform") TextureTransform titanfabric$getTextureTransform();
    @Accessor("layeringTransform") LayeringTransform titanfabric$getLayeringTransform();
    @Accessor("outlineProperty") RenderSetup.OutlineProperty titanfabric$getOutlineProperty();
    @Accessor("outlineTextureName") String titanfabric$getOutlineTextureName();
    @Accessor("useLightmap") boolean titanfabric$usesLightmap();
    @Accessor("useOverlay") boolean titanfabric$usesOverlay();
    @Accessor("affectsCrumbling") boolean titanfabric$affectsCrumbling();
    @Accessor("sortOnUpload") boolean titanfabric$sortsOnUpload();
    @Accessor("forceSolidModelPhase") boolean titanfabric$forcesSolidModelPhase();
}
