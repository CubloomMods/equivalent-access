package com.equivalentaccess.features.economy.condition.game.services;

import com.equivalentaccess.features.economy.condition.domain.gateways.StatGateway;
import com.equivalentaccess.features.economy.condition.domain.parsers.KilledStatParser;
import java.math.BigInteger;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;

/**
 * The statistics of a player. Features offer theirs by name; "killed:&lt;entity&gt;" comes from the
 * game and any other name means the copper held.
 */
public final class PlayerStatsService {
    /** The statistics other features offer, by name. */
    private final Map<String, StatGateway<ServerPlayer>> sources;

    /** The player's balance. */
    private final StatGateway<ServerPlayer> coins;

    /** Serves {@code sources} by name and {@code coins} for every other statistic. */
    public PlayerStatsService(
            Map<String, StatGateway<ServerPlayer>> sources, StatGateway<ServerPlayer> coins) {
        this.sources = Map.copyOf(sources);
        this.coins = coins;
    }

    /** The value of a statistic; 0 for a creature that does not exist. */
    public BigInteger get(ServerPlayer player, String stat) {
        Optional<String> killed = KilledStatParser.entity(stat);
        if (killed.isPresent()) return kills(player, killed.get());
        return sources.getOrDefault(stat, coins).of(player);
    }

    /** How many of a creature the game says the player killed. */
    private static BigInteger kills(ServerPlayer player, String entityId) {
        return Optional.ofNullable(ResourceLocation.tryParse(entityId))
                .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional)
                .map(type ->
                        BigInteger.valueOf(
                                player.getStats().getValue(Stats.ENTITY_KILLED.get(type))))
                .orElse(BigInteger.ZERO);
    }
}
