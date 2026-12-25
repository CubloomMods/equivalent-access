package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.features.income.domain.Estate;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;

/** The estate in a player's saved data. */
final class PlayerEstate implements Estate {
    private final ServerPlayer player;

    PlayerEstate(ServerPlayer player) {
        this.player = player;
    }

    @Override
    public int owned(String generatorId) {
        return player.getData(IncomeSlice.OWNED.get()).getOrDefault(generatorId, 0);
    }

    @Override
    public int totalOwned() {
        return player.getData(IncomeSlice.OWNED.get()).values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public void add(String generatorId) {
        Map<String, Integer> owned = new HashMap<>(player.getData(IncomeSlice.OWNED.get()));
        owned.merge(generatorId, 1, Integer::sum);
        player.setData(IncomeSlice.OWNED.get(), owned);
    }

    @Override
    public long earned() {
        return player.getData(IncomeSlice.EARNED.get());
    }

    @Override
    public void addEarned(long emc) {
        player.setData(IncomeSlice.EARNED.get(), earned() + emc);
    }

    @Override
    public long carry() {
        return player.getData(IncomeSlice.CARRY.get());
    }

    @Override
    public void setCarry(long emcTicks) {
        player.setData(IncomeSlice.CARRY.get(), emcTicks);
    }
}
