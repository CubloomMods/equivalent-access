package com.equivalentaccess.features.rewards.data.models;

import com.equivalentaccess.features.economy.data.models.RequirementModel;
import com.equivalentaccess.features.economy.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.domain.entities.StatRequirementEntity;
import com.equivalentaccess.features.rewards.domain.entities.RewardEntity;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** One element of {@code rewards}. */
record RewardModel(
        String id,
        List<RequirementEntity> requires,
        Optional<String> knowledge,
        List<String> commands,
        Optional<String> message,
        Optional<String> task) {
    /** Keeps its own copies of what it is given. */
    public RewardModel {
        requires = List.copyOf(requires);
        commands = List.copyOf(commands);
    }

    /** Reads one element of the file; a missing required field throws. */
    static RewardModel fromJson(JsonObject o, Map<String, String> facts) {
        String id = o.get("id").getAsString();
        if (o.has("stat") && !o.has("coins")) {
            throw new IllegalArgumentException(
                    "reward '" + id + "' names a \"stat\" without the \"coins\" threshold");
        }
        List<RequirementEntity> requires = new ArrayList<>();
        if (o.has("coins")) {
            String stat = o.has("stat") ? o.get("stat").getAsString() : "coins";
            requires.add(new StatRequirementEntity(stat, o.get("coins").getAsLong()));
        }
        RequirementModel.fromEntry(id, o, facts).forEach(r -> requires.add(r.toEntity()));
        if (requires.isEmpty()) {
            throw new IllegalArgumentException(
                    "reward '"
                            + id
                            + "' needs \"coins\" (with an optional \"stat\")"
                            + " or a \"requires\" list");
        }
        List<String> commands = new ArrayList<>();
        if (o.has("commands")) {
            o.getAsJsonArray("commands").forEach(c -> commands.add(c.getAsString()));
        }
        return new RewardModel(
                id,
                requires,
                text(o, "knowledge"),
                commands,
                text(o, "message"),
                text(o, "task").map(t -> t.toUpperCase(Locale.ROOT)));
    }

    /** The domain value of what was read. */
    RewardEntity toEntity() {
        return new RewardEntity(id, requires, knowledge, commands, message, task);
    }

    /** A text setting, if present. */
    private static Optional<String> text(JsonObject o, String key) {
        return o.has(key) ? Optional.of(o.get(key).getAsString()) : Optional.empty();
    }
}
