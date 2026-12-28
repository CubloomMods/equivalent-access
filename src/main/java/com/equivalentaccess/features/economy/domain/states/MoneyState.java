package com.equivalentaccess.features.economy.domain.states;

import com.equivalentaccess.features.economy.domain.entities.MoneyEntity;

/**
 * The coins amounts are written in: the server's own, or what the server last told this client.
 * Kept in one place for the game to read, as amounts are written from everywhere.
 */
public final class MoneyState {
    /** The coins in use. */
    private static volatile MoneyEntity current = MoneyEntity.DEFAULT;

    /** Holds the one value: never made. */
    private MoneyState() {}

    /** The coins to write with. */
    public static MoneyEntity current() {
        return current;
    }

    /** Takes the pack's coins. */
    public static void replace(MoneyEntity money) {
        current = money;
    }
}
