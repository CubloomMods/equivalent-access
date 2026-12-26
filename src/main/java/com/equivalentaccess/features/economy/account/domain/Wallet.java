package com.equivalentaccess.features.economy.account.domain;

/** A player's coins, in copper, as far as an operation that charges or pays needs them. */
public interface Wallet {
    /** Takes the copper if the player has it; takes nothing otherwise. */
    boolean tryCharge(long copper);

    /** Gives copper; false when the amount is negative. */
    boolean add(long copper);
}
