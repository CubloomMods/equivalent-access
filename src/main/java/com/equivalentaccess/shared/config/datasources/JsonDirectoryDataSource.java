package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Every {@code *.json} file of one folder, in name order. A file that cannot be read is logged and
 * left out, so one broken file does not take the others with it.
 *
 * @param <M> the model each file holds
 */
public final class JsonDirectoryDataSource<M> implements ConfigDataSource<List<M>> {
    /** The folder of files. */
    private final Path directory;

    /** Makes a reader for one file. */
    private final Function<Path, ConfigDataSource<M>> files;

    /** Reads {@code directory}; {@code parser} turns one file's JSON into a model. */
    public JsonDirectoryDataSource(Path directory, Function<JsonObject, M> parser) {
        this.directory = directory;
        this.files = file -> new JsonFileDataSource<>(file, parser);
    }

    /** The same, for a parser that also needs each file's name without {@code .json}. */
    public static <M> JsonDirectoryDataSource<M> byName(
            Path directory, BiFunction<String, JsonObject, M> parser) {
        return new JsonDirectoryDataSource<>(
                file -> {
                    String name = String.valueOf(file.getFileName()).replaceFirst("\\.json$", "");
                    return new JsonFileDataSource<>(file, o -> parser.apply(name, o));
                },
                directory);
    }

    /** Reads {@code directory} with a reader per file. */
    private JsonDirectoryDataSource(Function<Path, ConfigDataSource<M>> files, Path directory) {
        this.directory = directory;
        this.files = files;
    }

    /** The folder path. */
    @Override
    public String name() {
        return directory.toString();
    }

    /** Changes when a file changes or their number does; empty without a folder. */
    @Override
    public OptionalLong stamp() throws ConfigException {
        if (!Files.isDirectory(directory)) return OptionalLong.empty();
        List<Path> found = list();
        long newest = 0;
        try {
            for (Path file : found) {
                // The count is part of the stamp, so removing a file is noticed too.
                newest =
                        Math.max(newest, Files.getLastModifiedTime(file).toMillis() + found.size());
            }
        } catch (IOException ex) {
            throw new ConfigException("Could not open " + directory, ex);
        }
        return OptionalLong.of(newest);
    }

    /** One model per readable file, in name order. */
    @Override
    public List<M> read() throws ConfigException {
        List<M> models = new ArrayList<>();
        for (Path file : list()) {
            try {
                models.add(files.apply(file).read());
            } catch (ConfigException ex) {
                if (ex.getCause() instanceof IOException) throw ex; // keep the previous files
                Constants.Mod.LOG.error("Could not read {}", file, ex);
            }
        }
        return models;
    }

    /** The folder's JSON files in name order. */
    private List<Path> list() throws ConfigException {
        try (Stream<Path> entries = Files.list(directory)) {
            return entries.filter(f -> f.toString().endsWith(".json")).sorted().toList();
        } catch (IOException | UncheckedIOException ex) {
            throw new ConfigException("Could not list " + directory, ex);
        }
    }
}
