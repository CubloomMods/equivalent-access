package com.equivalentaccess.features.economy.account;

import net.minecraft.server.level.ServerPlayer;

/** The accounts of players, for the features that charge, pay or teach. */
public final class Accounts {
    /** The account of this player. */
    public Account of(ServerPlayer player) {
        return new Account(new PlayerAccountData(player));
    }
}
