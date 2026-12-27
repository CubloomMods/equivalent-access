package com.equivalentaccess.features.estate.game.repositories;

import com.equivalentaccess.features.estate.IncomeSlice;
import com.equivalentaccess.features.estate.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.estate.domain.repositories.EstateRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;

/** The estate in a player's saved data. */
public final class PlayerEstateRepository implements EstateRepository {
    /** Whose holdings these are. */
    private final ServerPlayer player;

    /** The estate of this player. */
    public PlayerEstateRepository(ServerPlayer player) {
        this.player = player;
    }

    /** Count kept in the saved data; 0 when never bought. */
    @Override
    public int owned(String holdingId) {
        return player.getData(IncomeSlice.OWNED.get()).getOrDefault(holdingId, 0);
    }

    /** The sum over every holding kept, including ones the pack removed. */
    @Override
    public int totalOwned() {
        return player.getData(IncomeSlice.OWNED.get()).values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    /** Stores a new map so the attachment is replaced. */
    @Override
    public void add(String holdingId, int count) {
        Map<String, Integer> owned = new HashMap<>(player.getData(IncomeSlice.OWNED.get()));
        owned.merge(holdingId, count, Integer::sum);
        player.setData(IncomeSlice.OWNED.get(), owned);
    }

    /** Lifetime copper from the saved data. */
    @Override
    public long earned() {
        return player.getData(IncomeSlice.EARNED.get());
    }

    /** Adds to the lifetime total. */
    @Override
    public void addEarned(long copper) {
        player.setData(IncomeSlice.EARNED.get(), earned() + copper);
    }

    /** copper-ticks from the saved data. */
    @Override
    public long carry() {
        return player.getData(IncomeSlice.CARRY.get());
    }

    /** Stores the unpaid fraction. */
    @Override
    public void setCarry(long copperTicks) {
        player.setData(IncomeSlice.CARRY.get(), copperTicks);
    }

    /** The saved store, if any. */
    @Override
    public Optional<StoredIncomeEntity> stored(String holdingId) {
        return Optional.ofNullable(player.getData(IncomeSlice.STORED.get()).get(holdingId));
    }

    /** Saves a copy of the map with this store. */
    @Override
    public void store(String holdingId, StoredIncomeEntity stored) {
        Map<String, StoredIncomeEntity> all =
                new HashMap<>(player.getData(IncomeSlice.STORED.get()));
        all.put(holdingId, stored);
        player.setData(IncomeSlice.STORED.get(), all);
    }
}
