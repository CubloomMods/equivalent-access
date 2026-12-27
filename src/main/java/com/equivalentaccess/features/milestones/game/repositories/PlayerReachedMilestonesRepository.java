package com.equivalentaccess.features.milestones.game.repositories;

import com.equivalentaccess.features.milestones.MilestoneSlice;
import com.equivalentaccess.features.milestones.domain.repositories.ReachedMilestonesRepository;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;

/** The reached milestones in a player's saved data. */
public final class PlayerReachedMilestonesRepository implements ReachedMilestonesRepository {
    /** Whose milestones these are. */
    private final ServerPlayer player;

    /** The record of this player. */
    public PlayerReachedMilestonesRepository(ServerPlayer player) {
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
