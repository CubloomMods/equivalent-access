package com.equivalentaccess.features.estate.game.handlers;

import com.equivalentaccess.features.estate.IncomeSlice;
import com.equivalentaccess.features.estate.domain.calculators.EstateViewCalculator;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.services.HoldingStoresService;
import com.equivalentaccess.features.estate.domain.states.FullWatchState;
import com.equivalentaccess.features.estate.game.payloads.EstateFullPayload;
import com.equivalentaccess.features.estate.game.repositories.PlayerEstateRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Tells online players when their holdings fill, whether or not the Codex is open. */
public final class FullNoticesHandler {
    /** What can fill. */
    private final HoldingRepository holdings;

    /** What each holds and how much it can. */
    private final HoldingStoresService stores;

    /** What each online player has been told. */
    private final Map<UUID, FullWatchState> watches = new HashMap<>();

    /** Watches the pack's holdings. */
    public FullNoticesHandler(HoldingRepository holdings, HoldingStoresService stores) {
        this.holdings = holdings;
        this.stores = stores;
    }

    /** Sends the player the holdings that filled since the last look. */
    public void check(ServerPlayer player) {
        PlayerEstateRepository estate = new PlayerEstateRepository(player);
        long now = IncomeSlice.gameTime(player);
        List<String> full = new ArrayList<>();
        for (HoldingEntity g : holdings.all()) {
            long capacity = stores.capacity(g, estate.owned(g.id()));
            if (EstateViewCalculator.full(stores.at(estate, g, now).amount(), capacity))
                full.add(g.id());
        }
        List<String> names =
                watches
                        .computeIfAbsent(player.getUUID(), id -> new FullWatchState())
                        .newlyFull(full)
                        .stream()
                        .flatMap(id -> holdings.find(id).stream())
                        .map(HoldingEntity::name)
                        .toList();
        if (!names.isEmpty()) {
            PacketDistributor.sendToPlayer(player, new EstateFullPayload(names));
        }
    }

    /** Forgets a player who left, so the next visit tells what is full. */
    public void forget(UUID player) {
        watches.remove(player);
    }
}
