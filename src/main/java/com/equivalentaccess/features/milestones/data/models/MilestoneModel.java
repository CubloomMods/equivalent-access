package com.equivalentaccess.features.milestones.data.models;

import com.equivalentaccess.features.economy.condition.data.models.RequirementModel;
import com.equivalentaccess.features.economy.condition.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.condition.domain.entities.StatRequirementEntity;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneEntity;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** One element of {@code milestones}. */
record MilestoneModel(
        String id,
        List<RequirementEntity> requires,
        Optional<String> knowledge,
        List<String> commands,
        Optional<String> message,
        Optional<String> task) {
    /** Keeps its own copies of what it is given. */
    public MilestoneModel {
        requires = List.copyOf(requires);
        commands = List.copyOf(commands);
    }

    /** Reads one element of the file; a missing required field throws. */
    static MilestoneModel fromJson(JsonObject o, Map<String, String> facts) {
        String id = o.get("id").getAsString();
        if (o.has("stat") && !o.has("coins")) {
            throw new IllegalArgumentException(
                    "milestone '" + id + "' names a \"stat\" without the \"coins\" threshold");
        }
        List<RequirementEntity> requires = new ArrayList<>();
        if (o.has("coins")) {
            String stat = o.has("stat") ? o.get("stat").getAsString() : "coins";
            requires.add(new StatRequirementEntity(stat, o.get("coins").getAsLong()));
        }
        RequirementModel.fromEntry(id, o, facts).forEach(r -> requires.add(r.toEntity()));
        if (requires.isEmpty()) {
            throw new IllegalArgumentException(
                    "milestone '"
                            + id
                            + "' needs \"coins\" (with an optional \"stat\")"
                            + " or a \"requires\" list");
        }
        List<String> commands = new ArrayList<>();
        if (o.has("commands")) {
            o.getAsJsonArray("commands").forEach(c -> commands.add(c.getAsString()));
        }
        return new MilestoneModel(
                id,
                requires,
                text(o, "knowledge"),
                commands,
                text(o, "message"),
                text(o, "task").map(t -> t.toUpperCase(Locale.ROOT)));
    }

    /** The domain value of what was read. */
    MilestoneEntity toEntity() {
        return new MilestoneEntity(id, requires, knowledge, commands, message, task);
    }

    /** A text setting, if present. */
    private static Optional<String> text(JsonObject o, String key) {
        return o.has(key) ? Optional.of(o.get(key).getAsString()) : Optional.empty();
    }
}
