package com.equivalentaccess.features.bestiary.game.repositories;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.domain.entities.ProgressEntity;
import com.equivalentaccess.features.bestiary.domain.repositories.KillBookRepository;
import com.equivalentaccess.features.bestiary.game.registries.BestiaryDataRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.AttachmentType;

/** The kills in a player's saved data. */
public final class PlayerKillBookRepository implements KillBookRepository {
    /** Whose kills these are. */
    private final ServerPlayer player;

    /** The book of this player. */
    public PlayerKillBookRepository(ServerPlayer player) {
        this.player = player;
    }

    /** Both saved counts of a creature. */
    @Override
    public ProgressEntity of(String entityId) {
        return new ProgressEntity(
                player.getData(BestiaryDataRegistry.KILLS.get()).getOrDefault(entityId, 0),
                player.getData(BestiaryDataRegistry.SIGIL_KILLS.get()).getOrDefault(entityId, 0));
    }

    /** Adds one kill to the matching count. */
    @Override
    public void record(String entityId, boolean summoned) {
        AttachmentType<Map<String, Integer>> type =
                summoned
                        ? BestiaryDataRegistry.SIGIL_KILLS.get()
                        : BestiaryDataRegistry.KILLS.get();
        Map<String, Integer> counts = new HashMap<>(player.getData(type));
        counts.merge(entityId, 1, Integer::sum);
        player.setData(type, counts);
    }

    /** The saved ids of drops seen. */
    @Override
    public List<String> drops(String entityId) {
        return List.copyOf(
                player.getData(BestiaryDataRegistry.DROPS.get()).getOrDefault(entityId, List.of()));
    }

    /** Saves new drops, up to the most remembered. */
    @Override
    public void found(String entityId, List<String> itemIds) {
        Set<String> all = new LinkedHashSet<>(drops(entityId));
        all.addAll(itemIds);
        Map<String, List<String>> seen =
                new HashMap<>(player.getData(BestiaryDataRegistry.DROPS.get()));
        seen.put(entityId, all.stream().limit(Constants.Bestiary.DROPS_REMEMBERED).toList());
        player.setData(BestiaryDataRegistry.DROPS.get(), seen);
    }

    /** Whether the creature is pinned. */
    @Override
    public boolean favourite(String entityId) {
        return player.getData(BestiaryDataRegistry.FAVOURITES.get()).contains(entityId);
    }

    /** Pins the creature, or unpins it. */
    @Override
    public void toggleFavourite(String entityId) {
        List<String> pinned =
                new ArrayList<>(player.getData(BestiaryDataRegistry.FAVOURITES.get()));
        if (!pinned.remove(entityId)) pinned.add(entityId);
        player.setData(BestiaryDataRegistry.FAVOURITES.get(), pinned);
    }
}
