package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.calculators.JsonMergeCalculator;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.equivalentaccess.shared.config.models.ReportingModel;
import com.equivalentaccess.shared.config.states.LowerLayersState;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * One config file that may also be split into the files of a folder, read as one. Lowest first: the
 * datapacks' file, the datapacks' folder, the config folder's folder in name order, the config
 * folder's file. A broken file of the folder or of a datapack is logged and left out; a broken main
 * file fails.
 *
 * @param <M> the model the merged JSON holds
 */
public final class FileAndFolderDataSource<M> implements ConfigDataSource<M> {
    /** The end of a file read here. */
    private static final String SUFFIX = ".json";

    /** What the datapacks hold. */
    private final LowerLayersState datapacks;

    /** The main file's path in a datapack. */
    private final String path;

    /** The main file in the config folder. */
    private final Path file;

    /** The folder's path in a datapack. */
    private final String folderPath;

    /** The folder in the config folder. */
    private final Path folder;

    /** The object of a file whose keys should be in one config file only. */
    private final String section;

    /** The JSON that no layer at all stands for. */
    private final String absent;

    /** Turns the merged JSON into a model. */
    private final Function<JsonObject, M> parser;

    /**
     * Reads {@code name}{@code .json} and the folder {@code name} of the datapacks and of {@code
     * root}. {@code section} is also the object in which each key belongs to one config file.
     */
    public FileAndFolderDataSource(
            LowerLayersState datapacks,
            Path root,
            String name,
            String section,
            String absent,
            Function<JsonObject, M> parser) {
        this.datapacks = datapacks;
        this.path = name + SUFFIX;
        this.file = root.resolve(path);
        this.folderPath = name;
        this.folder = root.resolve(name);
        this.section = section;
        this.absent = absent;
        this.parser = parser;
    }

    /** The main file, and the folder when there is one. */
    @Override
    public String name() {
        return Files.isDirectory(folder) ? file + " and " + folder : file.toString();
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
            for (Path each : configFiles()) {
                stamp = 31 * stamp + each.getFileName().toString().hashCode();
                stamp = 31 * stamp + Files.getLastModifiedTime(each).toMillis();
            }
        } catch (IOException ex) {
            throw new ConfigException("Could not open " + folder, ex);
        }
        return OptionalLong.of(stamp);
    }

    /** Only content that is there is mentioned. */
    @Override
    public boolean announces() {
        return Files.exists(file)
                || Files.isDirectory(folder)
                || datapacks.files().keySet().stream().anyMatch(this::isMine);
    }

    /** Merges the layers and parses the result. */
    @Override
    public M read() throws ConfigException {
        List<JsonObject> layers = new ArrayList<>();
        datapackFiles()
                .forEach((each, found) ->
                        found.forEach(layer -> add(layers, layer, "datapack " + each)));
        for (Path each : folderFiles()) {
            try {
                add(layers, json(each), each.toString());
            } catch (ConfigException ex) {
                if (ex.getCause() instanceof IOException) throw ex; // keep the previous files
                Constants.Mod.LOG.error("Could not read {}", each, ex);
            }
        }
        // the main file is not left out: a broken one fails, so that the last good values stay
        if (Files.exists(file)) layers.add(json(file));
        try {
            return parser.apply(
                    JsonMergeCalculator.merge(layers)
                            .orElseGet(() -> JsonParser.parseString(absent).getAsJsonObject()));
        } catch (RuntimeException ex) {
            throw new ConfigException("Could not read " + name(), ex);
        }
    }

    /** The files that cannot be read, the keys given twice and what the model left out. */
    @Override
    public List<String> problems() {
        List<String> problems = new ArrayList<>();
        Map<String, List<String>> listed = new LinkedHashMap<>();
        boolean mainFails = false;
        try {
            for (Path each : configFiles()) {
                try {
                    JsonObject root = json(each);
                    if (!usable(root)) {
                        problems.add(each + ": " + unusable());
                        mainFails |= each.equals(file);
                    } else if (root.has(section)) {
                        root.getAsJsonObject(section)
                                .keySet()
                                .forEach(key ->
                                        listed.computeIfAbsent(key, k -> new ArrayList<>())
                                                .add(each.getFileName().toString()));
                    }
                } catch (ConfigException | RuntimeException ex) {
                    problems.add(each + ": " + ConfigDataSource.reason(ex));
                    mainFails |= each.equals(file);
                }
            }
            datapackFiles()
                    .forEach((each, found) -> {
                        if (!found.stream().allMatch(this::usable)) {
                            problems.add("datapack " + each + ": " + unusable());
                        }
                    });
            listed.forEach((key, in) -> {
                if (in.size() > 1) {
                    problems.add(
                            key
                                    + " is in "
                                    + in.stream().collect(Collectors.joining(" and "))
                                    + ", and the last one wins");
                }
            });
            // a broken main file is already named, and reading would only name it again
            if (!mainFails && read() instanceof ReportingModel reporting) {
                reporting.problems().forEach(p -> problems.add(name() + ": " + p));
            }
        } catch (ConfigException ex) {
            problems.add(name() + ": " + ConfigDataSource.reason(ex));
        }
        return problems;
    }

    /**
     * The datapacks' layers of the main file, then of each file of the folder, in the order they
     * are laid over each other.
     */
    private Map<String, List<JsonObject>> datapackFiles() {
        Map<String, List<JsonObject>> found = new LinkedHashMap<>();
        Map<String, List<JsonObject>> all = datapacks.files();
        if (all.containsKey(path)) found.put(path, all.get(path));
        new TreeMap<>(all)
                .forEach((each, layers) -> {
                    if (inFolder(each)) found.put(each, layers);
                });
        return found;
    }

    /** Adds the layer unless merging it would take away what the lower ones hold. */
    private void add(List<JsonObject> layers, JsonObject layer, String from) {
        if (usable(layer)) {
            layers.add(layer);
        } else {
            Constants.Mod.LOG.error("Could not read {}: {}", from, unusable());
        }
    }

    /** Whether the file's section, if it has one, is an object. */
    private boolean usable(JsonObject layer) {
        return !layer.has(section) || layer.get(section).isJsonObject();
    }

    /** What is wrong with a file that is not usable. */
    private String unusable() {
        return "\"" + section + "\" is not an object";
    }

    /** The config folder's files, the one that wins last. */
    private List<Path> configFiles() throws ConfigException {
        List<Path> files = new ArrayList<>(folderFiles());
        if (Files.exists(file)) files.add(file);
        return files;
    }

    /** The files of the config folder's folder, in name order; none without it. */
    private List<Path> folderFiles() throws ConfigException {
        if (!Files.isDirectory(folder)) return List.of();
        try (Stream<Path> entries = Files.list(folder)) {
            return entries.filter(f -> f.toString().endsWith(SUFFIX) && Files.isRegularFile(f))
                    .sorted()
                    .toList();
        } catch (IOException | UncheckedIOException ex) {
            throw new ConfigException("Could not list " + folder, ex);
        }
    }

    /** One file as JSON. */
    private static JsonObject json(Path file) throws ConfigException {
        return new JsonFileDataSource<>(file, Function.identity()).read();
    }

    /** Whether a datapack path is the main file or one of the folder. */
    private boolean isMine(String each) {
        return each.equals(path) || inFolder(each);
    }

    /** Whether a datapack path is a file directly in the folder. */
    private boolean inFolder(String each) {
        String prefix = folderPath + "/";
        return each.startsWith(prefix) && each.indexOf('/', prefix.length()) < 0;
    }
}
