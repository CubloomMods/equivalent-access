package com.equivalentaccess.shared.config.calculators;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Puts the layers of one config file together, a later one winning. Objects and named list entries
 * merge field by field, other lists are replaced, and {@code "remove": true} takes something out.
 */
public final class JsonMergeCalculator {
    /** The field that takes out what it stands on. */
    private static final String REMOVE = "remove";

    /** The fields that name an entry of a list, the first that is there. */
    private static final List<String> KEYS = List.of("id", "structure");

    /** The lists whose entries are named by another field, by the list's own name. */
    private static final Map<String, List<String>> OTHER_KEYS =
            Map.of(
                    "milestones", List.of("name"),
                    "bossMilestones", List.of("name"),
                    "tiers", List.of("at"));

    /** Holds functions only: never made. */
    private JsonMergeCalculator() {}

    /**
     * The merged file, lowest layer first; empty when there is none or the last word removes it. A
     * layer that says remove and holds more drops what is below and starts over with the rest.
     */
    public static Optional<JsonObject> merge(List<JsonObject> layers) {
        Optional<JsonObject> merged = Optional.empty();
        for (JsonObject layer : layers) {
            JsonObject written = layer;
            if (removes(layer)) {
                merged = Optional.empty();
                written = layer.deepCopy();
                written.remove(REMOVE);
                if (written.size() == 0) continue;
            }
            merged = Optional.of(object(merged.orElseGet(JsonObject::new), written));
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
            } else if (value.isJsonArray() && mergesByKey(name, old, value.getAsJsonArray())) {
                JsonArray below = old == null ? new JsonArray() : old.getAsJsonArray();
                result.add(name, entries(keys(name), below, value.getAsJsonArray()));
            } else {
                result.add(name, value.deepCopy());
            }
        }
        return result;
    }

    /** The fields that name an entry of the list of this name. */
    private static List<String> keys(String list) {
        return OTHER_KEYS.getOrDefault(list, KEYS);
    }

    /** Whether a list is added to the one below; any other list, an empty one too, replaces it. */
    private static boolean mergesByKey(String name, JsonElement old, JsonArray upper) {
        List<String> keys = keys(name);
        if (!isEntryList(keys, upper)) return false;
        if (old == null) return true;
        if (!old.isJsonArray()) return false;
        JsonArray lower = old.getAsJsonArray();
        return lower.isEmpty() || isEntryList(keys, lower);
    }

    /** The entries of both lists; those of the same name are merged field by field. */
    private static JsonArray entries(List<String> keys, JsonArray lower, JsonArray upper) {
        List<JsonObject> kept = new ArrayList<>();
        lower.forEach(entry -> kept.add(entry.getAsJsonObject()));
        List<JsonObject> added = new ArrayList<>();
        for (JsonElement element : upper) {
            JsonObject entry = element.getAsJsonObject();
            String key = key(keys, entry).orElseThrow();
            int at = indexOf(keys, kept, key);
            if (removes(entry)) {
                if (at >= 0) kept.remove(at);
                // one this layer added itself, which is not among the kept
                added.removeIf(each -> key(keys, each).orElseThrow().equals(key));
            } else if (at < 0) {
                added.add(object(new JsonObject(), entry));
            } else {
                kept.set(at, object(kept.get(at), entry));
            }
        }
        JsonArray result = new JsonArray();
        kept.forEach(result::add);
        added.forEach(result::add);
        return result;
    }

    /** Where the entry of this name is, or -1. */
    private static int indexOf(List<String> keys, List<JsonObject> entries, String key) {
        for (int i = 0; i < entries.size(); i++) {
            if (key(keys, entries.get(i)).orElseThrow().equals(key)) return i;
        }
        return -1;
    }

    /** Whether it is a list, not empty, of which every element has a name. */
    private static boolean isEntryList(List<String> keys, JsonArray array) {
        if (array.isEmpty()) return false;
        for (JsonElement element : array) {
            if (!element.isJsonObject() || key(keys, element.getAsJsonObject()).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** The name of an entry. */
    private static Optional<String> key(List<String> keys, JsonObject entry) {
        for (String field : keys) {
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
