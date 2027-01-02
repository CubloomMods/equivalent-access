package com.equivalentaccess.features.bestiary.data.datasources;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** One creature's file of the config folder, as a command changes it. */
public final class CreatureFileDataSource {
    /** The file. */
    private final Path file;

    /** Reads and writes {@code file}. */
    public CreatureFileDataSource(Path file) {
        this.file = file;
    }

    /**
     * What the file holds; nothing when there is none.
     *
     * @throws IOException when it cannot be read or is not a JSON object
     */
    public JsonObject read() throws IOException {
        if (!Files.exists(file)) return new JsonObject();
        String text = Files.readString(file, StandardCharsets.UTF_8);
        if (text.isBlank()) return new JsonObject();
        try {
            return JsonParser.parseString(text).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException ex) {
            throw new IOException(file + " is not a JSON object", ex);
        }
    }

    /** Writes {@code content} in place of the file, making its folder. */
    public void write(JsonObject content) throws IOException {
        Path folder = file.getParent();
        if (folder != null) Files.createDirectories(folder);
        String text = new GsonBuilder().setPrettyPrinting().create().toJson(content);
        Files.writeString(file, text + "\n", StandardCharsets.UTF_8);
    }
}
