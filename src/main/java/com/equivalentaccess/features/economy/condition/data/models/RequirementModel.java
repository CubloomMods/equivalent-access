package com.equivalentaccess.features.economy.condition.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.condition.domain.entities.BelowRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.KnownRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.LacksRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.MinimumRequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.StatRequirementEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Reads conditions as shop and milestone files write them. All forms are optional:
 *
 * <pre>{@code
 * "unlock":   {"stat": "income", "value": 100}            (older form, still supported)
 * "requires": [ {"stat": "income", "min": 100},
 *               {"fact": "water", "min": 25, "label": "Water proficiency", "short": "Water"},
 *               {"known": "spells", "count": 2, "of": ["mod:a"], "label": "...", "short": "..."},
 *               {"lacks": "spells", "value": "mod:a", "label": "Already learned"} ]
 * }</pre>
 *
 * {@code fact}, {@code known} and {@code lacks} name entries of the file's {@code facts} object.
 *
 * @param entity the condition the JSON describes
 */
public record RequirementModel(RequirementEntity entity) {
    /** The conditions of one entry: its {@code unlock} and then its {@code requires}. */
    public static List<RequirementModel> fromEntry(
            String entryId, JsonObject entry, Map<String, String> facts) {
        List<RequirementModel> out = new ArrayList<>();
        if (entry.has("unlock")) {
            JsonObject unlock = entry.getAsJsonObject("unlock");
            out.add(
                    new RequirementModel(
                            new StatRequirementEntity(
                                    unlock.get("stat").getAsString(),
                                    unlock.get("value").getAsLong())));
        }
        JsonArray requires =
                entry.has("requires") ? entry.getAsJsonArray("requires") : new JsonArray();
        out.addAll(fromList(entryId, requires, facts));
        return List.copyOf(out);
    }

    /**
     * A list as written in {@code requires} or {@code verify}.
     *
     * @throws IllegalArgumentException when a condition has no known form or names an undeclared
     *     fact
     */
    public static List<RequirementModel> fromList(
            String entryId, JsonArray list, Map<String, String> facts) {
        List<RequirementModel> out = new ArrayList<>();
        for (JsonElement element : list) {
            out.add(new RequirementModel(parse(entryId, element.getAsJsonObject(), facts)));
        }
        return List.copyOf(out);
    }

    /** The condition itself. */
    public RequirementEntity toEntity() {
        return entity;
    }

    /** Reads one requirement of the kind its settings name. */
    private static RequirementEntity parse(
            String entryId, JsonObject r, Map<String, String> facts) {
        if (r.has("stat")) {
            return new StatRequirementEntity(r.get("stat").getAsString(), r.get("min").getAsLong());
        }
        if (r.has("fact")) {
            String fact = declared(entryId, facts, r.get("fact").getAsString());
            String label = text(r, "label", fact);
            String brief = text(r, "short", firstWords(label));
            return r.has("below")
                    ? new BelowRequirementEntity(fact, r.get("below").getAsDouble(), label, brief)
                    : new MinimumRequirementEntity(fact, r.get("min").getAsDouble(), label, brief);
        }
        if (r.has("known")) {
            List<String> of = new ArrayList<>();
            for (JsonElement value : r.getAsJsonArray("of")) of.add(value.getAsString());
            int count = r.get("count").getAsInt();
            return new KnownRequirementEntity(
                    declared(entryId, facts, r.get("known").getAsString()),
                    count,
                    of,
                    text(r, "label", "of the required entries"),
                    text(r, "short", "Know " + Math.min(count, of.size())));
        }
        if (r.has("lacks")) {
            return new LacksRequirementEntity(
                    declared(entryId, facts, r.get("lacks").getAsString()),
                    r.get("value").getAsString(),
                    text(r, "label", "Already owned"));
        }
        throw new IllegalArgumentException(
                "entry '"
                        + entryId
                        + "': a requirement needs one of stat, fact, known or lacks: "
                        + r);
    }

    /** The default brief name: the first words of a label. */
    static String firstWords(String text) {
        String[] words = text.trim().split("\\s+", -1);
        int end = Math.min(Constants.Condition.BRIEF_WORDS, words.length);
        return String.join(" ", Arrays.copyOfRange(words, 0, end));
    }

    /** The fact id, refused when the file does not declare it. */
    private static String declared(String entryId, Map<String, String> facts, String id) {
        if (!facts.containsKey(id)) {
            throw new IllegalArgumentException(
                    "entry '" + entryId + "' uses the undeclared fact '" + id + "'");
        }
        return id;
    }

    /** A text setting, or the fallback. */
    private static String text(JsonObject o, String key, String fallback) {
        return o.has(key) ? o.get(key).getAsString() : fallback;
    }
}
