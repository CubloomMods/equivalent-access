package com.equivalentaccess.features.milestone.domain;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The contents of milestones.json: the "facts" every milestone may read (names for places in the
 * player's saved data, as in shop files) and the milestones themselves.
 */
public record MilestoneSet(Map<String, String> facts, List<Milestone> milestones) {
    public static final String SAMPLE =
            """
            {
              "facts": {},
              "milestones": []
            }
            """;

    public static MilestoneSet parse(JsonObject root) {
        Map<String, String> facts = new LinkedHashMap<>();
        if (root.has("facts"))
            root.getAsJsonObject("facts")
                    .entrySet()
                    .forEach(f -> facts.put(f.getKey(), f.getValue().getAsString()));
        List<Milestone> out = new ArrayList<>();
        if (root.has("milestones")) {
            for (JsonElement el : root.getAsJsonArray("milestones"))
                out.add(Milestone.parse(el.getAsJsonObject(), facts));
        }
        return new MilestoneSet(Map.copyOf(facts), List.copyOf(out));
    }

    /**
     * The milestones that complete the quest task with this code (several when one goal can be
     * reached in different ways).
     */
    public List<Milestone> forTask(String taskCode) {
        return milestones.stream().filter(m -> taskCode.equalsIgnoreCase(m.task())).toList();
    }

    /**
     * The milestones a player has not reached yet, limited to the kinds this pass checks:
     * statistics are cheap and checked often, the ones that read saved data less often.
     */
    public List<Milestone> pending(Set<String> reached, boolean statistics, boolean savedData) {
        List<Milestone> out = new ArrayList<>();
        for (Milestone m : milestones) {
            if (reached.contains(m.id())) continue;
            if (m.readsPlayerData() ? savedData : statistics) out.add(m);
        }
        return out;
    }
}
