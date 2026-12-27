package com.equivalentaccess.features.surveyor.game.gateways;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.CommandAnswerEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CommandFinderEntity;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureSearchGateway;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Searches the level a player is in. */
public final class LevelStructureSearchGateway implements StructureSearchGateway {
    /** Who searches, and from where. */
    private final ServerPlayer player;

    /** Searches around this player. */
    public LevelStructureSearchGateway(ServerPlayer player) {
        this.player = player;
    }

    /** The id of the player's level. */
    @Override
    public String dimension() {
        return player.serverLevel().dimension().location().toString();
    }

    /** Whether the level's biome source has one of their biomes. */
    @Override
    public boolean spawnsHere(List<String> structures) {
        var biomes =
                player.serverLevel()
                        .getChunkSource()
                        .getGenerator()
                        .getBiomeSource()
                        .possibleBiomes();
        return holders(structures).stream()
                .anyMatch(each -> biomes.stream().anyMatch(each.value().biomes()::contains));
    }

    /** Searches in one go, so it takes a while for a large reach. */
    @Override
    public Optional<FoundSpotEntity> nearest(List<String> structures, int radiusChunks) {
        ServerLevel level = player.serverLevel();
        try {
            return Optional.ofNullable(
                            level.getChunkSource()
                                    .getGenerator()
                                    .findNearestMapStructure(
                                            level,
                                            HolderSet.direct(holders(structures)),
                                            player.blockPosition(),
                                            radiusChunks,
                                            false))
                    .map(found ->
                            new FoundSpotEntity(
                                    dimension(), found.getFirst().getX(), found.getFirst().getZ()));
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.error("Could not search for {}", structures, ex);
            return Optional.empty();
        }
    }

    /**
     * Runs the pack's command with operator rights and its chat answer hidden. Its storage is only
     * read.
     */
    @Override
    public CommandAnswerEntity ask(CommandFinderEntity finder) {
        MinecraftServer server = player.server;
        boolean[] succeeded = {false};
        try {
            server.getCommands()
                    .performPrefixedCommand(
                            player.createCommandSourceStack()
                                    .withPermission(Constants.Compass.COMMAND_PERMISSION)
                                    .withSuppressedOutput()
                                    .withCallback((success, result) -> succeeded[0] |= success),
                            finder.command());
            ResourceLocation storage = ResourceLocation.parse(finder.storage());
            CompoundTag held = server.getCommandStorage().get(storage);
            return new CommandAnswerEntity(
                    succeeded[0],
                    held.contains("found")
                            ? Optional.of(held.getBoolean("found"))
                            : Optional.empty(),
                    number(held, "x"),
                    number(held, "z"),
                    held.contains("dimension")
                            ? Optional.of(held.getString("dimension"))
                            : Optional.empty());
        } catch (RuntimeException ex) {
            // another mod's command: its error costs this search, not the server
            Constants.Mod.LOG.error("Could not run '{}' to find a place", finder.command(), ex);
            return CommandAnswerEntity.FAILED;
        }
    }

    /** A whole number of the storage, when it has one. */
    private static Optional<Integer> number(CompoundTag held, String key) {
        return held.contains(key, Tag.TAG_ANY_NUMERIC)
                ? Optional.of(held.getInt(key))
                : Optional.empty();
    }

    /** Where the player stands. */
    @Override
    public double x() {
        return player.getX();
    }

    /** Where the player stands. */
    @Override
    public double z() {
        return player.getZ();
    }

    /** The registered structures among these ids. */
    private List<Holder<Structure>> holders(List<String> structures) {
        Registry<Structure> registry =
                player.serverLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        return structures.stream()
                .map(ResourceLocation::tryParse)
                .flatMap(id -> Optional.ofNullable(id).stream())
                .flatMap(id ->
                        registry.getHolder(ResourceKey.create(Registries.STRUCTURE, id)).stream())
                .map(each -> (Holder<Structure>) each)
                .toList();
    }
}
