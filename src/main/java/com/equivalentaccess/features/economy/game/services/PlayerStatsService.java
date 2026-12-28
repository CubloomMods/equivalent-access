package com.equivalentaccess.features.economy.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.gateways.StatGateway;
import com.equivalentaccess.features.economy.domain.parsers.KilledStatParser;
import com.equivalentaccess.features.economy.domain.parsers.MinedStatParser;
import java.math.BigInteger;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * The statistics of a player. Features offer theirs by name; "killed", "killed:&lt;entity&gt;",
 * "mined:&lt;block or #tag&gt;" and "walked" come from the game, any other name is the copper held.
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
        Optional<String> mined = MinedStatParser.target(stat);
        if (mined.isPresent()) return mined(player, mined.get());
        if (stat.equals(Constants.Condition.KILLED_STAT)) {
            return custom(player, Stats.MOB_KILLS);
        }
        if (stat.equals(Constants.Condition.WALKED_STAT)) {
            // the game counts walking, sprinting and sneaking apart
            return custom(player, Stats.WALK_ONE_CM)
                    .add(custom(player, Stats.SPRINT_ONE_CM))
                    .add(custom(player, Stats.CROUCH_ONE_CM))
                    .divide(BigInteger.valueOf(Constants.Condition.CENTIMETRES_A_BLOCK));
        }
        return sources.getOrDefault(stat, coins).of(player);
    }

    /** How often the player mined a block, or any block of a {@code #tag}. */
    private static BigInteger mined(ServerPlayer player, String target) {
        boolean tag = target.startsWith("#");
        Optional<ResourceLocation> id =
                Optional.ofNullable(ResourceLocation.tryParse(tag ? target.substring(1) : target));
        if (id.isEmpty()) return BigInteger.ZERO;
        if (!tag) {
            return BuiltInRegistries.BLOCK
                    .getOptional(id.get())
                    .map(block -> times(player, block))
                    .orElse(BigInteger.ZERO);
        }
        return BuiltInRegistries.BLOCK
                .getTag(TagKey.create(Registries.BLOCK, id.get()))
                .map(blocks ->
                        blocks.stream()
                                .map(block -> times(player, block.value()))
                                .reduce(BigInteger.ZERO, BigInteger::add))
                .orElse(BigInteger.ZERO);
    }

    /** How often the player mined one block. */
    private static BigInteger times(ServerPlayer player, Block block) {
        return BigInteger.valueOf(player.getStats().getValue(Stats.BLOCK_MINED.get(block)));
    }

    /** One of the game's own counters. */
    private static BigInteger custom(ServerPlayer player, ResourceLocation stat) {
        return BigInteger.valueOf(player.getStats().getValue(Stats.CUSTOM.get(stat)));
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
