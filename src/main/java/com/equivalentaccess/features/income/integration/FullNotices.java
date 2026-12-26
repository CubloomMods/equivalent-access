package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.features.income.domain.EstateView;
import com.equivalentaccess.features.income.domain.FullWatch;
import com.equivalentaccess.features.income.domain.Holding;
import com.equivalentaccess.features.income.domain.HoldingRepository;
import com.equivalentaccess.features.income.domain.HoldingStores;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Tells online players when their holdings fill, whether or not the Codex is open. */
final class FullNotices {
    /** What can fill. */
    private final HoldingRepository holdings;

    /** What each holds and how much it can. */
    private final HoldingStores stores;

    /** What each online player has been told. */
    private final Map<UUID, FullWatch> watches = new HashMap<>();

    /** Watches the pack's holdings. */
    FullNotices(HoldingRepository holdings, HoldingStores stores) {
        this.holdings = holdings;
        this.stores = stores;
    }

    /** Sends the player the holdings that filled since the last look. */
    void check(ServerPlayer player) {
        PlayerEstate estate = new PlayerEstate(player);
        long now = IncomeSlice.gameTime(player);
        List<String> full = new ArrayList<>();
        for (Holding g : holdings.all()) {
            long capacity = stores.capacity(g, estate.owned(g.id()));
            if (EstateView.full(stores.at(estate, g, now).copper(), capacity)) full.add(g.id());
        }
        List<String> names =
                watches
                        .computeIfAbsent(player.getUUID(), id -> new FullWatch())
                        .newlyFull(full)
                        .stream()
                        .flatMap(id -> holdings.find(id).stream())
                        .map(Holding::name)
                        .toList();
        if (!names.isEmpty()) {
            PacketDistributor.sendToPlayer(player, new EstateFullPayload(names));
        }
    }

    /** Forgets a player who left, so the next visit tells what is full. */
    void forget(UUID player) {
        watches.remove(player);
    }
}
