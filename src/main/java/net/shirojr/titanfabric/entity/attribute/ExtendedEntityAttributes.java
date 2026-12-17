package net.shirojr.titanfabric.entity.attribute;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.shirojr.titanfabric.TitanFabric;

public class ExtendedEntityAttributes {
    public static final Holder<Attribute> GENERIC_CRIT_MODIFIER = register(
            "generic.crit_modifier", new RangedAttribute("tooltip.titanfabric.attribute.critModifier", 1.2, 0.0, 2048.0)
    );

    private static Holder<Attribute> register(String id, Attribute attribute) {
        return Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, TitanFabric.getId(id), attribute);
    }
}
