package com.equivalentaccess.features.economy.domain.gateways;

/** A player's coins as far as an operation that charges or pays needs them. */
public interface WalletGateway {
    /** Takes the money if the player has it; takes nothing otherwise. */
    boolean tryCharge(long amount);

    /** Gives all of the money; false, giving none, when it is negative or does not fit. */
    public boolean add(long amount);
}
