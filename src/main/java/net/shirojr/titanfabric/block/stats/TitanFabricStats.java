package net.shirojr.titanfabric.block.stats;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.shirojr.titanfabric.TitanFabric;

public class TitanFabricStats {
    public static final Identifier USED_ADVANCED_ANVIL = registerDefaultStat("used_advanced_anvil");

    private static Identifier registerDefaultStat(String name) {
        Identifier identifier = TitanFabric.getId(name);
        Registry.register(BuiltInRegistries.CUSTOM_STAT, name, identifier);
        Stats.CUSTOM.get(identifier, StatFormatter.DEFAULT);
        return identifier;
    }

    public static void register() {
    }
}
