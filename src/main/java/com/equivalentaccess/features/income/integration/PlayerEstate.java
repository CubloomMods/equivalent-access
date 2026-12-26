package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.features.income.domain.StoredIncome;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;

/** The estate in a player's saved data. */
final class PlayerEstate implements Estate {
    /** Whose generators these are. */
    private final ServerPlayer player;

    /** The estate of this player. */
    PlayerEstate(ServerPlayer player) {
        this.player = player;
    }

    /** Count kept in the saved data; 0 when never bought. */
    @Override
    public int owned(String generatorId) {
        return player.getData(IncomeSlice.OWNED.get()).getOrDefault(generatorId, 0);
    }

    /** The sum over every generator kept, including ones the pack removed. */
    @Override
    public int totalOwned() {
        return player.getData(IncomeSlice.OWNED.get()).values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    /** Stores a new map so the attachment is replaced. */
    @Override
    public void add(String generatorId) {
        Map<String, Integer> owned = new HashMap<>(player.getData(IncomeSlice.OWNED.get()));
        owned.merge(generatorId, 1, Integer::sum);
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
    public Optional<StoredIncome> stored(String generatorId) {
        return Optional.ofNullable(player.getData(IncomeSlice.STORED.get()).get(generatorId));
    }

    /** Saves a copy of the map with this store. */
    @Override
    public void store(String generatorId, StoredIncome stored) {
        Map<String, StoredIncome> all = new HashMap<>(player.getData(IncomeSlice.STORED.get()));
        all.put(generatorId, stored);
        player.setData(IncomeSlice.STORED.get(), all);
    }
}
