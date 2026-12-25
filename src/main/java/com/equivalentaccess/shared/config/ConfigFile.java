package com.equivalentaccess.shared.config;

import com.equivalentaccess.EquivalentAccess;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;
import net.neoforged.fml.loading.FMLPaths;

/**
 * A JSON file under config/equivalent_access/ that is parsed into a typed value and transparently
 * re-read when it changes on disk. A sample file is written if missing.
 */
public final class ConfigFile<T> {
    private static final Gson GSON = new Gson();

    private final Path file;
    private final String sample;
    private final Function<JsonObject, T> parser;
    private T value;
    private long stamp = Long.MIN_VALUE;

    public ConfigFile(String fileName, String sample, Function<JsonObject, T> parser) {
        this.file = FMLPaths.CONFIGDIR.get().resolve(EquivalentAccess.MOD_ID).resolve(fileName);
        this.sample = sample;
        this.parser = parser;
        this.value = parser.apply(new JsonObject());
    }

    public synchronized T get() {
        try {
            if (!Files.exists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, sample, StandardCharsets.UTF_8);
            }
            long modified = Files.getLastModifiedTime(file).toMillis();
            if (modified != stamp) {
                try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    value = parser.apply(GSON.fromJson(r, JsonObject.class));
                }
                stamp = modified;
                EquivalentAccess.LOG.info("Loaded {}", file.getFileName());
            }
        } catch (IOException | RuntimeException ex) {
            EquivalentAccess.LOG.error("Could not read {}; keeping previous values", file, ex);
        }
        return value;
    }
}
