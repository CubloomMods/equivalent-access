package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.OptionalLong;
import java.util.function.Function;

/**
 * One JSON config file. A missing file is written from its sample, so pack makers have something to
 * start from.
 *
 * @param <M> the model the file holds
 */
public final class JsonFileDataSource<M> implements ConfigDataSource<M> {
    /** Reads the file's text into JSON. */
    private static final Gson GSON = new Gson();

    /** The file read. */
    private final Path file;

    /** What a missing file is created with. */
    private final String sample;

    /** Turns the JSON into a model. */
    private final Function<JsonObject, M> parser;

    /** Reads {@code file} with {@code parser}; {@code sample} is what a missing file is given. */
    public JsonFileDataSource(Path file, String sample, Function<JsonObject, M> parser) {
        this.file = file;
        this.sample = sample;
        this.parser = parser;
    }

    /** The file path. */
    @Override
    public String name() {
        return file.toString();
    }

    /** The modification time; writes the sample first when the file is missing. */
    @Override
    public OptionalLong stamp() throws ConfigException {
        try {
            if (!Files.exists(file)) {
                Path parent = file.getParent();
                if (parent != null) Files.createDirectories(parent);
                Files.writeString(file, sample, StandardCharsets.UTF_8);
            }
            return OptionalLong.of(Files.getLastModifiedTime(file).toMillis());
        } catch (IOException ex) {
            throw new ConfigException("Could not open " + file, ex);
        }
    }

    /** Parses the whole file. */
    @Override
    public M read() throws ConfigException {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return parser.apply(GSON.fromJson(reader, JsonObject.class));
        } catch (IOException | RuntimeException ex) {
            throw new ConfigException("Could not read " + file, ex);
        }
    }
}
