package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/** The files of the mod's defaults, and the readable copy of them that it writes. */
public final class DefaultFilesDataSource {
    /** The folder of the copy, which is the mod's own. */
    private final Path copy;

    /** The defaults copied into {@code copy}. */
    public DefaultFilesDataSource(Path copy) {
        this.copy = copy;
    }

    /**
     * The files shipped inside the mod under {@code root}, by name.
     *
     * @throws ConfigException when one of them is not in the mod
     */
    public static Map<String, String> shipped(String root, List<String> names)
            throws ConfigException {
        Map<String, String> all = new LinkedHashMap<>();
        for (String name : names) {
            try (InputStream in = DefaultFilesDataSource.class.getResourceAsStream(root + name)) {
                if (in == null) throw new ConfigException("The mod has no default " + name, null);
                all.put(name, new String(in.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException ex) {
                throw new ConfigException("Could not read the default " + name, ex);
            }
        }
        return all;
    }

    /**
     * Writes each file under its name, and deletes any other JSON file of the folder.
     *
     * @throws ConfigException when the folder or a file cannot be written
     */
    public void write(Map<String, String> files) throws ConfigException {
        try {
            Files.createDirectories(copy);
            Set<Path> written = new HashSet<>();
            for (Map.Entry<String, String> each : files.entrySet()) {
                Path file = copy.resolve(each.getKey());
                Path parent = file.getParent();
                if (parent != null) Files.createDirectories(parent);
                Files.writeString(file, each.getValue(), StandardCharsets.UTF_8);
                written.add(file);
            }
            List<Path> old;
            try (Stream<Path> found = Files.walk(copy)) {
                old =
                        found.filter(f -> f.toString().endsWith(".json") && !written.contains(f))
                                .toList();
            }
            for (Path file : old) Files.delete(file);
        } catch (IOException | UncheckedIOException ex) {
            throw new ConfigException("Could not write the defaults into " + copy, ex);
        }
    }
}
