package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.features.bestiary.domain.ClaimedMilestones;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/** The rewards given, in a player's saved data. */
final class PlayerClaims implements ClaimedMilestones {
    /** Whose rewards these are. */
    private final ServerPlayer player;

    /** The rewards of this player. */
    PlayerClaims(ServerPlayer player) {
        this.player = player;
    }

    /** Whether the saved list holds this reward. */
    @Override
    public boolean claimed(String key) {
        return player.getData(BestiaryData.CLAIMED.get()).contains(key);
    }

    /** Saves the reward as given. */
    @Override
    public void claim(String key) {
        List<String> all = new ArrayList<>(player.getData(BestiaryData.CLAIMED.get()));
        all.add(key);
        player.setData(BestiaryData.CLAIMED.get(), all);
    }
}
