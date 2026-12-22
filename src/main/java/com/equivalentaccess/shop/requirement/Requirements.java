package com.equivalentaccess.shop.requirement;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Reads the conditions of one shop entry. Three forms, all optional:
 *   "unlock":   {"stat": "income", "value": 100}                                   (older form, still supported)
 *   "requires": [ {"stat": "income", "min": 100},
 *                 {"fact": "water", "min": 25, "label": "Water proficiency"},
 *                 {"known": "spells", "count": 2, "of": ["mod:a", "mod:b"], "label": "Elementary Water spells"},
 *                 {"lacks": "spells", "value": "mod:a", "label": "Already learned"} ]
 * `fact` and `known` refer to ids declared in the shop's "facts" object ({"water": "<nbt path of the player's data>"}).
 */
public final class Requirements {
    private Requirements() {}

    public static List<Requirement> parse(String entryId, JsonObject entry, Map<String, String> facts) {
        List<Requirement> out = new ArrayList<>();
        if (entry.has("unlock")) {
            JsonObject unlock = entry.getAsJsonObject("unlock");
            out.add(new Requirement.Stat(unlock.get("stat").getAsString(), unlock.get("value").getAsLong()));
        }
        JsonArray list = entry.has("requires") ? entry.getAsJsonArray("requires") : new JsonArray();
        for (JsonElement element : list) {
            JsonObject r = element.getAsJsonObject();
            if (r.has("stat")) {
                out.add(new Requirement.Stat(r.get("stat").getAsString(), r.get("min").getAsLong()));
            } else if (r.has("fact")) {
                out.add(new Requirement.Minimum(known(entryId, facts, r.get("fact").getAsString()), r.get("min").getAsDouble(),
                        text(r, "label", r.get("fact").getAsString())));
            } else if (r.has("known")) {
                List<String> of = new ArrayList<>();
                for (JsonElement v : r.getAsJsonArray("of")) of.add(v.getAsString());
                out.add(new Requirement.Known(known(entryId, facts, r.get("known").getAsString()), r.get("count").getAsInt(), List.copyOf(of),
                        text(r, "label", "of the required entries")));
            } else if (r.has("lacks")) {
                out.add(new Requirement.Lacks(known(entryId, facts, r.get("lacks").getAsString()), r.get("value").getAsString(),
                        text(r, "label", "Already owned")));
            } else {
                throw new IllegalArgumentException("entry '" + entryId + "': a requirement needs one of stat, fact, known or lacks: " + r);
            }
        }
        return List.copyOf(out);
    }

    /** First unmet requirement's reason, or an empty string when every requirement is met. */
    public static String firstUnmet(List<Requirement> requirements, FactSource facts) {
        for (Requirement requirement : requirements) {
            var reason = requirement.unmet(facts);
            if (reason.isPresent()) return reason.get();
        }
        return "";
    }

    /** True when a "lacks" requirement fails: the player already has what the entry offers. */
    public static boolean isOwned(List<Requirement> requirements, FactSource facts) {
        return requirements.stream().anyMatch(r -> r instanceof Requirement.Lacks && r.unmet(facts).isPresent());
    }

    private static String known(String entryId, Map<String, String> facts, String id) {
        if (!facts.containsKey(id)) throw new IllegalArgumentException("entry '" + entryId + "' uses the undeclared fact '" + id + "'");
        return id;
    }

    private static String text(JsonObject o, String key, String fallback) {
        return o.has(key) ? o.get(key).getAsString() : fallback;
    }
}
