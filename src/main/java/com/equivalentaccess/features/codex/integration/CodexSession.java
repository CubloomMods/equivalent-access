package com.equivalentaccess.features.codex.integration;

import net.minecraft.world.entity.player.Player;

/**
 * Marks the menu of an open Codex, so that a feature with a tab can refuse a message sent without
 * one.
 */
public interface CodexSession {
    /** Whether {@code player} has the Codex open, by a way that still holds. */
    static boolean isOpenFor(Player player) {
        return player.containerMenu instanceof CodexSession
                && player.containerMenu.stillValid(player);
    }
}
