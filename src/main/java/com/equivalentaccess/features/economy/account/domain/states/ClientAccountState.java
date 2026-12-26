package com.equivalentaccess.features.economy.account.domain.states;

/** What the client was last told about its own account. Holds no authority. */
public final class ClientAccountState {
    /** The balance the server last sent, in copper; the client never changes it. */
    private long balance;

    /** Copper held. */
    public long balance() {
        return balance;
    }

    /** Takes the balance the server sent. */
    public void setBalance(long copper) {
        balance = copper;
    }
}
