package com.equivalentaccess.features.account;

/** What the client was last told about its own account. Holds no authority. */
public final class ClientAccount {
    private long balance;

    /** Copper held. */
    public long balance() {
        return balance;
    }

    void setBalance(long copper) {
        balance = copper;
    }
}
