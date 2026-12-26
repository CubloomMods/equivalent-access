package com.equivalentaccess.features.economy.knowledge.data.models;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The whole of {@code knowledge_sets.json}: set id to item ids and tags. */
public record KnowledgeSetsModel(Map<String, List<String>> sets) {
    /** Keeps its own copies of what it is given. */
    public KnowledgeSetsModel {
        sets = Collections.unmodifiableMap(new LinkedHashMap<>(sets));
    }

    /** Reads the file. */
    public static KnowledgeSetsModel fromJson(JsonObject root) {
        Map<String, List<String>> out = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> set : root.entrySet()) {
            List<String> entries = new ArrayList<>();
            set.getValue().getAsJsonArray().forEach(e -> entries.add(e.getAsString()));
            out.put(set.getKey(), List.copyOf(entries));
        }
        return new KnowledgeSetsModel(out);
    }

    /** The sets the file defines, in file order. */
    public Map<String, List<String>> toEntity() {
        return java.util.Collections.unmodifiableMap(new LinkedHashMap<>(sets));
    }
}
