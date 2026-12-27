package com.equivalentaccess.features.surveyor.game.gateways;

import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.CompassInventoryGateway;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;
import com.equivalentaccess.features.surveyor.game.mappers.CompassStackMapper;
import com.equivalentaccess.features.surveyor.game.registries.CompassItemsRegistry;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The compasses in a player's inventory and on their cursor. */
public final class PlayerCompassInventoryGateway implements CompassInventoryGateway {
    /** Whose inventory. */
    private final ServerPlayer player;

    /** The compass item. */
    private final Item item;

    /** The place a compass is handed out for, when one is. */
    private final Optional<PlaceEntity> place;

    /** What the player's compasses found. */
    private final OwnedCompassRepository owned;

    /** The inventory of {@code player}, for handing out the compass of {@code place}. */
    public PlayerCompassInventoryGateway(
            ServerPlayer player,
            Item item,
            Optional<PlaceEntity> place,
            OwnedCompassRepository owned) {
        this.player = player;
        this.item = item;
        this.place = place;
        this.owned = owned;
    }

    /** Looks in every inventory slot and on the cursor. */
    @Override
    public boolean carries(String id) {
        return is(player.containerMenu.getCarried(), id)
                || player.getInventory().contains(stack -> is(stack, id));
    }

    /** Adds it to the main inventory. */
    @Override
    public boolean give(String id) {
        if (place.isEmpty() || player.getInventory().getFreeSlot() < 0) return false;
        return player.getInventory()
                .add(
                        CompassStackMapper.map(
                                item, place.get(), player.getUUID(), owned.lastFound(id)));
    }

    /** Empties every slot holding one. */
    @Override
    public void take(String id) {
        if (is(player.containerMenu.getCarried(), id)) {
            player.containerMenu.setCarried(ItemStack.EMPTY);
        }
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (is(player.getInventory().getItem(slot), id)) {
                player.getInventory().setItem(slot, ItemStack.EMPTY);
            }
        }
    }

    /** Whether the stack is the compass of this place. */
    private static boolean is(ItemStack stack, String id) {
        return id.equals(stack.get(CompassItemsRegistry.PLACE.get()));
    }
}
