package com.equivalentaccess.features.economy.account.game.repositories;

import com.equivalentaccess.features.economy.account.AccountSlice;
import com.equivalentaccess.features.economy.account.domain.repositories.AccountRepository;
import com.equivalentaccess.features.economy.account.game.payloads.BalancePayload;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** An account in a player's saved data; every change is told to the player's client. */
public final class PlayerAccountRepository implements AccountRepository {
    /** Whose saved data this is. */
    private final ServerPlayer player;

    /** Reads and writes the data of this player. */
    public PlayerAccountRepository(ServerPlayer player) {
        this.player = player;
    }

    /** The player's saved copper. */
    @Override
    public long balance() {
        return player.getData(AccountSlice.BALANCE.get());
    }

    /** Saves a new balance. */
    @Override
    public void setBalance(long copper) {
        player.setData(AccountSlice.BALANCE.get(), copper);
        PacketDistributor.sendToPlayer(player, new BalancePayload(copper));
    }

    /** The saved ids of learned items. */
    @Override
    public Set<String> learned() {
        return Set.copyOf(player.getData(AccountSlice.LEARNED.get()));
    }

    /** Saves more learned items. */
    @Override
    public void addLearned(Set<String> itemIds) {
        Set<String> all = new HashSet<>(player.getData(AccountSlice.LEARNED.get()));
        all.addAll(itemIds);
        player.setData(AccountSlice.LEARNED.get(), all);
    }

    /** The saved pinned ids. */
    @Override
    public Set<String> favourites() {
        return Set.copyOf(player.getData(AccountSlice.FAVOURITES.get()));
    }

    /** Saves the pinned ids. */
    @Override
    public void setFavourites(Set<String> itemIds) {
        player.setData(AccountSlice.FAVOURITES.get(), new HashSet<>(itemIds));
    }

    /** The saved locked ids. */
    @Override
    public Set<String> locked() {
        return Set.copyOf(player.getData(AccountSlice.LOCKED.get()));
    }

    /** Saves the locked ids. */
    @Override
    public void setLocked(Set<String> itemIds) {
        player.setData(AccountSlice.LOCKED.get(), new HashSet<>(itemIds));
    }
}
