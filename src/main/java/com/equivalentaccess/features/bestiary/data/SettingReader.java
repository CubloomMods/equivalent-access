package com.equivalentaccess.features.bestiary.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/** Reads one object of settings, noting wrong values and unknown names. */
final class SettingReader {
    private final JsonObject root;
    private final List<String> known = new ArrayList<>();
    final List<String> problems = new ArrayList<>();

    SettingReader(JsonObject root) {
        this.root = root;
    }

    <T> Optional<T> value(String key, Function<JsonElement, T> read) {
        known.add(key);
        if (!root.has(key)) return Optional.empty();
        try {
            return Optional.of(read.apply(root.get(key)));
        } catch (RuntimeException ex) {
            problems.add("wrong value for '" + key + "': " + root.get(key));
            return Optional.empty();
        }
    }

    Optional<Boolean> flag(String key) {
        return value(
                key,
                e -> {
                    if (!e.getAsJsonPrimitive().isBoolean()) {
                        throw new IllegalArgumentException(key);
                    }
                    return e.getAsBoolean();
                });
    }

    Optional<Double> number(String key, Predicate<Double> fits) {
        return value(
                key,
                e -> {
                    double v = e.getAsDouble();
                    if (!fits.test(v)) throw new IllegalArgumentException(key);
                    return v;
                });
    }

    void reportUnknown() {
        for (String key : root.keySet()) {
            if (!known.contains(key) && !key.startsWith("_"))
                problems.add("unknown setting '" + key + "'");
        }
    }
}
