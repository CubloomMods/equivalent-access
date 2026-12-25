package com.equivalentaccess.features.condition.integration;

import com.equivalentaccess.features.condition.domain.KilledStat;
import com.equivalentaccess.features.condition.domain.StatSource;
import java.math.BigInteger;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;

/**
 * The statistics of a player. Features offer theirs by name; "killed:&lt;entity&gt;" comes from the
 * game and any other name means the EMC held.
 */
public final class PlayerStats {
    private final Map<String, StatSource<ServerPlayer>> sources;
    private final StatSource<ServerPlayer> emc;

    /** Serves {@code sources} by name and {@code emc} for every other statistic. */
    public PlayerStats(
            Map<String, StatSource<ServerPlayer>> sources, StatSource<ServerPlayer> emc) {
        this.sources = Map.copyOf(sources);
        this.emc = emc;
    }

    /** The value of a statistic; 0 for a creature that does not exist. */
    public BigInteger get(ServerPlayer player, String stat) {
        Optional<String> killed = KilledStat.entity(stat);
        if (killed.isPresent()) return kills(player, killed.get());
        return sources.getOrDefault(stat, emc).of(player);
    }

    private static BigInteger kills(ServerPlayer player, String entityId) {
        return Optional.ofNullable(ResourceLocation.tryParse(entityId))
                .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional)
                .map(type ->
                        BigInteger.valueOf(
                                player.getStats().getValue(Stats.ENTITY_KILLED.get(type))))
                .orElse(BigInteger.ZERO);
    }
}
