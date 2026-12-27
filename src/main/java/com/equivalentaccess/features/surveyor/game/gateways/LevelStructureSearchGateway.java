package com.equivalentaccess.features.surveyor.game.gateways;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.StructureSpotEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureSearchGateway;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Searches the level a player is in. */
public final class LevelStructureSearchGateway implements StructureSearchGateway {
    /** Who searches, and from where. */
    private final ServerPlayer player;

    /** Searches around this player. */
    public LevelStructureSearchGateway(ServerPlayer player) {
        this.player = player;
    }

    /** True for a registered structure or an existing structure tag. */
    @Override
    public boolean knows(String target) {
        return resolve(target).isPresent();
    }

    /** Uses the level generator, so it can take a while for a large radius. */
    @Override
    public Optional<StructureSpotEntity> nearest(String target, int radiusChunks) {
        try {
            return search(target, radiusChunks);
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.error("Could not search for {}", target, ex);
            return Optional.empty();
        }
    }

    /** The nearest structure within the radius. */
    private Optional<StructureSpotEntity> search(String target, int radiusChunks) {
        ServerLevel level = player.serverLevel();
        return resolve(target)
                .flatMap(set ->
                        Optional.ofNullable(
                                level.getChunkSource()
                                        .getGenerator()
                                        .findNearestMapStructure(
                                                level,
                                                set,
                                                player.blockPosition(),
                                                radiusChunks,
                                                false)))
                .map(found ->
                        new StructureSpotEntity(found.getFirst().getX(), found.getFirst().getZ()));
    }

    /** Block position of the player. */
    @Override
    public double x() {
        return player.getX();
    }

    /** Block position of the player. */
    @Override
    public double z() {
        return player.getZ();
    }

    /** The structures a target or tag names. */
    private Optional<HolderSet<Structure>> resolve(String target) {
        boolean tag = target.startsWith("#");
        Optional<ResourceLocation> id =
                Optional.ofNullable(ResourceLocation.tryParse(tag ? target.substring(1) : target));
        Registry<Structure> registry =
                player.serverLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        if (tag) {
            return id.flatMap(i -> registry.getTag(TagKey.create(Registries.STRUCTURE, i)))
                    .map(set -> set);
        }
        return id.flatMap(i -> registry.getHolder(ResourceKey.create(Registries.STRUCTURE, i)))
                .map(HolderSet::direct);
    }
}
