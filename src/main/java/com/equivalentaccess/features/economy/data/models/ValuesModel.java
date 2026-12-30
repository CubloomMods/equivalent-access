package com.equivalentaccess.features.economy.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.data.parsers.ValueRuleParser;
import com.equivalentaccess.features.economy.domain.entities.LearnsEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueEntryEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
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
 * {@code economy/values.json}: an object {@code values} of item id, or {@code #} and a tag id, to a
 * whole value; an item id may instead have an object of value, lesson and rules.
 *
 * @param entries by item id, or {@code #} and a tag id
 * @param written the entries as they are written, all layers merged, which a change needs
 */
public record ValuesModel(
        Map<String, ValueEntryEntity> entries,
        boolean builtInValues,
        List<String> problems,
        JsonObject written)
        implements ReportingModel {
    /** The words an entry has besides those of a rule. */
    private static final Set<String> ENTRY_WORDS = Set.of("value", "learns", "rules");

    /** Keeps its own copies. */
    public ValuesModel {
        entries = Map.copyOf(entries);
        problems = List.copyOf(problems);
    }

    /** Reads the file; an entry of no known form is logged and left out. */
    public static ValuesModel fromJson(JsonObject root) {
        Map<String, ValueEntryEntity> entries = new LinkedHashMap<>();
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
                entries.put(key, entry(key, entry.getValue()));
            } catch (RuntimeException ex) {
                problems.add("left out the value of '" + key + "': " + ex.getMessage());
                Constants.Mod.LOG.warn("Left out the value of '{}': {}", key, ex.getMessage());
            }
        }
        return new ValuesModel(entries, builtIn, problems, listed);
    }

    /** Reads one entry, a number or an object; a bad one throws. */
    private static ValueEntryEntity entry(String key, JsonElement written) {
        if (!written.isJsonObject()) {
            return new ValueEntryEntity(Optional.of(whole(written)), Optional.empty(), List.of());
        }
        JsonObject entry = written.getAsJsonObject();
        if (entry.size() == 0
                || !entry.keySet().stream()
                        .allMatch(w -> ENTRY_WORDS.contains(w) || ValueRuleParser.WORDS.contains(w))
                // a tag only prices: what a sale teaches is said item by item
                || (key.startsWith("#") && entry.has("learns"))) {
            throw new IllegalArgumentException("not a value entry");
        }
        return new ValueEntryEntity(
                Optional.ofNullable(entry.get("value")).map(ValuesModel::whole),
                Optional.ofNullable(entry.get("learns")).map(ValuesModel::learns),
                ValueRuleParser.parse(entry));
    }

    /** A whole number of 0 or more; anything else throws. */
    private static long whole(JsonElement value) {
        long amount = value.getAsBigDecimal().longValueExact();
        if (amount < 0) throw new ArithmeticException("below 0");
        return amount;
    }

    /** An item id, or nothing for {@code false}; anything else throws. */
    private static LearnsEntity learns(JsonElement element) {
        JsonPrimitive written = element.getAsJsonPrimitive();
        if (written.isString()) return new LearnsEntity(Optional.of(written.getAsString()));
        if (written.isBoolean() && !written.getAsBoolean()) {
            return new LearnsEntity(Optional.empty());
        }
        throw new IllegalArgumentException("not an item id or false");
    }

    /** The entries split into items and tags. */
    public ValueOverridesEntity toOverrides() {
        Map<String, ValueEntryEntity> items = new LinkedHashMap<>();
        Map<String, ValueEntryEntity> tags = new LinkedHashMap<>();
        entries.forEach((key, entry) -> {
            if (key.startsWith("#")) {
                tags.put(key.substring(1), entry);
            } else {
                items.put(key, entry);
            }
        });
        return new ValueOverridesEntity(items, tags, builtInValues);
    }
}
