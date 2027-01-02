package com.equivalentaccess.features.chronicle.game.repositories;

import com.equivalentaccess.features.chronicle.IncomeSlice;
import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.ChronicleRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;

/** The chronicle in a player's saved data. */
public final class PlayerChronicleRepository implements ChronicleRepository {
    /** Whose stories these are. */
    private final ServerPlayer player;

    /** The chronicle of this player. */
    public PlayerChronicleRepository(ServerPlayer player) {
        this.player = player;
    }

    /** Count kept in the saved data; 0 when never bought. */
    @Override
    public int owned(String storyId) {
        return player.getData(IncomeSlice.OWNED.get()).getOrDefault(storyId, 0);
    }

    /** The sum over every story kept, including ones the pack removed. */
    @Override
    public int totalOwned() {
        return player.getData(IncomeSlice.OWNED.get()).values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    /** Stores a new map so the attachment is replaced. */
    @Override
    public void add(String storyId, int count) {
        Map<String, Integer> owned = new HashMap<>(player.getData(IncomeSlice.OWNED.get()));
        owned.merge(storyId, count, Integer::sum);
        player.setData(IncomeSlice.OWNED.get(), owned);
    }

    /** Lifetime money from the saved data. */
    @Override
    public long earned() {
        return player.getData(IncomeSlice.EARNED.get());
    }

    /** Adds to the lifetime total. */
    @Override
    public void addEarned(long amount) {
        player.setData(IncomeSlice.EARNED.get(), earned() + amount);
    }

    /** Money-ticks from the saved data. */
    @Override
    public long carry() {
        return player.getData(IncomeSlice.CARRY.get());
    }

    /** Stores the unpaid fraction. */
    @Override
    public void setCarry(long amountTicks) {
        player.setData(IncomeSlice.CARRY.get(), amountTicks);
    }

    /** The saved store, if any. */
    @Override
    public Optional<StoredIncomeEntity> stored(String storyId) {
        return Optional.ofNullable(player.getData(IncomeSlice.STORED.get()).get(storyId));
    }

    /** Saves a copy of the map with this store. */
    @Override
    public void store(String storyId, StoredIncomeEntity stored) {
        Map<String, StoredIncomeEntity> all =
                new HashMap<>(player.getData(IncomeSlice.STORED.get()));
        all.put(storyId, stored);
        player.setData(IncomeSlice.STORED.get(), all);
    }
}
