package com.equivalentaccess.features.transmutation;

import moze_intel.projecte.gameObjs.container.TransmutationContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;

/** Server-side service: opens ProjectE's Transmutation menu for a player without any held item. */
public final class TransmutationOpener {
    private static final Component TITLE =
            Component.translatable("container.equivalent_access.transmutation");

    /** False for dead players and spectators. */
    private boolean canOpen(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator();
    }

    /** Opens the menu when the player may. */
    public void open(ServerPlayer player) {
        if (!canOpen(player)) return;
        // Extra data mirrors ProjectE's own tablet: first boolean = "opened from a hand item"
        // (false here).
        player.openMenu(
                new SimpleMenuProvider((id, inv, p) -> new TransmutationContainer(id, inv), TITLE),
                buf -> buf.writeBoolean(false));
    }
}
