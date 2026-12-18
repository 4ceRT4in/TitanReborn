package net.shirojr.titanfabric.init;

import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.cca.component.FrostburnComponent;

public class TitanFabricCommandArgumentTypes {
    static {
        SerializableArgument.Type<FrostburnComponent.Phase.PhaseArgumentType> type =
                FrostburnComponent.Phase.PhaseArgumentType.TYPE;
        Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, TitanFabric.getId("frostburn_phase"), type);
    }

    public static void initialize() {
        // static initialisation
    }
}
