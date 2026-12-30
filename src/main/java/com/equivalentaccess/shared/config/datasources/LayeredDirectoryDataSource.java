package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.calculators.JsonMergeCalculator;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.equivalentaccess.shared.config.models.ReportingModel;
import com.equivalentaccess.shared.config.states.LowerLayersState;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Every file of one folder in its layers, in name order: files of the same name merge, the config
 * folder's winning. A file that cannot be read is logged and left out.
 *
 * @param <M> the model each file holds
 */
public final class LayeredDirectoryDataSource<M> implements ConfigDataSource<List<M>> {
    /** The end of a file read here. */
    private static final String SUFFIX = ".json";

    /** What the datapacks hold. */
    private final LowerLayersState datapacks;

    /** The folder's path in a datapack. */
    private final String folder;

    /** The folder in the config folder. */
    private final Path directory;

    /** Turns a file's name without {@code .json} and its JSON into a model. */
    private final BiFunction<String, JsonObject, M> parser;

    /** Reads {@code folder} of the datapacks and {@code directory} over it. */
    public LayeredDirectoryDataSource(
            LowerLayersState datapacks,
            String folder,
            Path directory,
            BiFunction<String, JsonObject, M> parser) {
        this.datapacks = datapacks;
        this.folder = folder;
        this.directory = directory;
        this.parser = parser;
    }

    /** The config folder's path. */
    @Override
    public String name() {
        return directory.toString();
    }

    /** The number of the last datapack load. */
    @Override
    public long generation() {
        return datapacks.generation();
    }

    /** Changes when a config file changes, comes or goes, and with what lies under. */
    @Override
    public OptionalLong stamp() throws ConfigException {
        long stamp = datapacks.stamp();
        try {
            for (Path file : list()) {
                stamp = 31 * stamp + file.getFileName().toString().hashCode();
                stamp = 31 * stamp + Files.getLastModifiedTime(file).toMillis();
            }
        } catch (IOException ex) {
            throw new ConfigException("Could not open " + directory, ex);
        }
        return OptionalLong.of(stamp);
    }

    /** One model per file name that is readable and not removed. */
    @Override
    public List<M> read() throws ConfigException {
        List<M> models = new ArrayList<>();
        for (String name : names()) {
            readOne(name, models);
        }
        return models;
    }

    /** What is wrong with each file of the folder. */
    @Override
    public List<String> problems() {
        List<String> problems = new ArrayList<>();
        try {
            for (String name : names()) {
                Path file = directory.resolve(name);
                try {
                    Optional<M> model = model(name);
                    if (model.orElse(null) instanceof ReportingModel reporting) {
                        reporting.problems().forEach(p -> problems.add(file + ": " + p));
                    }
                } catch (ConfigException | RuntimeException ex) {
                    problems.add(file + ": " + ConfigDataSource.reason(ex));
                }
            }
        } catch (ConfigException ex) {
            problems.add(directory + ": " + ConfigDataSource.reason(ex));
        }
        return problems;
    }

    /** The file names of the config folder and the datapacks together, in name order. */
    private SortedSet<String> names() throws ConfigException {
        SortedSet<String> names = new TreeSet<>();
        for (Path file : list()) names.add(file.getFileName().toString());
        String prefix = folder + "/";
        for (String path : datapacks.files().keySet()) {
            if (path.startsWith(prefix) && path.indexOf('/', prefix.length()) < 0) {
                names.add(path.substring(prefix.length()));
            }
        }
        return names;
    }

    /** Adds the model of one file name, if it has one. */
    private void readOne(String name, List<M> models) throws ConfigException {
        try {
            model(name).ifPresent(models::add);
        } catch (ConfigException ex) {
            if (ex.getCause() instanceof IOException) throw ex; // keep the previous files
            Constants.Mod.LOG.error("Could not read {}", directory.resolve(name), ex);
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.error("Could not read {}", directory.resolve(name), ex);
        }
    }

    /** The model of one file name; empty when it is removed. */
    private Optional<M> model(String name) throws ConfigException {
        Path file = directory.resolve(name);
        List<JsonObject> layers =
                new ArrayList<>(datapacks.files().getOrDefault(folder + "/" + name, List.of()));
        if (Files.exists(file)) {
            layers.add(new JsonFileDataSource<>(file, Function.identity()).read());
        }
        String id = name.substring(0, name.length() - SUFFIX.length());
        return JsonMergeCalculator.merge(layers).map(merged -> parser.apply(id, merged));
    }

    /** The config folder's files; none without the folder. */
    private List<Path> list() throws ConfigException {
        if (!Files.isDirectory(directory)) return List.of();
        try (Stream<Path> entries = Files.list(directory)) {
            return entries.filter(f -> f.toString().endsWith(SUFFIX) && Files.isRegularFile(f))
                    .sorted()
                    .toList();
        } catch (IOException | UncheckedIOException ex) {
            throw new ConfigException("Could not list " + directory, ex);
        }
    }
}
