package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.features.income.data.GeneratorCatalog;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.equivalentaccess.shared.config.ConfigFile;
import com.equivalentaccess.shared.platform.ProjectEBridge;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;

/**
 * A player's estate: which generators they own, their income rate and lifetime earnings. Public API
 * for other slices.
 */
public final class Ledger {
    private static final ConfigFile<IncomeSettings> SETTINGS =
            new ConfigFile<>("income.json", IncomeSettings.SAMPLE, IncomeSettings::parse);

    private Ledger() {}

    static IncomeSettings settings() {
        return SETTINGS.get();
    }

    public static int owned(ServerPlayer player, String generatorId) {
        return player.getData(IncomeSlice.OWNED.get()).getOrDefault(generatorId, 0);
    }

    public static int totalOwned(ServerPlayer player) {
        return player.getData(IncomeSlice.OWNED.get()).values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    /** EMC per minute: the config base (the "soul income") plus every generator owned. */
    public static long ratePerMinute(ServerPlayer player) {
        long rate = settings().baseEmcPerMinute();
        for (Generator g : GeneratorCatalog.all()) {
            rate += g.incomePerMinute() * owned(player, g.id());
        }
        return rate;
    }

    public static long earned(ServerPlayer player) {
        return player.getData(IncomeSlice.EARNED.get());
    }

    static void addEarned(ServerPlayer player, long amount) {
        player.setData(IncomeSlice.EARNED.get(), earned(player) + amount);
    }

    /** Gives a generator for free (deeds). */
    public static boolean grant(ServerPlayer player, String generatorId) {
        if (GeneratorCatalog.find(generatorId).isEmpty()) return false;
        Map<String, Integer> map = new HashMap<>(player.getData(IncomeSlice.OWNED.get()));
        map.merge(generatorId, 1, Integer::sum);
        player.setData(IncomeSlice.OWNED.get(), map);
        return true;
    }

    /** Buys one generator with EMC. Returns false (changing nothing) if unknown or unaffordable. */
    public static boolean buy(ServerPlayer player, String generatorId) {
        Generator g = GeneratorCatalog.find(generatorId).orElse(null);
        if (g == null) return false;
        long cost = g.costOfNext(owned(player, generatorId));
        if (!ProjectEBridge.tryRemoveEmc(player, cost)) return false;
        return grant(player, generatorId);
    }
}
