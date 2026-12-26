package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.features.bestiary.domain.ClaimedMilestones;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/** The rewards given, in a player's saved data. */
final class PlayerClaims implements ClaimedMilestones {
    private final ServerPlayer player;

    PlayerClaims(ServerPlayer player) {
        this.player = player;
    }

    @Override
    public boolean claimed(String key) {
        return player.getData(BestiaryData.CLAIMED.get()).contains(key);
    }

    @Override
    public void claim(String key) {
        List<String> all = new ArrayList<>(player.getData(BestiaryData.CLAIMED.get()));
        all.add(key);
        player.setData(BestiaryData.CLAIMED.get(), all);
    }
}
