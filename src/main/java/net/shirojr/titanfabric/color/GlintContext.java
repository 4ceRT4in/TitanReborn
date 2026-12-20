package net.shirojr.titanfabric.color;

import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;

public final class GlintContext {
    private static final ThreadLocal<DyeColor> COLOR = new ThreadLocal<>();

    private GlintContext() {}

    public static void set(@Nullable DyeColor color) {
        if (color == null) COLOR.remove();
        else COLOR.set(color);
    }

    @Nullable
    public static DyeColor get() {
        return COLOR.get();
    }
}
