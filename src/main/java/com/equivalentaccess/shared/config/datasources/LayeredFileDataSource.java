package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.shared.config.calculators.JsonMergeCalculator;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.equivalentaccess.shared.config.states.LowerLayersState;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import java.util.function.Function;

/**
 * One config file in its layers: what the datapacks hold, under the file of the config folder.
 * Without either it is empty content.
 *
 * @param <M> the model the file holds
 */
public final class LayeredFileDataSource<M> implements ConfigDataSource<M> {
    /** What the datapacks hold. */
    private final LowerLayersState datapacks;

    /** The file's path in a datapack. */
    private final String path;

    /** The file in the config folder. */
    private final Path file;

    /** The JSON that no layer at all stands for. */
    private final String absent;

    /** Turns the merged JSON into a model. */
    private final Function<JsonObject, M> parser;

    /** Reads {@code path} of the datapacks and {@code file} over it with {@code parser}. */
    public LayeredFileDataSource(
            LowerLayersState datapacks,
            String path,
            Path file,
            String absent,
            Function<JsonObject, M> parser) {
        this.absent = absent;
        this.datapacks = datapacks;
        this.path = path;
        this.file = file;
        this.parser = parser;
    }

    /** The config file's path. */
    @Override
    public String name() {
        return file.toString();
    }

    /** The number of the last datapack load. */
    @Override
    public long generation() {
        return datapacks.generation();
    }

    /** Changes with the config file and with what lies under it. */
    @Override
    public OptionalLong stamp() throws ConfigException {
        try {
            long changed = Files.exists(file) ? Files.getLastModifiedTime(file).toMillis() : -1;
            return OptionalLong.of(31 * changed + datapacks.stamp());
        } catch (IOException ex) {
            throw new ConfigException("Could not open " + file, ex);
        }
    }

    /** Only content that is there is mentioned. */
    @Override
    public boolean announces() {
        return Files.exists(file) || datapacks.files().containsKey(path);
    }

    /** Merges the layers and parses the result. */
    @Override
    public M read() throws ConfigException {
        List<JsonObject> layers = new ArrayList<>(datapacks.files().getOrDefault(path, List.of()));
        if (Files.exists(file)) {
            layers.add(new JsonFileDataSource<>(file, Function.identity()).read());
        }
        try {
            return parser.apply(
                    JsonMergeCalculator.merge(layers)
                            .orElseGet(() -> JsonParser.parseString(absent).getAsJsonObject()));
        } catch (RuntimeException ex) {
            throw new ConfigException("Could not read " + file, ex);
        }
    }
}
