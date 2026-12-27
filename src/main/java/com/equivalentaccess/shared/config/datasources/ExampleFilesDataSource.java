package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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
                Files.writeString(
                        folder.resolve(example.getKey()),
                        example.getValue(),
                        StandardCharsets.UTF_8);
            }
        } catch (IOException ex) {
            throw new ConfigException("Could not write the examples into " + folder, ex);
        }
    }
}
