package com.equivalentaccess.shared.config.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.equivalentaccess.shared.config.datasources.FileAndFolderDataSource;
import com.equivalentaccess.shared.config.datasources.LayeredDirectoryDataSource;
import com.equivalentaccess.shared.config.datasources.LayeredFileDataSource;
import com.equivalentaccess.shared.config.states.LowerLayersState;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Makes the sources of the mod's config files, each with its layers under the config folder. */
public final class ConfigSourcesService {
    /** What the datapacks hold. */
    private final LowerLayersState datapacks;

    /** The config folder. */
    private final Path root;

    /** The sources made, by name, for the check; creature files are made as creatures are met. */
    private final Map<String, ConfigDataSource<?>> made = new LinkedHashMap<>();

    /** Sources over {@code datapacks} and the config folder {@code root}. */
    public ConfigSourcesService(LowerLayersState datapacks, Path root) {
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
        return remember(
                name,
                new LayeredFileDataSource<>(datapacks, name, root.resolve(name), absent, parser));
    }

    /**
     * The file {@code name.json} with the files of the folder {@code name}, each key of the object
     * {@code section} belonging to one of them.
     */
    public <M> FileAndFolderDataSource<M> fileAndFolder(
            String name, String section, String absent, Function<JsonObject, M> parser) {
        return remember(
                name,
                new FileAndFolderDataSource<>(datapacks, root, name, section, absent, parser));
    }

    /** What lies under the config folder's file of this name, lowest first. */
    public List<JsonObject> lowerLayers(String name) {
        return datapacks.files().getOrDefault(name, List.of());
    }

    /** What does not work in the datapacks and in the files read so far. */
    public synchronized List<String> problems() {
        List<String> problems = new ArrayList<>(datapacks.unreadable());
        made.values().forEach(source -> problems.addAll(source.problems()));
        return problems;
    }

    /** Keeps a source for the check; creature files have a check of their own. */
    private synchronized <S extends ConfigDataSource<?>> S remember(String name, S source) {
        if (!name.startsWith(Constants.Bestiary.CREATURE_FOLDER + "/")) made.put(name, source);
        return source;
    }

    /** Every file of the folder of this name. */
    public <M> LayeredDirectoryDataSource<M> directory(
            String name, BiFunction<String, JsonObject, M> parser) {
        return remember(
                name,
                new LayeredDirectoryDataSource<>(datapacks, name, root.resolve(name), parser));
    }
}
