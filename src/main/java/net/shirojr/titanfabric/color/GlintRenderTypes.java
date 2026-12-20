package net.shirojr.titanfabric.color;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuSampler;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.mixin.client.RenderSetupAccessor;
import net.shirojr.titanfabric.mixin.client.RenderTypeAccessor;
import net.shirojr.titanfabric.mixin.client.TextureBindingAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

/** Keeps the vanilla pipeline and changes only its GlintSampler binding. */
public final class GlintRenderTypes {
    private static final Map<RenderType, Map<DyeColor, RenderType>> CACHE = new ConcurrentHashMap<>();

    private GlintRenderTypes() {}

    public static RenderType recolor(RenderType original, @Nullable DyeColor color) {
        if (color == null) return original;
        return CACHE.computeIfAbsent(original, ignored -> new ConcurrentHashMap<>())
                .computeIfAbsent(color, dye -> create(original, dye));
    }

    private static RenderType create(RenderType original, DyeColor color) {
        RenderSetup oldSetup = ((RenderTypeAccessor) original).titanfabric$getState();
        RenderSetupAccessor old = (RenderSetupAccessor) (Object) oldSetup;
        if (!old.titanfabric$getTextures().containsKey("GlintSampler")) return original;

        Function<OitStage, RenderPipeline> pipeline = old.titanfabric$getPipelineProvider();
        RenderSetup.RenderSetupBuilder builder = RenderSetup.builder(pipeline);
        for (Map.Entry<String, ?> entry : old.titanfabric$getTextures().entrySet()) {
            TextureBindingAccessor binding = (TextureBindingAccessor) entry.getValue();
            Identifier location = entry.getKey().equals("GlintSampler")
                    ? TitanFabric.getId("textures/glints/glint_" + color.getName() + ".png")
                    : binding.titanfabric$getLocation();
            Supplier<GpuSampler> sampler = binding.titanfabric$getSampler();
            builder.withTexture(entry.getKey(), location, sampler);
        }
        if (old.titanfabric$usesLightmap()) builder.useLightmap();
        if (old.titanfabric$usesOverlay()) builder.useOverlay();
        if (old.titanfabric$affectsCrumbling()) builder.affectsCrumbling();
        if (old.titanfabric$sortsOnUpload()) builder.sortOnUpload();
        builder.setLayeringTransform(old.titanfabric$getLayeringTransform());
        builder.setTextureTransform(old.titanfabric$getTextureTransform());
        String outlineTexture = old.titanfabric$getOutlineTextureName();
        if (outlineTexture == null) builder.setOutline(old.titanfabric$getOutlineProperty());
        else builder.setOutline(old.titanfabric$getOutlineProperty(), outlineTexture);
        if (old.titanfabric$forcesSolidModelPhase()) builder.withForcedSolidModelPhase();
        return RenderType.create("titanfabric_glint_" + color.getName() + "_" + System.identityHashCode(original),
                builder.createRenderSetup());
    }
}
