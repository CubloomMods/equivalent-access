package com.equivalentaccess.features.codex.game.states;

import net.minecraft.world.entity.player.Player;

/**
 * Marks the menu of an open Codex, so that a feature with a tab can refuse a message sent without
 * one.
 */
public interface CodexSessionState {
    /** Whether {@code player} has the Codex open, by a way that still holds. */
    static boolean isOpenFor(Player player) {
        return player.containerMenu instanceof CodexSessionState
                && player.containerMenu.stillValid(player);
    }
}
