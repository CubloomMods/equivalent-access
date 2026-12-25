package com.equivalentaccess.features.account;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** An account in a player's saved data; every change is told to the player's client. */
final class PlayerAccountData implements AccountData {
    private final ServerPlayer player;

    PlayerAccountData(ServerPlayer player) {
        this.player = player;
    }

    @Override
    public long balance() {
        return player.getData(AccountSlice.BALANCE.get());
    }

    @Override
    public void setBalance(long copper) {
        player.setData(AccountSlice.BALANCE.get(), copper);
        PacketDistributor.sendToPlayer(player, new BalancePayload(copper));
    }

    @Override
    public Set<String> learned() {
        return Set.copyOf(player.getData(AccountSlice.LEARNED.get()));
    }

    @Override
    public void addLearned(Set<String> itemIds) {
        Set<String> all = new HashSet<>(player.getData(AccountSlice.LEARNED.get()));
        all.addAll(itemIds);
        player.setData(AccountSlice.LEARNED.get(), all);
    }

    @Override
    public Set<String> favourites() {
        return Set.copyOf(player.getData(AccountSlice.FAVOURITES.get()));
    }

    @Override
    public void setFavourites(Set<String> itemIds) {
        player.setData(AccountSlice.FAVOURITES.get(), new HashSet<>(itemIds));
    }

    @Override
    public Set<String> locked() {
        return Set.copyOf(player.getData(AccountSlice.LOCKED.get()));
    }

    @Override
    public void setLocked(Set<String> itemIds) {
        player.setData(AccountSlice.LOCKED.get(), new HashSet<>(itemIds));
    }
}
