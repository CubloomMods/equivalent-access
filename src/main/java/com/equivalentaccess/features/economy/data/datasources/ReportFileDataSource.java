package com.equivalentaccess.features.economy.data.datasources;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Text files in the reports folder. */
public final class ReportFileDataSource {
    /** Where the reports go. */
    private final Path folder;

    /** Writes into {@code folder}. */
    public ReportFileDataSource(Path folder) {
        this.folder = folder;
    }

    /**
     * Writes the lines to {@code name}.tsv, replacing it, and returns the file.
     *
     * @throws ConfigException when it cannot be written
     */
    public Path write(String name, List<String> lines) throws ConfigException {
        Path file = folder.resolve(name + ".tsv");
        try {
            Files.createDirectories(folder);
            return Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new ConfigException("Could not write " + file, ex);
        }
    }
}
