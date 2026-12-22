package com.equivalentaccess.shop;

import com.equivalentaccess.core.EquivalentAccess;
import com.equivalentaccess.core.PlayerStats;
import com.equivalentaccess.shop.requirement.FactSource;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;

/**
 * Facts of one player, read from a single snapshot of their saved data (the same data `/data get entity` shows, including mod
 * attachments). One snapshot serves every entry of a refresh, so a shop with hundreds of requirements costs one serialisation.
 */
final class PlayerFacts implements FactSource {
    private final ServerPlayer player;
    private final Map<String, String> paths;
    private CompoundTag snapshot;

    PlayerFacts(ServerPlayer player, Map<String, String> paths) {
        this.player = player;
        this.paths = paths;
    }

    private List<Tag> find(String factId) {
        String path = paths.get(factId);
        if (path == null) return List.of();
        if (snapshot == null) snapshot = player.saveWithoutId(new CompoundTag());
        try {
            return NbtPathArgument.NbtPath.of(path).get(snapshot);
        } catch (CommandSyntaxException ex) {
            return List.of();   // a path that is not in the data (yet) simply has no value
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
            else if (tag instanceof ListTag list) list.forEach(t -> { if (t instanceof StringTag s) out.add(s.getAsString()); });
        }
        return out;
    }

    @Override
    public BigInteger stat(String stat) {
        return PlayerStats.get(player, stat);
    }

    @Override
    public String describeStat(String stat, long value) {
        return PlayerStats.describe(stat, value);
    }

    @Override
    public String describeStatBrief(String stat, long value) {
        return PlayerStats.describeBrief(stat, value);
    }

    /** Pack makers: tells whether every fact path of a shop is syntactically valid. */
    static List<String> invalidPaths(Map<String, String> paths) {
        return paths.entrySet().stream().filter(e -> {
            try {
                NbtPathArgument.NbtPath.of(e.getValue());
                return false;
            } catch (CommandSyntaxException ex) {
                EquivalentAccess.LOG.warn("Fact '{}' has an invalid data path: {}", e.getKey(), e.getValue());
                return true;
            }
        }).map(Map.Entry::getKey).toList();
    }
}
