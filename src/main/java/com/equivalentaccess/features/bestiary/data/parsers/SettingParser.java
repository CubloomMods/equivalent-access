package com.equivalentaccess.features.bestiary.data.parsers;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/** Reads one object of settings, noting wrong values and unknown names. */
public final class SettingParser {
    /** The object being read. */
    private final JsonObject root;

    /** Every setting asked for, so that the rest can be called unknown. */
    private final List<String> known = new ArrayList<>();

    /** What was wrong so far. */
    public final List<String> problems = new ArrayList<>();

    /** Reads this object. */
    public SettingParser(JsonObject root) {
        this.root = root;
    }

    /** One setting read by the function; empty when missing or wrong. */
    public <T> Optional<T> value(String key, Function<JsonElement, T> read) {
        known.add(key);
        if (!root.has(key) || takesOut(root.get(key))) return Optional.empty();
        try {
            return Optional.of(read.apply(root.get(key)));
        } catch (RuntimeException ex) {
            problems.add("wrong value for '" + key + "': " + root.get(key));
            return Optional.empty();
        }
    }

    /** A true or false setting. */
    public Optional<Boolean> flag(String key) {
        return value(
                key,
                e -> {
                    if (!e.getAsJsonPrimitive().isBoolean()) {
                        throw new IllegalArgumentException(key);
                    }
                    return e.getAsBoolean();
                });
    }

    /** A number that passes the test. */
    public Optional<Double> number(String key, Predicate<Double> fits) {
        return value(
                key,
                e -> {
                    double v = e.getAsDouble();
                    if (!fits.test(v)) throw new IllegalArgumentException(key);
                    return v;
                });
    }

    /** Whether the value only takes the setting out of a lower layer, so it says nothing here. */
    private static boolean takesOut(JsonElement value) {
        if (!value.isJsonObject()) return false;
        JsonElement remove = value.getAsJsonObject().get("remove");
        return remove != null
                && remove.isJsonPrimitive()
                && remove.getAsJsonPrimitive().isBoolean()
                && remove.getAsBoolean();
    }

    /** Notes every name nothing asked for, except those starting with an underscore. */
    public void reportUnknown() {
        for (String key : root.keySet()) {
            if (!known.contains(key) && !key.startsWith("_"))
                problems.add("unknown setting '" + key + "'");
        }
    }
}
