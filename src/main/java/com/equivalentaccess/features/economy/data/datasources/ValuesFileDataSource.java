package com.equivalentaccess.features.economy.data.datasources;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.data.models.ValuesFileModel;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** {@code economy/values.json} and the files of {@code values/}, as they are written. */
public final class ValuesFileDataSource {
    /** Writes the file indented, for people to read. */
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** The pack's values file. */
    private final Path main;

    /** The folder of more values files. */
    private final Path folder;

    /** The file {@code main} and the folder {@code folder}. */
    public ValuesFileDataSource(Path main, Path folder) {
        this.main = main;
        this.folder = folder;
    }

    /** The values file, which may not be there yet. */
    public Path main() {
        return main;
    }

    /**
     * The files that are there, the one that wins last.
     *
     * @throws ConfigException when the folder cannot be listed
     */
    public List<Path> files() throws ConfigException {
        List<Path> files = new ArrayList<>();
        if (Files.isDirectory(folder)) {
            try (Stream<Path> entries = Files.list(folder)) {
                entries.filter(f -> f.toString().endsWith(".json") && Files.isRegularFile(f))
                        .sorted()
                        .forEach(files::add);
            } catch (IOException | UncheckedIOException ex) {
                throw new ConfigException("Could not list " + folder, ex);
            }
        }
        if (Files.exists(main)) files.add(main);
        return files;
    }

    /** The file's name as a pack maker knows it, such as {@code economy/values/ores.json}. */
    public String label(Path file) {
        String name = String.valueOf(file.getFileName());
        return file.equals(main) ? name : folder.getFileName() + "/" + name;
    }

    /**
     * The whole file, with an empty {@code values} object when there is no file yet.
     *
     * @throws ConfigException when it cannot be read or is not such a file
     */
    public ValuesFileModel read(Path file) throws ConfigException {
        if (!Files.exists(file)) {
            JsonObject empty = new JsonObject();
            empty.add(Constants.Value.VALUES_SECTION, new JsonObject());
            return new ValuesFileModel(empty);
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null
                    || !root.has(Constants.Value.VALUES_SECTION)
                    || !root.get(Constants.Value.VALUES_SECTION).isJsonObject()) {
                throw new ConfigException(file + " holds no values object", null);
            }
            return new ValuesFileModel(root);
        } catch (IOException | RuntimeException ex) {
            throw new ConfigException("Could not read " + file, ex);
        }
    }

    /**
     * Replaces the file, so that a failed write leaves the old one.
     *
     * @throws ConfigException when it cannot be written
     */
    public void write(Path file, ValuesFileModel model) throws ConfigException {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            Path next = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(next, GSON.toJson(model.root()), StandardCharsets.UTF_8);
            Files.move(next, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new ConfigException("Could not write " + file, ex);
        }
    }
}
