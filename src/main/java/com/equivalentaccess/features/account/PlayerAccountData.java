package com.equivalentaccess.features.account;

import java.util.HashSet;
import java.util.List;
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
        PacketDistributor.sendToPlayer(player, new LearnedPayload(List.copyOf(all)));
    }
}
