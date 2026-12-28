package com.equivalentaccess.shared.config.states;

import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;

/**
 * The config files the loaded datapacks hold, by their path as in the config folder, such as {@code
 * shops/library.json}. Each has one layer per pack, lowest first.
 */
public final class DatapackState {
    /** The files of the last load. */
    private volatile Map<String, List<JsonObject>> files = Map.of();

    /** Counts the loads, so that readers notice one. */
    private volatile long generation;

    /** Takes what was just loaded. */
    public synchronized void replace(Map<String, List<JsonObject>> loaded) {
        files = Map.copyOf(loaded);
        generation++;
    }

    /** The files of the last load. */
    public Map<String, List<JsonObject>> files() {
        return files;
    }

    /** The number of the last load. */
    public long generation() {
        return generation;
    }
}
