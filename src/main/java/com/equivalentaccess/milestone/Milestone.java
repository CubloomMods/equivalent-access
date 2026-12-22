package com.equivalentaccess.milestone;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * One threshold on a player statistic ({@code stat}: emc = EMC held, income = EMC per minute, generators = generators owned,
 * earned = lifetime income). When a player first reaches {@code emc} (the threshold value), they learn
 * {@code knowledgeSet} (optional), the {@code commands} run as the server with %player% replaced, and {@code message} is shown.
 */
public record Milestone(String id, String stat, long emc, String knowledgeSet, List<String> commands, String message) {
    public static final String SAMPLE = """
            {
              "milestones": []
            }
            """;

    public static List<Milestone> parseAll(JsonObject root) {
        List<Milestone> out = new ArrayList<>();
        JsonArray arr = root.has("milestones") ? root.getAsJsonArray("milestones") : new JsonArray();
        for (JsonElement el : arr) {
            JsonObject o = el.getAsJsonObject();
            List<String> cmds = new ArrayList<>();
            if (o.has("commands")) o.getAsJsonArray("commands").forEach(c -> cmds.add(c.getAsString()));
            out.add(new Milestone(
                    o.get("id").getAsString(),
                    o.has("stat") ? o.get("stat").getAsString() : "emc",
                    o.get("emc").getAsLong(),
                    o.has("knowledge") ? o.get("knowledge").getAsString() : null,
                    cmds,
                    o.has("message") ? o.get("message").getAsString() : null));
        }
        return out;
    }
}
