package com.equivalentaccess.shared.economy;

/** A player's EMC, as far as an operation that charges or pays needs it. */
public interface Wallet {
    /** Takes the EMC if the player has it; takes nothing otherwise. */
    boolean tryCharge(long emc);

    /** Gives EMC; false when the player has no account. */
    boolean add(long emc);
}
