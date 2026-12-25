package com.equivalentaccess.features.milestone.domain;

import com.equivalentaccess.features.condition.domain.FactSource;
import com.equivalentaccess.features.condition.domain.Requirement;
import com.equivalentaccess.features.condition.domain.Requirements;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Something a player achieves once. It is reached when every condition holds: the older "stat" +
 * "emc" pair (a statistic: emc = EMC held, income = EMC per minute, generators = generators owned,
 * earned = lifetime income, at least the "emc" value) and/or a "requires" list of the same
 * conditions shops use, which may read the player's saved data through the file's "facts". Then
 * they learn {@code knowledgeSet} (optional), the {@code commands} run as the server with %player%
 * replaced, and {@code message} is shown. {@code task} (optional) is the code of the quest task (a
 * custom FTB Quests task) this milestone completes: that task shows the player's progress towards
 * the first condition.
 */
public record Milestone(
        String id,
        List<Requirement> requires,
        String knowledgeSet,
        List<String> commands,
        String message,
        String task) {
    /**
     * True when a condition reads the player's saved data (and so needs a snapshot), not only one
     * of our statistics.
     */
    public boolean readsPlayerData() {
        return requires.stream().anyMatch(r -> !(r instanceof Requirement.Stat));
    }

    public Progress progress(FactSource facts) {
        return Progress.of(requires, facts);
    }

    public boolean reachedBy(FactSource facts) {
        return Requirements.firstUnmet(requires, facts).isEmpty();
    }

    static Milestone parse(JsonObject o, Map<String, String> facts) {
        String id = o.get("id").getAsString();
        if (o.has("stat") && !o.has("emc")) {
            throw new IllegalArgumentException(
                    "milestone '" + id + "' names a \"stat\" without the \"emc\" threshold");
        }
        List<Requirement> requires = new ArrayList<>();
        if (o.has("emc")) {
            requires.add(
                    new Requirement.Stat(
                            o.has("stat") ? o.get("stat").getAsString() : "emc",
                            o.get("emc").getAsLong()));
        }
        requires.addAll(Requirements.parse(id, o, facts));
        if (requires.isEmpty()) {
            throw new IllegalArgumentException(
                    "milestone '"
                            + id
                            + "' needs \"emc\" (with an optional \"stat\") or a \"requires\" list");
        }
        List<String> cmds = new ArrayList<>();
        if (o.has("commands")) o.getAsJsonArray("commands").forEach(c -> cmds.add(c.getAsString()));
        return new Milestone(
                id,
                List.copyOf(requires),
                o.has("knowledge") ? o.get("knowledge").getAsString() : null,
                List.copyOf(cmds),
                o.has("message") ? o.get("message").getAsString() : null,
                o.has("task")
                        ? o.get("task").getAsString().toUpperCase(java.util.Locale.ROOT)
                        : null);
    }
}
