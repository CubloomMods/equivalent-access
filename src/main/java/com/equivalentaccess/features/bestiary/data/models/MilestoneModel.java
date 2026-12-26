package com.equivalentaccess.features.bestiary.data.models;

import com.equivalentaccess.features.bestiary.domain.entities.MilestoneEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** A list of milestones in a config file. A wrong entry is left out and listed as a problem. */
final class MilestoneModel {
    /** The settings a milestone may have; others are reported. */
    private static final Set<String> KNOWN =
            Set.of("kills", "name", "discount", "coins", "commands", "sound");

    /** Holds functions only: never made. */
    private MilestoneModel() {}

    /**
     * The entries that can be used.
     *
     * @param problems gets a line for each entry that cannot, and for each unknown setting
     * @throws IllegalStateException when the element is not a list
     */
    static List<MilestoneEntity> fromJson(JsonElement list, String name, List<String> problems) {
        List<MilestoneEntity> milestones = new ArrayList<>();
        int number = 0;
        for (JsonElement element : list.getAsJsonArray()) {
            String where = name + " entry " + ++number;
            try {
                JsonObject entry = element.getAsJsonObject();
                for (String key : entry.keySet()) {
                    if (!KNOWN.contains(key)) {
                        problems.add(where + ": unknown setting '" + key + "'");
                    }
                }
                // the page and the notice call it by its name, and its reward is remembered by it
                if (!entry.has("name") || entry.get("name").getAsString().isBlank()) {
                    problems.add(where + " needs a name: " + element);
                    continue;
                }
                MilestoneEntity read = entry(entry);
                if (milestones.stream().anyMatch(other -> same(other, read))) {
                    problems.add(where + " repeats another's kills or name: " + element);
                    continue;
                }
                milestones.add(read);
            } catch (RuntimeException ex) {
                problems.add(where + " cannot be used: " + element);
            }
        }
        // nothing usable is a mistake, not a wish for no milestones: keep what applied before
        if (number > 0 && milestones.isEmpty()) {
            throw new IllegalArgumentException(name + " has no usable entry");
        }
        return milestones;
    }

    /** Whether two milestones clash by kills or by name. */
    private static boolean same(MilestoneEntity one, MilestoneEntity other) {
        return one.kills() == other.kills() || one.name().equals(other.name());
    }

    /** Reads one milestone, throwing on a number out of range. */
    private static MilestoneEntity entry(JsonObject entry) {
        int kills = entry.get("kills").getAsBigDecimal().intValueExact();
        int discount =
                entry.has("discount") ? entry.get("discount").getAsBigDecimal().intValueExact() : 0;
        long coins = entry.has("coins") ? entry.get("coins").getAsBigDecimal().longValueExact() : 0;
        if (kills < 1 || discount < 0 || discount > 99 || coins < 0) {
            throw new IllegalArgumentException(entry.toString());
        }
        List<String> commands = new ArrayList<>();
        if (entry.has("commands")) {
            entry.getAsJsonArray("commands").forEach(c -> commands.add(c.getAsString()));
        }
        return new MilestoneEntity(
                kills,
                entry.get("name").getAsString(),
                discount,
                coins,
                commands,
                Optional.ofNullable(entry.get("sound")).map(JsonElement::getAsString));
    }
}
