package com.equivalentaccess.features.locator.integration;

import com.equivalentaccess.features.locator.domain.StructureSearch;
import com.equivalentaccess.features.locator.domain.StructureSpot;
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
final class LevelStructureSearch implements StructureSearch {
    private final ServerPlayer player;

    LevelStructureSearch(ServerPlayer player) {
        this.player = player;
    }

    @Override
    public boolean knows(String target) {
        return resolve(target).isPresent();
    }

    @Override
    public Optional<StructureSpot> nearest(String target, int radiusChunks) {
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
                .map(found -> new StructureSpot(found.getFirst().getX(), found.getFirst().getZ()));
    }

    @Override
    public double x() {
        return player.getX();
    }

    @Override
    public double z() {
        return player.getZ();
    }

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
