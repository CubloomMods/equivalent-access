package com.equivalentaccess.features.economy.condition.game.gateways;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.condition.domain.calculators.SnapshotScopesCalculator;
import com.equivalentaccess.features.economy.condition.domain.formatters.StatTextFormatter;
import com.equivalentaccess.features.economy.condition.domain.gateways.FactGateway;
import com.equivalentaccess.features.economy.condition.game.services.PlayerStatsService;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.math.BigInteger;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;

/**
 * Facts of one player, read from a single snapshot of their saved data (the data {@code /data get
 * entity} shows). One snapshot serves every entry of a refresh, so a shop with hundreds of
 * requirements costs one serialisation.
 */
public final class PlayerFactGateway implements FactGateway {
    /** Whose data is read. */
    private final ServerPlayer player;

    /** The data path of each fact id. */
    private final Map<String, String> paths;

    /** How much of the player is saved to read it. */
    private final Enums.SnapshotScope scope;

    /** The player's statistics. */
    private final PlayerStatsService stats;

    /** The player's saved data, taken once when first needed. */
    private Optional<CompoundTag> snapshot = Optional.empty();

    /** Facts named by {@code paths}, and statistics from {@code stats}. */
    public PlayerFactGateway(
            ServerPlayer player, Map<String, String> paths, PlayerStatsService stats) {
        this.player = player;
        this.paths = paths;
        this.scope = SnapshotScopesCalculator.of(paths.values());
        this.stats = stats;
    }

    /** The first number at the fact path. */
    @Override
    public OptionalDouble number(String factId) {
        for (Tag tag : find(factId)) {
            if (tag instanceof NumericTag n) return OptionalDouble.of(n.getAsDouble());
        }
        return OptionalDouble.empty();
    }

    /** The strings at the fact path, including those in lists. */
    @Override
    public Set<String> values(String factId) {
        Set<String> out = new HashSet<>();
        for (Tag tag : find(factId)) {
            if (tag instanceof StringTag s) out.add(s.getAsString());
            if (tag instanceof ListTag list) {
                for (Tag element : list) {
                    if (element instanceof StringTag s) out.add(s.getAsString());
                }
            }
        }
        return out;
    }

    /** The statistic of this player. */
    @Override
    public BigInteger stat(String stat) {
        return stats.get(player, stat);
    }

    /** Wording of a statistic value for a sentence. */
    @Override
    public String describeStat(String stat, long value) {
        return StatTextFormatter.full(stat, value);
    }

    /** Wording of a statistic value for a narrow line. */
    @Override
    public String describeStatBrief(String stat, long value) {
        return StatTextFormatter.brief(stat, value);
    }

    /** The ids of the facts whose data path is not valid, for pack makers. */
    public static List<String> invalidPaths(Map<String, String> paths) {
        return paths.entrySet().stream()
                .filter(e -> !isValid(e.getKey(), e.getValue()))
                .map(Map.Entry::getKey)
                .toList();
    }

    /** Whether the path is one the game can read. */
    private static boolean isValid(String factId, String path) {
        try {
            NbtPathArgument.NbtPath.of(path);
            return true;
        } catch (CommandSyntaxException ex) {
            Constants.Mod.LOG.warn("Fact '{}' has an invalid data path: {}", factId, path);
            return false;
        }
    }

    // Only the attachments when every path lives there, which is much cheaper than the whole
    // player.
    /** Saves the player, or only their attachments. */
    private CompoundTag takeSnapshot() {
        if (scope == Enums.SnapshotScope.FULL) return player.saveWithoutId(new CompoundTag());
        CompoundTag root = new CompoundTag();
        Optional.ofNullable(player.serializeAttachments(player.registryAccess()))
                .ifPresent(a -> root.put(Constants.Condition.ATTACHMENTS_KEY, a));
        return root;
    }

    /** The values at a fact's path; none when it is unknown. */
    private List<Tag> find(String factId) {
        Optional<String> path = Optional.ofNullable(paths.get(factId));
        if (path.isEmpty()) return List.of();
        CompoundTag data = snapshot.orElseGet(this::takeSnapshot);
        snapshot = Optional.of(data);
        try {
            return NbtPathArgument.NbtPath.of(path.get()).get(data);
        } catch (CommandSyntaxException ex) {
            return List.of(); // a path that is not in the data (yet) simply has no value
        }
    }
}
