package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.OptionalLong;
import java.util.function.Function;

/**
 * One JSON file shipped inside the mod. It never changes while the game runs.
 *
 * @param <M> the model the file holds
 */
public final class JsonResourceDataSource<M> implements ConfigDataSource<M> {
    /** The resource's path in the jar. */
    private final String path;

    /** Turns the JSON into a model. */
    private final Function<JsonObject, M> parser;

    /** Reads the resource at {@code path}, which starts with a slash, with {@code parser}. */
    public JsonResourceDataSource(String path, Function<JsonObject, M> parser) {
        this.path = path;
        this.parser = parser;
    }

    /** The resource's path. */
    @Override
    public String name() {
        return path;
    }

    /** Always the same: a jar does not change. */
    @Override
    public OptionalLong stamp() {
        return OptionalLong.of(0);
    }

    /** Reads and parses the resource. */
    @Override
    public M read() throws ConfigException {
        InputStream found = JsonResourceDataSource.class.getResourceAsStream(path);
        if (found == null) throw new ConfigException("The mod does not hold " + path, null);
        try (Reader reader = new InputStreamReader(found, StandardCharsets.UTF_8)) {
            return parser.apply(new Gson().fromJson(reader, JsonObject.class));
        } catch (IOException | RuntimeException ex) {
            throw new ConfigException("Could not read " + path, ex);
        }
    }
}
