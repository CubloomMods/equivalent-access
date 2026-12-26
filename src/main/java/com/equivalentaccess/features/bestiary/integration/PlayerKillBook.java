package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.features.bestiary.domain.KillBook;
import com.equivalentaccess.features.bestiary.domain.Progress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.AttachmentType;

/** The kills in a player's saved data. */
final class PlayerKillBook implements KillBook {
    /** Whose kills these are. */
    private final ServerPlayer player;

    /** The book of this player. */
    PlayerKillBook(ServerPlayer player) {
        this.player = player;
    }

    /** Both saved counts of a creature. */
    @Override
    public Progress of(String entityId) {
        return new Progress(
                player.getData(BestiaryData.KILLS.get()).getOrDefault(entityId, 0),
                player.getData(BestiaryData.SIGIL_KILLS.get()).getOrDefault(entityId, 0));
    }

    /** Adds one kill to the matching count. */
    @Override
    public void record(String entityId, boolean summoned) {
        AttachmentType<Map<String, Integer>> type =
                summoned ? BestiaryData.SIGIL_KILLS.get() : BestiaryData.KILLS.get();
        Map<String, Integer> counts = new HashMap<>(player.getData(type));
        counts.merge(entityId, 1, Integer::sum);
        player.setData(type, counts);
    }

    /** The saved ids of drops seen. */
    @Override
    public List<String> drops(String entityId) {
        return List.copyOf(
                player.getData(BestiaryData.DROPS.get()).getOrDefault(entityId, List.of()));
    }

    /** Saves new drops, up to the most remembered. */
    @Override
    public void found(String entityId, List<String> itemIds) {
        Set<String> all = new LinkedHashSet<>(drops(entityId));
        all.addAll(itemIds);
        Map<String, List<String>> seen = new HashMap<>(player.getData(BestiaryData.DROPS.get()));
        seen.put(entityId, all.stream().limit(BestiaryConstants.DROPS_REMEMBERED).toList());
        player.setData(BestiaryData.DROPS.get(), seen);
    }

    /** Whether the creature is pinned. */
    @Override
    public boolean favourite(String entityId) {
        return player.getData(BestiaryData.FAVOURITES.get()).contains(entityId);
    }

    /** Pins the creature, or unpins it. */
    @Override
    public void toggleFavourite(String entityId) {
        List<String> pinned = new ArrayList<>(player.getData(BestiaryData.FAVOURITES.get()));
        if (!pinned.remove(entityId)) pinned.add(entityId);
        player.setData(BestiaryData.FAVOURITES.get(), pinned);
    }
}
