package com.equivalentaccess.features.economy.game.services;

import com.equivalentaccess.features.economy.domain.entities.AccountEntity;
import com.equivalentaccess.features.economy.game.repositories.PlayerAccountRepository;
import net.minecraft.server.level.ServerPlayer;

/** The accounts of players, for the features that charge, pay or teach. */
public final class AccountsService {
    /** The account of this player. */
    public AccountEntity of(ServerPlayer player) {
        return new AccountEntity(new PlayerAccountRepository(player));
    }
}
