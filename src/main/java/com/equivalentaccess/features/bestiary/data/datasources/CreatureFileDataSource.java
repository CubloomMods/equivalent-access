package com.equivalentaccess.features.bestiary.data.datasources;

import com.equivalentaccess.features.bestiary.data.models.OverrideModel;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.equivalentaccess.shared.config.datasources.JsonFileDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.OptionalLong;

/** One creature's file. A missing file says nothing, and is not written. */
public final class CreatureFileDataSource implements ConfigDataSource<OverrideModel> {
    /** The stamp of a file that is not there. */
    private static final long MISSING = 0;

    /** The creature's file. */
    private final Path file;

    /** Reads this file, which may not exist. */
    public CreatureFileDataSource(Path file) {
        this.file = file;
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

    /** Only a file somebody made is mentioned. */
    @Override
    public boolean announces() {
        return Files.exists(file);
    }

    /** What the file says; nothing while there is none. */
    @Override
    public OverrideModel read() throws ConfigException {
        if (!Files.exists(file)) return OverrideModel.fromJson(new JsonObject());
        return new JsonFileDataSource<>(file, "", OverrideModel::fromJson).read();
    }
}
