package com.equivalentaccess.shared.config.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.calculators.UnknownNamesCalculator;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.equivalentaccess.shared.config.datasources.JsonFileDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

/** What the config folder holds that the mod does not read, such as an old name. */
public final class UnknownNamesService {
    /** The config folder. */
    private final Path folder;

    /** The names the mod reads. */
    private final ConfigDataSource<JsonObject> known;

    /** Looks through {@code folder} for what {@code known} does not name. */
    public UnknownNamesService(Path folder, ConfigDataSource<JsonObject> known) {
        this.folder = folder;
        this.known = known;
    }

    /** One line for each unknown file or setting. A file that is no JSON is left to its reader. */
    public List<String> problems() {
        List<String> problems = new ArrayList<>();
        if (!Files.isDirectory(folder)) return problems;
        try (Stream<Path> files = Files.walk(folder)) {
            JsonObject names = known.read();
            files.filter(f -> Files.isRegularFile(f) && f.toString().endsWith(".json"))
                    .sorted()
                    .forEach(file -> check(names, file, problems));
        } catch (IOException | UncheckedIOException | ConfigException ex) {
            Constants.Mod.LOG.error("Could not look through {}", folder, ex);
            problems.add(folder + ": " + ConfigDataSource.reason(ex));
        }
        return problems;
    }

    /** Adds what one file holds that is unknown; the mod's own folder is left out. */
    private void check(JsonObject names, Path file, List<String> problems) {
        String path = folder.relativize(file).toString().replace('\\', '/');
        if (path.startsWith(Constants.Value.GENERATED_FOLDER + "/")) return;
        Optional<JsonElement> shape = UnknownNamesCalculator.shape(names, path);
        if (shape.isEmpty()) {
            problems.add(file + ": the mod reads no file of this name");
            return;
        }
        try {
            JsonObject written = new JsonFileDataSource<>(file, Function.identity()).read();
            if (written == null) return;
            UnknownNamesCalculator.settings(shape.get(), written)
                    .forEach(problem -> problems.add(file + ": " + problem));
        } catch (ConfigException ex) {
            Constants.Mod.LOG.debug("Not checking the names of {}", file, ex);
        }
    }
}
