package com.equivalentaccess.features.surveyor.game.gateways;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureInfoGateway;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.Structure;

/** What a running server knows about its structures. */
public final class LevelStructureInfoGateway implements StructureInfoGateway {
    /** The server asked. */
    private final MinecraftServer server;

    /** Answers for this server. */
    public LevelStructureInfoGateway(MinecraftServer server) {
        this.server = server;
    }

    /** Whether the registry holds it. */
    @Override
    public boolean exists(String structure) {
        return holder(structure).isPresent();
    }

    /** Whether a command starts with the same word. */
    @Override
    public boolean hasCommand(String command) {
        String first = command.strip().replaceFirst("^/", "").split(" ", 2)[0];
        return server.getCommands().getDispatcher().getRoot().getChild(first) != null;
    }

    /** Every level's id. */
    @Override
    public List<String> dimensions() {
        List<String> out = new ArrayList<>();
        server.getAllLevels().forEach(level -> out.add(level.dimension().location().toString()));
        return out;
    }

    /** The levels whose biome source has one of its biomes. */
    @Override
    public List<String> dimensionsOf(String structure) {
        List<String> out = new ArrayList<>();
        holder(structure)
                .ifPresent(found -> {
                    for (ServerLevel level : server.getAllLevels()) {
                        boolean spawns =
                                level
                                        .getChunkSource()
                                        .getGenerator()
                                        .getBiomeSource()
                                        .possibleBiomes()
                                        .stream()
                                        .anyMatch(found.value().biomes()::contains);
                        if (spawns) out.add(level.dimension().location().toString());
                    }
                });
        return out;
    }

    /** The first tag under {@code equivalent_access:compass_category/}. */
    @Override
    public Optional<String> categoryOf(String structure) {
        return holder(structure)
                .flatMap(found ->
                        found.tags()
                                .map(tag -> tag.location())
                                .filter(id -> id.getNamespace().equals(Constants.Mod.MOD_ID))
                                .map(ResourceLocation::getPath)
                                .filter(path -> path.startsWith(Constants.Compass.CATEGORY_TAGS))
                                .map(path ->
                                        path.substring(Constants.Compass.CATEGORY_TAGS.length()))
                                .sorted()
                                .findFirst());
    }

    /** The registered structure of this id. */
    private Optional<Holder.Reference<Structure>> holder(String structure) {
        return Optional.ofNullable(ResourceLocation.tryParse(structure))
                .flatMap(id ->
                        server.registryAccess()
                                .registryOrThrow(Registries.STRUCTURE)
                                .getHolder(ResourceKey.create(Registries.STRUCTURE, id)));
    }
}
