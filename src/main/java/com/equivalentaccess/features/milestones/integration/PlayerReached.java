package com.equivalentaccess.features.milestones.integration;

import com.equivalentaccess.features.milestones.domain.ReachedMilestones;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;

/** The reached milestones in a player's saved data. */
final class PlayerReached implements ReachedMilestones {
    /** Whose milestones these are. */
    private final ServerPlayer player;

    /** The record of this player. */
    PlayerReached(ServerPlayer player) {
        this.player = player;
    }

    /** Ids from the saved data. */
    @Override
    public Set<String> ids() {
        return player.getData(MilestoneSlice.REACHED.get());
    }

    /** Stores a new set so the attachment is replaced. */
    @Override
    public void add(String id) {
        Set<String> updated = new HashSet<>(ids());
        updated.add(id);
        player.setData(MilestoneSlice.REACHED.get(), updated);
    }
}
