package com.equivalentaccess.features.economy.domain.gateways;

/** A player's coins as far as an operation that charges or pays needs them. */
public interface WalletGateway {
    /** Takes the money if the player has it; takes nothing otherwise. */
    boolean tryCharge(long amount);

    /** Gives money; false when the amount is negative. */
    public boolean add(long amount);
}
