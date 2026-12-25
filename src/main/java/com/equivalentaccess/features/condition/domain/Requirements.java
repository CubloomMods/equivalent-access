package com.equivalentaccess.features.condition.domain;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Reads the conditions of one shop entry. Three forms, all optional: "unlock": {"stat": "income",
 * "value": 100} (older form, still supported) "requires": [ {"stat": "income", "min": 100},
 * {"fact": "water", "min": 25, "label": "Water proficiency", "short": "Water"}, {"known": "spells",
 * "count": 2, "of": ["mod:a", "mod:b"], "label": "Elementary Water spells", "short": "Know 2
 * Elem."}, {"lacks": "spells", "value": "mod:a", "label": "Already learned"} ] `fact` and `known`
 * refer to ids declared in the shop's "facts" object ({"water": "<nbt path of the player's
 * data>"}).
 */
public final class Requirements {
    private static final int BRIEF_WORDS = 1;

    private Requirements() {}

    public static List<Requirement> parse(
            String entryId, JsonObject entry, Map<String, String> facts) {
        List<Requirement> out = new ArrayList<>();
        if (entry.has("unlock")) {
            JsonObject unlock = entry.getAsJsonObject("unlock");
            out.add(
                    new Requirement.Stat(
                            unlock.get("stat").getAsString(), unlock.get("value").getAsLong()));
        }
        out.addAll(
                parseList(
                        entryId,
                        entry.has("requires") ? entry.getAsJsonArray("requires") : new JsonArray(),
                        facts));
        return List.copyOf(out);
    }

    /**
     * A list of conditions as written in "requires" (or "verify"): every element is one condition.
     */
    public static List<Requirement> parseList(
            String entryId, JsonArray list, Map<String, String> facts) {
        List<Requirement> out = new ArrayList<>();
        for (JsonElement element : list) {
            JsonObject r = element.getAsJsonObject();
            if (r.has("stat")) {
                out.add(
                        new Requirement.Stat(
                                r.get("stat").getAsString(), r.get("min").getAsLong()));
            } else if (r.has("fact") && r.has("below")) {
                String label = text(r, "label", r.get("fact").getAsString());
                out.add(
                        new Requirement.Below(
                                known(entryId, facts, r.get("fact").getAsString()),
                                r.get("below").getAsDouble(),
                                label,
                                text(r, "short", firstWords(label))));
            } else if (r.has("fact")) {
                String label = text(r, "label", r.get("fact").getAsString());
                out.add(
                        new Requirement.Minimum(
                                known(entryId, facts, r.get("fact").getAsString()),
                                r.get("min").getAsDouble(),
                                label,
                                text(r, "short", firstWords(label))));
            } else if (r.has("known")) {
                List<String> of = new ArrayList<>();
                for (JsonElement v : r.getAsJsonArray("of")) of.add(v.getAsString());
                int count = r.get("count").getAsInt();
                out.add(
                        new Requirement.Known(
                                known(entryId, facts, r.get("known").getAsString()),
                                count,
                                List.copyOf(of),
                                text(r, "label", "of the required entries"),
                                text(r, "short", "Know " + Math.min(count, of.size()))));
            } else if (r.has("lacks")) {
                out.add(
                        new Requirement.Lacks(
                                known(entryId, facts, r.get("lacks").getAsString()),
                                r.get("value").getAsString(),
                                text(r, "label", "Already owned")));
            } else {
                throw new IllegalArgumentException(
                        "entry '"
                                + entryId
                                + "': a requirement needs one of stat, fact, known or lacks: "
                                + r);
            }
        }
        return List.copyOf(out);
    }

    /** First unmet requirement's full reason, or an empty string when every requirement is met. */
    public static String firstUnmet(List<Requirement> requirements, FactSource facts) {
        return first(requirements, facts).map(Requirement.Unmet::full).orElse("");
    }

    /** The same reason in its brief form, for narrow places. */
    public static String firstUnmetBrief(List<Requirement> requirements, FactSource facts) {
        return first(requirements, facts).map(Requirement.Unmet::brief).orElse("");
    }

    private static java.util.Optional<Requirement.Unmet> first(
            List<Requirement> requirements, FactSource facts) {
        for (Requirement requirement : requirements) {
            var reason = requirement.unmet(facts);
            if (reason.isPresent()) return reason;
        }
        return java.util.Optional.empty();
    }

    static String firstWords(String text) {
        String[] words = text.trim().split("\\s+");
        return String.join(
                " ", java.util.Arrays.copyOfRange(words, 0, Math.min(BRIEF_WORDS, words.length)));
    }

    /** True when a "lacks" requirement fails: the player already has what the entry offers. */
    public static boolean isOwned(List<Requirement> requirements, FactSource facts) {
        return requirements.stream()
                .anyMatch(r -> r instanceof Requirement.Lacks && r.unmet(facts).isPresent());
    }

    private static String known(String entryId, Map<String, String> facts, String id) {
        if (!facts.containsKey(id))
            throw new IllegalArgumentException(
                    "entry '" + entryId + "' uses the undeclared fact '" + id + "'");
        return id;
    }

    private static String text(JsonObject o, String key, String fallback) {
        return o.has(key) ? o.get(key).getAsString() : fallback;
    }
}
