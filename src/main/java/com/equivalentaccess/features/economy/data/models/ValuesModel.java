package com.equivalentaccess.features.economy.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.data.parsers.ValueRuleParser;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import com.equivalentaccess.shared.config.models.ReportingModel;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * {@code values.json}: an object {@code values} of item id, or {@code #} and a tag id, to a whole
 * value; an item id may instead have an object of value, lesson and rules.
 *
 * @param values the values written, by item id or tag
 * @param learns what selling an item teaches, empty for nothing
 * @param rules what the data on a stack changes, by item id or {@code #} and a tag id
 */
public record ValuesModel(
        Map<String, Long> values,
        Map<String, Optional<String>> learns,
        boolean builtInValues,
        List<String> problems,
        Map<String, List<ValueRuleEntity>> rules)
        implements ReportingModel {
    /** The words an entry written as an object may have. */
    private static final Set<String> ENTRY_WORDS =
            Set.of(
                    "value",
                    "learns",
                    "by",
                    "each",
                    "field",
                    "prices",
                    "times",
                    "per_level",
                    "name",
                    "level",
                    "rules");

    /** Keeps its own copies. */
    public ValuesModel {
        values = Map.copyOf(values);
        learns = Map.copyOf(learns);
        problems = List.copyOf(problems);
        rules = Map.copyOf(rules);
    }

    /** Reads the file; an entry of no known form is logged and left out. */
    public static ValuesModel fromJson(JsonObject root) {
        Map<String, Long> numbers = new LinkedHashMap<>();
        Map<String, Optional<String>> learns = new LinkedHashMap<>();
        Map<String, List<ValueRuleEntity>> rules = new LinkedHashMap<>();
        List<String> problems = new ArrayList<>();
        boolean builtIn = !root.has("builtInValues") || root.get("builtInValues").getAsBoolean();
        // a file that only turns the built-in values off needs no list
        JsonObject listed =
                root.has("values") || !root.has("builtInValues")
                        ? root.getAsJsonObject("values")
                        : new JsonObject();
        for (Map.Entry<String, JsonElement> entry : listed.entrySet()) {
            String key = entry.getKey();
            try {
                JsonElement value = entry.getValue();
                if (value.isJsonObject()) {
                    readObject(key, value.getAsJsonObject(), numbers, learns, rules);
                } else {
                    numbers.put(key, whole(value));
                }
            } catch (RuntimeException ex) {
                problems.add("left out the value of '" + key + "': " + ex.getMessage());
                Constants.Mod.LOG.warn("Left out the value of '{}': {}", key, ex.getMessage());
            }
        }
        return new ValuesModel(numbers, learns, builtIn, problems, rules);
    }

    /** Reads an entry written as an object; a bad one throws and adds nothing. */
    private static void readObject(
            String key,
            JsonObject entry,
            Map<String, Long> numbers,
            Map<String, Optional<String>> learns,
            Map<String, List<ValueRuleEntity>> rules) {
        if (entry.size() == 0
                || !ENTRY_WORDS.containsAll(entry.keySet())
                // a tag only prices: what a sale teaches is said item by item
                || (key.startsWith("#") && entry.has("learns"))) {
            throw new IllegalArgumentException("not a value entry");
        }
        Optional<Long> value = Optional.ofNullable(entry.get("value")).map(ValuesModel::whole);
        JsonElement taught = entry.get("learns");
        List<ValueRuleEntity> written = ValueRuleParser.parse(entry);
        // all are read before any is kept, so that a bad entry adds nothing
        if (taught != null) learns.put(key, target(taught));
        value.ifPresent(number -> numbers.put(key, number));
        if (!written.isEmpty()) rules.put(key, written);
    }

    /** A whole number of 0 or more; anything else throws. */
    private static long whole(JsonElement value) {
        long amount = value.getAsBigDecimal().longValueExact();
        if (amount < 0) throw new ArithmeticException("below 0");
        return amount;
    }

    /** An item id, or empty for {@code false}; anything else throws. */
    private static Optional<String> target(JsonElement element) {
        JsonPrimitive written = element.getAsJsonPrimitive();
        if (written.isString()) return Optional.of(written.getAsString());
        if (written.isBoolean() && !written.getAsBoolean()) return Optional.empty();
        throw new IllegalArgumentException("not an item id or false");
    }

    /** The entries split into items, tags and what each sale teaches. */
    public ValueOverridesEntity toOverrides() {
        Map<String, Long> items = new LinkedHashMap<>();
        Map<String, Long> tags = new LinkedHashMap<>();
        values.forEach((key, value) -> {
            if (key.startsWith("#")) {
                tags.put(key.substring(1), value);
            } else {
                items.put(key, value);
            }
        });
        return new ValueOverridesEntity(items, tags, learns, builtInValues, rules);
    }
}
