package com.equivalentaccess.shared.config.calculators;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Puts the layers of one config file together, a later one winning. Objects merge key by key, lists
 * of things with an id merge one by one, and {@code "remove": true} takes something out.
 */
public final class JsonMergeCalculator {
    /** The field that takes out what it stands on. */
    private static final String REMOVE = "remove";

    /** The fields that name an entry of a list, the first that is there. */
    private static final List<String> KEYS = List.of("id", "structure");

    /** Holds functions only: never made. */
    private JsonMergeCalculator() {}

    /**
     * The merged file, lowest layer first; empty when there is none or the last word removes it.
     */
    public static Optional<JsonObject> merge(List<JsonObject> layers) {
        Optional<JsonObject> merged = Optional.empty();
        for (JsonObject layer : layers) {
            if (removes(layer)) {
                merged = Optional.empty();
            } else {
                merged = Optional.of(object(merged.orElseGet(JsonObject::new), layer));
            }
        }
        return merged;
    }

    /** One object with another laid over it. */
    private static JsonObject object(JsonObject lower, JsonObject upper) {
        JsonObject result = lower.deepCopy();
        for (var field : upper.entrySet()) {
            String name = field.getKey();
            JsonElement value = field.getValue();
            JsonElement old = result.get(name);
            if (value.isJsonObject() && removes(value.getAsJsonObject())) {
                result.remove(name);
            } else if (value.isJsonObject()) {
                JsonObject below =
                        old != null && old.isJsonObject()
                                ? old.getAsJsonObject()
                                : new JsonObject();
                result.add(name, object(below, value.getAsJsonObject()));
            } else if (value.isJsonArray() && mergesByKey(old, value.getAsJsonArray())) {
                JsonArray below = old == null ? new JsonArray() : old.getAsJsonArray();
                result.add(name, entries(below, value.getAsJsonArray()));
            } else {
                result.add(name, value.deepCopy());
            }
        }
        return result;
    }

    /** Whether a list is added to the one below; any other list replaces it. */
    private static boolean mergesByKey(JsonElement old, JsonArray upper) {
        if (old == null) return isEntryList(upper);
        if (!old.isJsonArray() || !isEntryList(old.getAsJsonArray())) return false;
        return upper.isEmpty() || isEntryList(upper);
    }

    /**
     * The entries of both lists. One of the same name replaces the lower one, unless it holds
     * entries of its own, such as a rank and its skills: then the two are merged.
     */
    private static JsonArray entries(JsonArray lower, JsonArray upper) {
        List<JsonObject> kept = new ArrayList<>();
        lower.forEach(entry -> kept.add(entry.getAsJsonObject()));
        List<JsonObject> added = new ArrayList<>();
        for (JsonElement element : upper) {
            JsonObject entry = element.getAsJsonObject();
            String key = key(entry).orElseThrow();
            int at = indexOf(kept, key);
            if (removes(entry)) {
                if (at >= 0) kept.remove(at);
            } else if (at < 0) {
                added.add(object(new JsonObject(), entry));
            } else if (holdsEntries(kept.get(at)) || holdsEntries(entry)) {
                kept.set(at, object(kept.get(at), entry));
            } else {
                kept.set(at, object(new JsonObject(), entry));
            }
        }
        JsonArray result = new JsonArray();
        kept.forEach(result::add);
        added.forEach(result::add);
        return result;
    }

    /** Where the entry of this name is, or -1. */
    private static int indexOf(List<JsonObject> entries, String key) {
        for (int i = 0; i < entries.size(); i++) {
            if (key(entries.get(i)).orElseThrow().equals(key)) return i;
        }
        return -1;
    }

    /** Whether it is a list, not empty, of which every element has a name. */
    private static boolean isEntryList(JsonArray array) {
        if (array.isEmpty()) return false;
        for (JsonElement element : array) {
            if (!element.isJsonObject() || key(element.getAsJsonObject()).isEmpty()) return false;
        }
        return true;
    }

    /** Whether one of its fields is such a list. */
    private static boolean holdsEntries(JsonObject object) {
        return object.entrySet().stream()
                .anyMatch(f ->
                        f.getValue().isJsonArray() && isEntryList(f.getValue().getAsJsonArray()));
    }

    /** The name of an entry. */
    private static Optional<String> key(JsonObject entry) {
        for (String field : KEYS) {
            if (entry.get(field) instanceof JsonPrimitive value) {
                return Optional.of(value.getAsString());
            }
        }
        return Optional.empty();
    }

    /** Whether it asks to be taken out. */
    private static boolean removes(JsonObject object) {
        return object.get(REMOVE) instanceof JsonPrimitive value && value.getAsBoolean();
    }
}
