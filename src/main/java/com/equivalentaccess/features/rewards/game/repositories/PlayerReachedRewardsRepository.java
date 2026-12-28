package com.equivalentaccess.features.rewards.game.repositories;

import com.equivalentaccess.features.rewards.RewardSlice;
import com.equivalentaccess.features.rewards.domain.repositories.ReachedRewardsRepository;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;

/** The reached rewards in a player's saved data. */
public final class PlayerReachedRewardsRepository implements ReachedRewardsRepository {
    /** Whose rewards these are. */
    private final ServerPlayer player;

    /** The record of this player. */
    public PlayerReachedRewardsRepository(ServerPlayer player) {
        this.player = player;
    }

    /** Ids from the saved data. */
    @Override
    public Set<String> ids() {
        return player.getData(RewardSlice.REACHED.get());
    }

    /** Stores a new set so the attachment is replaced. */
    @Override
    public void add(String id) {
        Set<String> updated = new HashSet<>(ids());
        updated.add(id);
        player.setData(RewardSlice.REACHED.get(), updated);
    }
}
