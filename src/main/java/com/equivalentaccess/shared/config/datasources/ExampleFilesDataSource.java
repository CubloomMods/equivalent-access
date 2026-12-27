package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The example files a pack maker starts from, written into a config folder that is new. */
public final class ExampleFilesDataSource {
    /** The config folder. */
    private final Path folder;

    /** The examples of this config folder. */
    public ExampleFilesDataSource(Path folder) {
        this.folder = folder;
    }

    /**
     * Adds to {@code examples} the files shipped inside the mod under {@code root}.
     *
     * @throws ConfigException when one of them is not in the mod
     */
    public static Map<String, String> withShipped(
            Map<String, String> examples, String root, List<String> names) throws ConfigException {
        Map<String, String> all = new LinkedHashMap<>(examples);
        for (String name : names) {
            try (InputStream in = ExampleFilesDataSource.class.getResourceAsStream(root + name)) {
                if (in == null) throw new ConfigException("The mod has no example " + name, null);
                all.put(name, new String(in.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException ex) {
                throw new ConfigException("Could not read the example " + name, ex);
            }
        }
        return all;
    }

    /**
     * Writes each example under its file name. A folder that exists is left alone, so that a file a
     * pack deleted stays deleted.
     *
     * @throws ConfigException when the folder or a file cannot be written
     */
    public void install(Map<String, String> examples) throws ConfigException {
        if (Files.exists(folder)) return;
        try {
            Files.createDirectories(folder);
            for (Map.Entry<String, String> example : examples.entrySet()) {
                Path file = folder.resolve(example.getKey());
                Path parent = file.getParent();
                if (parent != null) Files.createDirectories(parent);
                Files.writeString(file, example.getValue(), StandardCharsets.UTF_8);
            }
        } catch (IOException ex) {
            throw new ConfigException("Could not write the examples into " + folder, ex);
        }
    }
}
