package com.equivalentaccess.shared.config.states;

import com.equivalentaccess.core.constants.Constants;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What lies under the config folder, by the path of each file as in it, such as {@code
 * shops/library.json}: the mod's defaults, then one layer per datapack, lowest first.
 */
public final class LowerLayersState {
    /** The mod's own files. */
    private final Map<String, JsonObject> defaults;

    /** The file that turns the defaults off, if there is a place for one. */
    private final Optional<Path> switchFile;

    /** The datapacks' files of the last load. */
    private volatile Map<String, List<JsonObject>> datapacks = Map.of();

    /** The defaults with the datapacks over them. */
    private volatile Map<String, List<JsonObject>> layered;

    /** The datapack files the last load could not read. */
    private volatile List<String> unreadable = List.of();

    /** Counts the loads, so that readers notice one. */
    private volatile long generation;

    /** When the switch file read last was changed; -1 without it. */
    private long switchChanged = -1;

    /** Whether it turns the defaults off. */
    private boolean off;

    /** Why it cannot be read, if it cannot. */
    private Optional<String> switchProblem = Optional.empty();

    /** Datapacks only. */
    public LowerLayersState() {
        this(Map.of(), Optional.empty());
    }

    /** The mod's {@code defaults} under the datapacks, unless {@code switchFile} removes them. */
    public LowerLayersState(Map<String, JsonObject> defaults, Path switchFile) {
        this(defaults, Optional.of(switchFile));
    }

    /** Keeps what it is given. */
    private LowerLayersState(Map<String, JsonObject> defaults, Optional<Path> switchFile) {
        this.defaults = Map.copyOf(defaults);
        this.switchFile = switchFile;
        this.layered = layer(Map.of());
    }

    /** Takes what the datapacks hold now. */
    public synchronized void replace(Map<String, List<JsonObject>> loaded, List<String> failed) {
        datapacks = Map.copyOf(loaded);
        layered = layer(datapacks);
        unreadable = List.copyOf(failed);
        generation++;
    }

    /** The layers of each file; without the defaults while the switch file removes them. */
    public Map<String, List<JsonObject>> files() {
        return defaultsOff() ? datapacks : layered;
    }

    /** What the last load could not read, and a switch file that cannot be read, one line each. */
    public synchronized List<String> unreadable() {
        look();
        List<String> all = new ArrayList<>(unreadable);
        switchProblem.ifPresent(all::add);
        return all;
    }

    /** The number of the last datapack load. */
    public long generation() {
        return generation;
    }

    /** Changes with every datapack load and with the switch file. */
    public synchronized long stamp() {
        look();
        return 31 * switchChanged + generation;
    }

    /** Whether the switch file removes the defaults. */
    private synchronized boolean defaultsOff() {
        look();
        return off;
    }

    /** Reads the switch file again when it changed; a broken one leaves the last answer. */
    private void look() {
        if (switchFile.isEmpty()) return;
        Path file = switchFile.get();
        try {
            long changed = Files.exists(file) ? Files.getLastModifiedTime(file).toMillis() : -1;
            if (changed == switchChanged) return;
            switchChanged = changed;
            switchProblem = Optional.empty();
            if (changed == -1) {
                off = false;
                return;
            }
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                JsonObject written = JsonParser.parseReader(reader).getAsJsonObject();
                off = written.has("remove") && written.get("remove").getAsBoolean();
            }
        } catch (IOException | RuntimeException ex) {
            Constants.Mod.LOG.error("Could not read {}", file, ex);
            switchProblem = Optional.of(file + ": cannot be read, is it valid JSON?");
        }
    }

    /** The defaults with each datapack file's layers after them. */
    private Map<String, List<JsonObject>> layer(Map<String, List<JsonObject>> loaded) {
        Map<String, List<JsonObject>> all = new LinkedHashMap<>();
        defaults.forEach((path, json) -> all.put(path, new ArrayList<>(List.of(json))));
        loaded.forEach(
                (path, layers) -> all.computeIfAbsent(path, p -> new ArrayList<>()).addAll(layers));
        all.replaceAll((path, layers) -> List.copyOf(layers));
        return Map.copyOf(all);
    }
}
