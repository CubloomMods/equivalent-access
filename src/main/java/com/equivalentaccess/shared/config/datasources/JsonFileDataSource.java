package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.OptionalLong;
import java.util.function.Function;

/**
 * One JSON config file, which is only read. A missing file is empty content, so that a pack which
 * deletes one removes what it held.
 *
 * @param <M> the model the file holds
 */
public final class JsonFileDataSource<M> implements ConfigDataSource<M> {
    /** Reads the file's text into JSON. */
    private static final Gson GSON = new Gson();

    /** The stamp of a file that is not there. */
    private static final long MISSING = -1;

    /** The file read. */
    private final Path file;

    /** The JSON a missing file stands for. */
    private final String absent;

    /** Turns the JSON into a model. */
    private final Function<JsonObject, M> parser;

    /** Reads {@code file} with {@code parser}; a missing file is an empty object. */
    public JsonFileDataSource(Path file, Function<JsonObject, M> parser) {
        this(file, "{}", parser);
    }

    /** The same, for a parser whose empty content is not {@code {}} but {@code absent}. */
    public JsonFileDataSource(Path file, String absent, Function<JsonObject, M> parser) {
        this.file = file;
        this.absent = absent;
        this.parser = parser;
    }

    /** The file path. */
    @Override
    public String name() {
        return file.toString();
    }

    /** The modification time, or a fixed number while there is no file. */
    @Override
    public OptionalLong stamp() throws ConfigException {
        if (!Files.exists(file)) return OptionalLong.of(MISSING);
        try {
            return OptionalLong.of(Files.getLastModifiedTime(file).toMillis());
        } catch (IOException ex) {
            throw new ConfigException("Could not open " + file, ex);
        }
    }

    /** Only a file that is there is mentioned. */
    @Override
    public boolean announces() {
        return Files.exists(file);
    }

    /** Parses the whole file, or the empty content while there is none. */
    @Override
    public M read() throws ConfigException {
        try (Reader reader =
                Files.exists(file)
                        ? Files.newBufferedReader(file, StandardCharsets.UTF_8)
                        : new StringReader(absent)) {
            return parser.apply(GSON.fromJson(reader, JsonObject.class));
        } catch (IOException | RuntimeException ex) {
            throw new ConfigException("Could not read " + file, ex);
        }
    }
}
