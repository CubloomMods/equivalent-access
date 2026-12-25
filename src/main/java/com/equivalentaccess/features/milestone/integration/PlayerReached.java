package com.equivalentaccess.features.milestone.integration;

import com.equivalentaccess.features.milestone.domain.ReachedMilestones;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;

/** The reached milestones in a player's saved data. */
final class PlayerReached implements ReachedMilestones {
    private final ServerPlayer player;

    PlayerReached(ServerPlayer player) {
        this.player = player;
    }

    @Override
    public Set<String> ids() {
        return player.getData(MilestoneSlice.REACHED.get());
    }

    @Override
    public void add(String id) {
        Set<String> updated = new HashSet<>(ids());
        updated.add(id);
        player.setData(MilestoneSlice.REACHED.get(), updated);
    }
}
