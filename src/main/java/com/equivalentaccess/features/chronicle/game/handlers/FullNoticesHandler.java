package com.equivalentaccess.features.chronicle.game.handlers;

import com.equivalentaccess.features.chronicle.IncomeSlice;
import com.equivalentaccess.features.chronicle.domain.calculators.ChronicleViewCalculator;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.features.chronicle.domain.services.StoryStoresService;
import com.equivalentaccess.features.chronicle.domain.states.FullWatchState;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleFullPayload;
import com.equivalentaccess.features.chronicle.game.repositories.PlayerChronicleRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Tells online players when their stories fill, whether or not the Codex is open. */
public final class FullNoticesHandler {
    /** What can fill. */
    private final StoryRepository stories;

    /** What each holds and how much it can. */
    private final StoryStoresService stores;

    /** What each online player has been told. */
    private final Map<UUID, FullWatchState> watches = new HashMap<>();

    /** Watches the pack's stories. */
    public FullNoticesHandler(StoryRepository stories, StoryStoresService stores) {
        this.stories = stories;
        this.stores = stores;
    }

    /** Sends the player the stories that filled since the last look. */
    public void check(ServerPlayer player) {
        PlayerChronicleRepository chronicle = new PlayerChronicleRepository(player);
        long now = IncomeSlice.gameTime(player);
        List<String> full = new ArrayList<>();
        for (StoryEntity g : stories.all()) {
            long capacity = stores.capacity(g, chronicle.owned(g.id()));
            if (ChronicleViewCalculator.full(stores.at(chronicle, g, now).amount(), capacity))
                full.add(g.id());
        }
        List<String> names =
                watches
                        .computeIfAbsent(player.getUUID(), id -> new FullWatchState())
                        .newlyFull(full)
                        .stream()
                        .flatMap(id -> stories.find(id).stream())
                        .map(StoryEntity::name)
                        .toList();
        if (!names.isEmpty()) {
            PacketDistributor.sendToPlayer(player, new ChronicleFullPayload(names));
        }
    }

    /** Forgets a player who left, so the next visit tells what is full. */
    public void forget(UUID player) {
        watches.remove(player);
    }
}
