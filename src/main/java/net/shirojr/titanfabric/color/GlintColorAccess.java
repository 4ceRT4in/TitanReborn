package net.shirojr.titanfabric.color;

import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;

public interface GlintColorAccess {
    void titanfabric$setGlintColor(@Nullable DyeColor color);

    @Nullable DyeColor titanfabric$getGlintColor();
}
