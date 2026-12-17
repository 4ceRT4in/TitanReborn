package net.shirojr.titanfabric;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.cca.component.DiamondAbsorptionComponent;
import net.shirojr.titanfabric.cca.component.ExtendedInventoryComponent;
import net.shirojr.titanfabric.cca.component.FrostburnComponent;
import net.shirojr.titanfabric.cca.component.RecoveryBufferComponent;
import net.shirojr.titanfabric.cca.implementation.DiamondAbsorptionComponentImpl;
import net.shirojr.titanfabric.cca.implementation.EntityExtendedInventoryImpl;
import net.shirojr.titanfabric.cca.implementation.FrostburnComponentImpl;
import net.shirojr.titanfabric.cca.implementation.GlobalExtendedInventoryImpl;
import net.shirojr.titanfabric.cca.implementation.RecoveryBufferComponentImpl;
import net.shirojr.titanfabric.cca.implementation.TeamExtendedInventoryImpl;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.scoreboard.ScoreboardComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.scoreboard.ScoreboardComponentInitializer;

/**
 * <h1>Cardinal Components API Entrypoints</h1>
 * <h2>Extended Inventory</h2>
 * To work with TitanFabric's extended inventories, check out {@link ExtendedInventoryComponent}<br><br>
 * To access the component you generally want to use
 * <ul>
 *     <li>{@link ExtendedInventoryComponent#getGlobal(Level)} (persistent even over dimensions)</li>
 *     <li>{@link ExtendedInventoryComponent#getTeamOrEntity(LivingEntity)}</li>
 * </ul>
 * ... for most interactions.<br><br>
 * <p>
 * Extended Inventories will remember, if they should drop their content. Extended Inventories drop their items using
 * {@link net.minecraft.world.Containers ItemScatterer} appropriately if their values allow for it.
 * Use Extended Inventories Getter {@link ExtendedInventoryComponent#shouldDropInventory() shouldDropInventory()} and
 * Setter {@link ExtendedInventoryComponent#setDropInventory(boolean, boolean) setDropInventory(boolean, boolean)} methods
 * to remove their contents and spawn them when the next player dies,
 * which is linked to it. The actual dropping of the inventory content is already being taken care of in
 * {@link net.shirojr.titanfabric.event.custom.DeathEvents DeathEvents} and
 * {@link net.shirojr.titanfabric.mixin.LivingEntityMixin LivingEntityMixin#dropExtendedInventories}.
 * The {@link net.minecraft.world.level.gamerules.GameRules#RULE_KEEPINVENTORY KEEP_INVENTORY} Gamerule is already
 * being considered when checking if the Extended Inventory should be dropped.<br><br>
 * For safety reasons, Global Extended Inventories can't be dropped and setting their value to be
 * droppable will result in {@link UnsupportedOperationException}
 *
 * <h3>Examples</h3>
 * <pre>
 * {@code
 *     private static Inventory getInventoryFromEntity(LivingEntity target) {
 *         return ExtendedInventoryComponent.getTeamOrEntity(target).getInventory();
 *     }
 * }
 * <pre>
 * <pre>
 * {@code
 *     private static void addTeamLives(Team team, int amount) {
 *         int newAmount = amount + 69; // just an example...
 *
 *         // ...
 *
 *         ExtendedInventoryComponent inventoryComponent = ExtendedInventoryComponent.getTeam(team);
 *
 *         inventoryComponent.setDropInventory(newAmount <= 0, true);
 *     }
 * }
 * <pre>
 *
 * <h2>Frostburn Effect</h2>
 *
 * An effect which limits the health of entities. This component is used to sync and ticking<br>
 *
 * <hr>
 *
 * @see <a href=https://ladysnake.org/wiki/cardinal-components-api/>Cardinal Components API</a>
 */
public class TitanFabricComponents implements EntityComponentInitializer, ScoreboardComponentInitializer {

    public static final ComponentKey<ExtendedInventoryComponent> EXTENDED_INVENTORY_GLOBAL =
            ComponentRegistry.getOrCreate(ExtendedInventoryComponent.IDENTIFIER_GLOBAL, ExtendedInventoryComponent.class);
    public static final ComponentKey<ExtendedInventoryComponent> EXTENDED_INVENTORY_TEAM =
            ComponentRegistry.getOrCreate(ExtendedInventoryComponent.IDENTIFIER_TEAM, ExtendedInventoryComponent.class);
    public static final ComponentKey<ExtendedInventoryComponent> EXTENDED_INVENTORY_ENTITY =
            ComponentRegistry.getOrCreate(ExtendedInventoryComponent.IDENTIFIER_ENTITY, ExtendedInventoryComponent.class);

    public static final ComponentKey<FrostburnComponent> FROSTBURN =
            ComponentRegistry.getOrCreate(FrostburnComponent.IDENTIFIER, FrostburnComponent.class);
    public static final ComponentKey<DiamondAbsorptionComponent> DIAMOND_ABSORPTION =
            ComponentRegistry.getOrCreate(DiamondAbsorptionComponent.IDENTIFIER, DiamondAbsorptionComponent.class);
    public static final ComponentKey<RecoveryBufferComponent> RECOVERY_BUFFER =
            ComponentRegistry.getOrCreate(RecoveryBufferComponent.IDENTIFIER, RecoveryBufferComponent.class);


    @Override
    public void registerScoreboardComponentFactories(ScoreboardComponentFactoryRegistry registry) {
        registry.registerScoreboardComponent(EXTENDED_INVENTORY_GLOBAL, GlobalExtendedInventoryImpl::new);
        registry.registerTeamComponent(EXTENDED_INVENTORY_TEAM, TeamExtendedInventoryImpl::new);
    }

    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerFor(LivingEntity.class, EXTENDED_INVENTORY_ENTITY, EntityExtendedInventoryImpl::new);
        registry.registerFor(LivingEntity.class, FROSTBURN, FrostburnComponentImpl::new);
        registry.registerFor(LivingEntity.class, DIAMOND_ABSORPTION, DiamondAbsorptionComponentImpl::new);
        registry.registerFor(LivingEntity.class, RECOVERY_BUFFER, RecoveryBufferComponentImpl::new);
    }
}
