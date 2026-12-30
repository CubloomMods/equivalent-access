package com.equivalentaccess.features.bestiary.data.models;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.entities.BestiaryRulesEntity;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureOverrideEntity;
import com.equivalentaccess.features.bestiary.domain.entities.MilestoneEntity;
import com.equivalentaccess.shared.config.models.ReportingModel;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * {@code bestiary/settings.json}. A wrong setting keeps its default and is listed in the problems.
 */
public record RulesModel(BestiaryRulesEntity rules, List<String> problems)
        implements ReportingModel {
    /** Keeps its own copy of the problems. */
    public RulesModel {
        problems = List.copyOf(problems);
    }

    /** Reads the file, filling in what it leaves out. */
    public static RulesModel fromJson(JsonObject root) {
        List<String> problems = new ArrayList<>();
        BestiaryRulesEntity d = BestiaryRulesEntity.DEFAULT;
        Map<String, CreatureOverrideEntity> mods = new HashMap<>();
        if (root.has("mods")) {
            for (Map.Entry<String, JsonElement> mod :
                    read(root, "mods", e -> e.getAsJsonObject(), new JsonObject(), problems)
                            .entrySet()) {
                if (!mod.getValue().isJsonObject()) {
                    problems.add("mods." + mod.getKey() + " is not an object");
                    continue;
                }
                OverrideModel model = OverrideModel.fromJson(mod.getValue().getAsJsonObject());
                model.problems().forEach(p -> problems.add("mods." + mod.getKey() + ": " + p));
                mods.put(mod.getKey(), model.override());
            }
        }
        BestiaryRulesEntity rules =
                new BestiaryRulesEntity(
                        read(root, "enabled", RulesModel::flag, d.enabled(), problems),
                        read(root, "sigils", RulesModel::flag, d.sigils(), problems),
                        (int) whole(root, "killsToUnlock", 1, d.killsToUnlock(), problems),
                        (int) whole(root, "bossKillsToUnlock", 1, d.bossKillsToUnlock(), problems),
                        (int) whole(root, "profitPercent", -99, d.profitPercent(), problems),
                        read(
                                root,
                                "countedChance",
                                RulesModel::chance,
                                d.countedChance(),
                                problems),
                        whole(root, "emptyPrice", 1, d.emptyPrice(), problems),
                        whole(root, "moddedBossMinimum", 0, d.moddedBossMinimum(), problems),
                        read(
                                root,
                                "loot",
                                e ->
                                        Optional.of(
                                                Enums.LootMode.valueOf(
                                                        e.getAsString().toUpperCase(Locale.ROOT))),
                                d.loot(),
                                problems),
                        read(root, "notices", RulesModel::flag, d.notices(), problems),
                        read(
                                root,
                                "unseenDrops",
                                e ->
                                        Enums.UnseenDrops.valueOf(
                                                e.getAsString().toUpperCase(Locale.ROOT)),
                                d.unseenDrops(),
                                problems),
                        milestones(root, "milestones", d.milestones(), problems),
                        milestones(root, "bossMilestones", d.bossMilestones(), problems),
                        mods);
        List<String> known =
                List.of(
                        "enabled",
                        "sigils",
                        "killsToUnlock",
                        "bossKillsToUnlock",
                        "profitPercent",
                        "countedChance",
                        "emptyPrice",
                        "moddedBossMinimum",
                        "loot",
                        "notices",
                        "unseenDrops",
                        "milestones",
                        "bossMilestones",
                        "mods");
        for (String key : root.keySet()) {
            if (!known.contains(key)) problems.add("unknown setting '" + key + "'");
        }
        return new RulesModel(rules, problems);
    }

    /** Reads a milestone list, or keeps the given one. */
    private static List<MilestoneEntity> milestones(
            JsonObject root, String key, List<MilestoneEntity> otherwise, List<String> problems) {
        return read(root, key, e -> MilestoneModel.fromJson(e, key, problems), otherwise, problems);
    }

    /** Reads true or false; anything else is refused. */
    private static boolean flag(JsonElement element) {
        if (!element.getAsJsonPrimitive().isBoolean()) throw new IllegalArgumentException();
        return element.getAsBoolean();
    }

    /** Reads a chance from 0 to 1; anything else is refused. */
    private static double chance(JsonElement element) {
        double chance = element.getAsDouble();
        if (!(chance >= 0 && chance <= 1)) throw new IllegalArgumentException();
        return chance;
    }

    /** Reads a whole number no smaller than the least allowed, or keeps the default. */
    private static long whole(
            JsonObject root, String key, long least, long otherwise, List<String> problems) {
        return read(
                root,
                key,
                e -> {
                    long v = e.getAsBigDecimal().longValueExact();
                    if (v < least || v > Integer.MAX_VALUE) throw new IllegalArgumentException(key);
                    return v;
                },
                otherwise,
                problems);
    }

    /** Reads one setting; a wrong value is noted and the default kept. */
    private static <T> T read(
            JsonObject root,
            String key,
            Function<JsonElement, T> parse,
            T otherwise,
            List<String> problems) {
        if (!root.has(key)) return otherwise;
        try {
            return parse.apply(root.get(key));
        } catch (RuntimeException ex) {
            problems.add("wrong value for '" + key + "': " + root.get(key));
            return otherwise;
        }
    }
}
