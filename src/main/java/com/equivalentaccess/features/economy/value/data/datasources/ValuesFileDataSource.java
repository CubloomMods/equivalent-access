package com.equivalentaccess.features.economy.value.data.datasources;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** {@code values.json} as it is written, so that a change keeps what it does not touch. */
public final class ValuesFileDataSource {
    /** Writes the file indented, for people to read. */
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** The pack's values file. */
    private final Path file;

    /** The file at {@code file}. */
    public ValuesFileDataSource(Path file) {
        this.file = file;
    }

    /**
     * The whole file, with an empty {@code values} object when there is no file yet.
     *
     * @throws ConfigException when it cannot be read or is not such a file
     */
    public JsonObject read() throws ConfigException {
        if (!Files.exists(file)) {
            JsonObject empty = new JsonObject();
            empty.add("values", new JsonObject());
            return empty;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null || !root.has("values") || !root.get("values").isJsonObject()) {
                throw new ConfigException(file + " holds no values object", null);
            }
            return root;
        } catch (IOException | RuntimeException ex) {
            throw new ConfigException("Could not read " + file, ex);
        }
    }

    /**
     * Replaces the file, so that a failed write leaves the old one.
     *
     * @throws ConfigException when it cannot be written
     */
    public void write(JsonObject root) throws ConfigException {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            Path next = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(next, GSON.toJson(root), StandardCharsets.UTF_8);
            Files.move(next, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new ConfigException("Could not write " + file, ex);
        }
    }
}
