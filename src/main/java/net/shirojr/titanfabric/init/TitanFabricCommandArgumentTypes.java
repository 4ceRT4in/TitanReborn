package net.shirojr.titanfabric.init;

import com.mojang.brigadier.arguments.ArgumentType;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.cca.component.FrostburnComponent;

@SuppressWarnings("unused")
public class TitanFabricCommandArgumentTypes {
    static {
        register(
                "frostburn_phase",
                FrostburnComponent.Phase.PhaseArgumentType.class,
                SingletonArgumentInfo.contextFree(FrostburnComponent.Phase.PhaseArgumentType::phase)
        );
    }

    @SuppressWarnings("SameParameterValue")
    private static <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void register(
            String name,
            Class<? extends A> clazz,
            ArgumentTypeInfo<A, T> serializer) {
        ArgumentTypeRegistry.registerArgumentType(TitanFabric.getId(name), clazz, serializer);
    }

    public static void initialize() {
        // static initialisation
    }
}
