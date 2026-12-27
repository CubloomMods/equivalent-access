package com.equivalentaccess.features.economy.game.repositories;

import com.equivalentaccess.features.economy.domain.repositories.AccountRepository;
import com.equivalentaccess.features.economy.game.payloads.BalancePayload;
import com.equivalentaccess.features.economy.game.registries.AccountDataRegistry;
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
        return player.getData(AccountDataRegistry.BALANCE.get());
    }

    /** Saves a new balance. */
    @Override
    public void setBalance(long copper) {
        player.setData(AccountDataRegistry.BALANCE.get(), copper);
        PacketDistributor.sendToPlayer(player, new BalancePayload(copper));
    }

    /** The saved ids of learned items. */
    @Override
    public Set<String> learned() {
        return Set.copyOf(player.getData(AccountDataRegistry.LEARNED.get()));
    }

    /** Saves more learned items. */
    @Override
    public void addLearned(Set<String> itemIds) {
        Set<String> all = new HashSet<>(player.getData(AccountDataRegistry.LEARNED.get()));
        all.addAll(itemIds);
        player.setData(AccountDataRegistry.LEARNED.get(), all);
    }

    /** The saved pinned ids. */
    @Override
    public Set<String> favourites() {
        return Set.copyOf(player.getData(AccountDataRegistry.FAVOURITES.get()));
    }

    /** Saves the pinned ids. */
    @Override
    public void setFavourites(Set<String> itemIds) {
        player.setData(AccountDataRegistry.FAVOURITES.get(), new HashSet<>(itemIds));
    }

    /** The saved locked ids. */
    @Override
    public Set<String> locked() {
        return Set.copyOf(player.getData(AccountDataRegistry.LOCKED.get()));
    }

    /** Saves the locked ids. */
    @Override
    public void setLocked(Set<String> itemIds) {
        player.setData(AccountDataRegistry.LOCKED.get(), new HashSet<>(itemIds));
    }
}
