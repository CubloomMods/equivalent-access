package com.equivalentaccess.shared.config;

import com.equivalentaccess.EquivalentAccess;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Like ConfigFile, but for every *.json in config/equivalent_access/<folder>/ (hot-reloaded when
 * any file changes).
 */
public final class ConfigDirectory<T> {
    private static final Gson GSON = new Gson();

    private final Path dir;
    private final Function<JsonObject, T> parser;
    private List<T> values = List.of();
    private long stamp = Long.MIN_VALUE;

    public ConfigDirectory(String folder, Function<JsonObject, T> parser) {
        this.dir = FMLPaths.CONFIGDIR.get().resolve(EquivalentAccess.MOD_ID).resolve(folder);
        this.parser = parser;
    }

    public synchronized List<T> get() {
        try {
            if (!Files.isDirectory(dir)) return values;
            long newest = 0;
            List<Path> files = new ArrayList<>();
            try (Stream<Path> s = Files.list(dir)) {
                s.filter(f -> f.getFileName().toString().endsWith(".json"))
                        .sorted()
                        .forEach(files::add);
            }
            for (Path f : files)
                newest = Math.max(newest, Files.getLastModifiedTime(f).toMillis() + files.size());
            if (newest == stamp) return values;
            List<T> out = new ArrayList<>();
            for (Path f : files) {
                try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
                    out.add(parser.apply(GSON.fromJson(r, JsonObject.class)));
                } catch (RuntimeException ex) {
                    EquivalentAccess.LOG.error("Could not read {}", f, ex);
                }
            }
            values = List.copyOf(out);
            stamp = newest;
            EquivalentAccess.LOG.info(
                    "Loaded {} file(s) from {}", values.size(), dir.getFileName());
        } catch (IOException | RuntimeException ex) {
            EquivalentAccess.LOG.error("Could not read {}; keeping previous values", dir, ex);
        }
        return values;
    }
}
