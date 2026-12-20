package net.shirojr.titanfabric.cca.component;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.Codec;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.StringRepresentableArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.TitanFabricComponents;
import net.shirojr.titanfabric.init.TitanFabricTags;
import org.ladysnake.cca.api.v3.component.Component;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;

import java.util.function.Predicate;

/**
 * Frostburn is a status where a living entity gets its max health limited.
 * <h3>General Parameters</h3>
 * <ul>
 *     <li><code>frostburnLimit</code> - targeted value of frostburn which will be kept after the build-up finished</li>
 *     <li><code>frostburnTickSpeed</code> - tick steps in which it will increase / decrease frostburn by {@link #CHANGE_AMOUNT}</li>
 * </ul>
 * <p>
 * To start frostburn, use {@link #setFrostburnLimit(float, boolean)} and make sure that the
 * {@link net.shirojr.titanfabric.init.TitanFabricStatusEffects#FROSTBURN TitanFabricStatusEffects#FROSTBURN} is applied
 */
public interface FrostburnComponent extends Component, ServerTickingComponent {
    Identifier IDENTIFIER = TitanFabric.getId("frostburn");
    float CHANGE_AMOUNT = 1.0f;
    float SAFETY_THRESHOLD = 2.0f;

    static FrostburnComponent get(LivingEntity entity) {
        return TitanFabricComponents.FROSTBURN.get(entity);
    }

    @SuppressWarnings("unused")
    LivingEntity getProvider();

    /**
     * @return missing health, excluding frostburned health
     */
    float getMissingHealth();

    /**
     * @return max health of {@link #getProvider() provider} excluding frostburned health
     */
    float getLimitedMaxHealth();

    int getFrostburnTickSpeedIncrease();

    void setFrostburnTickSpeedIncrease(int speed);

    int getFrostburnTickSpeedDecrease();

    void setFrostburnTickSpeedDecrease(int speed);

    float getFrostburn();

    /**
     * Sets new frostburn amount with respect to {@link #getProvider()}'s health.<br>
     * Consider using {@link #forceFrostburn(float, boolean)} if {@link #getProvider()} is allowed to lose health.
     *
     * @param newAmount  new frostburn value which is capped at a maximum of {@link #getProvider()}'s actual missing health
     * @param shouldSync sync to client side
     */
    void setFrostburn(float newAmount, boolean limitAmount, boolean shouldSync);

    /**
     * Forces new frostburn value by damaging the {@link #getProvider() provider} if necessary
     */
    void forceFrostburn(float newAmount, boolean shouldSync);

    /**
     * @return The target value which will eventually be reached by increasing {@link #getFrostburn() frostburn} using ticks
     */
    float getFrostburnLimit();

    void setFrostburnLimit(float limit, boolean shouldSync);

    Phase getPhase();

    void setPhase(Phase phase);

    boolean shouldMaintainFrostburn();

    float getMaxAllowedFrostburn();

    void equipmentChange(LivingEntity user, ItemStack oldStack, ItemStack newStack);

    void sync();

    enum Phase implements StringRepresentable {
        INCREASE, DECREASE;

        public static final Codec<Phase> CODEC = StringRepresentable.fromEnum(Phase::values);

        @Override
        public String getSerializedName() {
            return this.name();
        }

        public static class PhaseArgumentType extends StringRepresentableArgument<Phase> {
            private static final PhaseArgumentType INSTANCE = new PhaseArgumentType();
            public static final SerializableArgument.Type<PhaseArgumentType> TYPE =
                    SerializableArgument.singletonType(INSTANCE);

            private PhaseArgumentType() {
                super(Phase.CODEC, Phase::values);
            }

            @Override
            public SerializableArgument.Type<PhaseArgumentType> type() {
                return TYPE;
            }

            public static PhaseArgumentType phase() {
                return INSTANCE;
            }

            public static Phase getPhase(CommandContext<CommandSourceStack> context, String id) {
                return context.getArgument(id, Phase.class);
            }
        }
    }
}
