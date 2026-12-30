package com.equivalentaccess.shared.config.calculators;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Finds the files and settings the mod does not read. {@code known} has a shape for each file, by
 * its name or a pattern of it: an object of settings, a list of one entry's shape, or anything else
 * for a value that is not looked into.
 */
public final class UnknownNamesCalculator {
    /** Stands for any one folder or file name, and for any setting name. */
    private static final String ANY = "*";

    /** A setting that may stand anywhere. */
    private static final String REMOVE = "remove";

    /** The start of a name that is a note of the pack's own. */
    private static final String NOTE = "_";

    /** Holds functions only: never made. */
    private UnknownNamesCalculator() {}

    /** The shape of the file at this path of the config folder; empty when the mod reads none. */
    public static Optional<JsonElement> shape(JsonObject known, String path) {
        if (known.has(path)) return Optional.of(known.get(path));
        return known.entrySet().stream()
                .filter(each -> matches(each.getKey(), path))
                .map(Map.Entry::getValue)
                .findFirst();
    }

    /** One line for each setting of {@code written} that {@code shape} does not have. */
    public static List<String> settings(JsonElement shape, JsonElement written) {
        List<String> problems = new ArrayList<>();
        look(shape, written, "", problems);
        return problems;
    }

    /** Whether a path fits a pattern, name by name. */
    private static boolean matches(String pattern, String path) {
        String[] wanted = pattern.split("/", -1);
        String[] given = path.split("/", -1);
        if (wanted.length != given.length) return false;
        for (int i = 0; i < wanted.length; i++) {
            if (!wanted[i].equals(ANY) && !wanted[i].equals(given[i])) return false;
        }
        return true;
    }

    /** Goes through {@code written} beside its shape; {@code at} says where it is. */
    private static void look(
            JsonElement shape, JsonElement written, String at, List<String> problems) {
        if (shape.isJsonObject() && written.isJsonObject()) {
            JsonObject settings = shape.getAsJsonObject();
            for (var field : written.getAsJsonObject().entrySet()) {
                String name = field.getKey();
                String where = at.isEmpty() ? name : at + "." + name;
                JsonElement below = settings.has(name) ? settings.get(name) : settings.get(ANY);
                if (below != null) {
                    look(below, field.getValue(), where, problems);
                } else if (!name.equals(REMOVE) && !name.startsWith(NOTE)) {
                    problems.add("unknown setting '" + where + "'");
                }
            }
        } else if (shape.isJsonArray() && written.isJsonArray()) {
            JsonElement entry = shape.getAsJsonArray().get(0);
            JsonArray list = written.getAsJsonArray();
            for (int i = 0; i < list.size(); i++) {
                look(entry, list.get(i), at + "[" + (i + 1) + "]", problems);
            }
        }
    }
}
