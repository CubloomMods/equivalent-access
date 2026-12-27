package com.equivalentaccess.features.codex.game.services;

import com.equivalentaccess.core.constants.Constants;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * What an item looks like once a player has merely had it. Some mods write bookkeeping onto a new
 * item as soon as it is in an inventory, which is no change the player would lose.
 */
final class BrandNewService {
    /** Holds functions only: never made. */
    private BrandNewService() {}

    /**
     * The changed components of a new {@code item} after one tick in the inventory of {@code
     * player}; none when the item's code fails, so that the player is asked instead.
     */
    static DataComponentPatch of(Item item, ServerPlayer player) {
        ItemStack fresh = new ItemStack(item);
        // another mod's code runs here and must not stop the server
        try {
            fresh.inventoryTick(player.level(), player, 0, false);
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.warn("Could not try out a new {}", item, ex);
            return DataComponentPatch.EMPTY;
        }
        return fresh.getComponentsPatch();
    }
}
