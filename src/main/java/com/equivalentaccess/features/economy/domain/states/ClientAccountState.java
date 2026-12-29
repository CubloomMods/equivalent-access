package com.equivalentaccess.features.economy.domain.states;

/** What the client was last told about its own account. Holds no authority. */
public final class ClientAccountState {
    /** The balance the server last sent,; the client never changes it. */
    private long balance;

    /** Money held. */
    public long balance() {
        return balance;
    }

    /** Takes the balance the server sent. */
    public void setBalance(long amount) {
        balance = amount;
    }
}
