package com.equivalentaccess.features.bestiary.game.repositories;

import com.equivalentaccess.features.bestiary.domain.repositories.ClaimedMilestonesRepository;
import com.equivalentaccess.features.bestiary.game.registries.BestiaryDataRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/** The rewards given, in a player's saved data. */
public final class PlayerClaimedMilestonesRepository implements ClaimedMilestonesRepository {
    /** Whose rewards these are. */
    private final ServerPlayer player;

    /** The rewards of this player. */
    public PlayerClaimedMilestonesRepository(ServerPlayer player) {
        this.player = player;
    }

    /** Whether the saved list holds this reward. */
    @Override
    public boolean claimed(String key) {
        return player.getData(BestiaryDataRegistry.CLAIMED.get()).contains(key);
    }

    /** Saves the reward as given. */
    @Override
    public void claim(String key) {
        List<String> all = new ArrayList<>(player.getData(BestiaryDataRegistry.CLAIMED.get()));
        all.add(key);
        player.setData(BestiaryDataRegistry.CLAIMED.get(), all);
    }
}
