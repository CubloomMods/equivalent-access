package com.equivalentaccess.features.condition.integration;

import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.condition.domain.SnapshotScope;
import com.equivalentaccess.features.condition.domain.StatText;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.math.BigInteger;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
 * Facts of one player, read from a single snapshot of their saved data (the same data `/data get
 * entity` shows, including mod attachments; see SnapshotScope for when only the attachments are
 * read). One snapshot serves every entry of a refresh, so a shop with hundreds of requirements
 * costs one serialisation.
 */
public final class PlayerFacts implements FactSource {
    private final ServerPlayer player;
    private final Map<String, String> paths;
    private final SnapshotScope scope;
    private final PlayerStats stats;
    private CompoundTag snapshot;

    public PlayerFacts(ServerPlayer player, Map<String, String> paths, PlayerStats stats) {
        this.stats = stats;
        this.player = player;
        this.paths = paths;
        this.scope = SnapshotScope.of(paths.values());
    }

    /**
     * Only the mod attachments when every path lives there (much cheaper), otherwise the whole
     * player; both give the same values for those paths.
     */
    private CompoundTag takeSnapshot() {
        if (scope == SnapshotScope.FULL) return player.saveWithoutId(new CompoundTag());
        CompoundTag root = new CompoundTag();
        CompoundTag attachments = player.serializeAttachments(player.registryAccess());
        if (attachments != null) root.put(SnapshotScope.ATTACHMENTS_KEY, attachments);
        return root;
    }

    private List<Tag> find(String factId) {
        String path = paths.get(factId);
        if (path == null) return List.of();
        if (snapshot == null) snapshot = takeSnapshot();
        try {
            return NbtPathArgument.NbtPath.of(path).get(snapshot);
        } catch (CommandSyntaxException ex) {
            return List.of(); // a path that is not in the data (yet) simply has no value
        }
    }

    @Override
    public OptionalDouble number(String factId) {
        for (Tag tag : find(factId)) {
            if (tag instanceof NumericTag n) return OptionalDouble.of(n.getAsDouble());
        }
        return OptionalDouble.empty();
    }

    @Override
    public Set<String> values(String factId) {
        Set<String> out = new HashSet<>();
        for (Tag tag : find(factId)) {
            if (tag instanceof StringTag s) out.add(s.getAsString());
            else if (tag instanceof ListTag list)
                list.forEach(t -> {
                    if (t instanceof StringTag s) out.add(s.getAsString());
                });
        }
        return out;
    }

    @Override
    public BigInteger stat(String stat) {
        return stats.get(player, stat);
    }

    @Override
    public String describeStat(String stat, long value) {
        return StatText.full(stat, value);
    }

    @Override
    public String describeStatBrief(String stat, long value) {
        return StatText.brief(stat, value);
    }

    /** Pack makers: tells whether every fact path of a shop is syntactically valid. */
    public static List<String> invalidPaths(Map<String, String> paths) {
        return paths.entrySet().stream()
                .filter(e -> {
                    try {
                        NbtPathArgument.NbtPath.of(e.getValue());
                        return false;
                    } catch (CommandSyntaxException ex) {
                        ModConstants.LOG.warn(
                                "Fact '{}' has an invalid data path: {}", e.getKey(), e.getValue());
                        return true;
                    }
                })
                .map(Map.Entry::getKey)
                .toList();
    }
}
