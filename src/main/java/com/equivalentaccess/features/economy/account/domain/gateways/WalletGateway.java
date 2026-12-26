package com.equivalentaccess.features.economy.account.domain.gateways;

/** A player's coins, in copper, as far as an operation that charges or pays needs them. */
public interface WalletGateway {
    /** Takes the copper if the player has it; takes nothing otherwise. */
    boolean tryCharge(long copper);

    /** Gives copper; false when the amount is negative. */
    public boolean add(long copper);
}
