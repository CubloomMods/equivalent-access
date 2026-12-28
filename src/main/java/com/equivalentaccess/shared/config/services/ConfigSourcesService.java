package com.equivalentaccess.shared.config.services;

import com.equivalentaccess.shared.config.datasources.LayeredDirectoryDataSource;
import com.equivalentaccess.shared.config.datasources.LayeredFileDataSource;
import com.equivalentaccess.shared.config.states.DatapackState;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Makes the sources of the mod's config files, each with datapacks under the config folder. */
public final class ConfigSourcesService {
    /** What the datapacks hold. */
    private final DatapackState datapacks;

    /** The config folder. */
    private final Path root;

    /** Sources over {@code datapacks} and the config folder {@code root}. */
    public ConfigSourcesService(DatapackState datapacks, Path root) {
        this.datapacks = datapacks;
        this.root = root;
    }

    /** The file of this name. */
    public <M> LayeredFileDataSource<M> file(String name, Function<JsonObject, M> parser) {
        return file(name, "{}", parser);
    }

    /** The same, for a file whose empty content is not {@code {}} but {@code absent}. */
    public <M> LayeredFileDataSource<M> file(
            String name, String absent, Function<JsonObject, M> parser) {
        return new LayeredFileDataSource<>(datapacks, name, root.resolve(name), absent, parser);
    }

    /** What the datapacks alone hold of this file, lowest first. */
    public List<JsonObject> datapackLayers(String name) {
        return datapacks.files().getOrDefault(name, List.of());
    }

    /** Every file of the folder of this name. */
    public <M> LayeredDirectoryDataSource<M> directory(
            String name, BiFunction<String, JsonObject, M> parser) {
        return new LayeredDirectoryDataSource<>(datapacks, name, root.resolve(name), parser);
    }
}
