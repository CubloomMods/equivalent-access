package com.equivalentaccess.features.bestiary.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.data.parsers.SettingParser;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureOverrideEntity;
import com.equivalentaccess.features.bestiary.domain.entities.MilestoneEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * A creature file, or one mod's rules in {@code bestiary/settings.json}. A setting that is unknown
 * or has a wrong value is left out and listed in {@link #problems()}; the rest still count.
 */
public record OverrideModel(CreatureOverrideEntity override, List<String> problems) {
    /** Keeps its own copy of the problems. */
    public OverrideModel {
        problems = List.copyOf(problems);
    }

    /** Reads every setting the object holds. */
    public static OverrideModel fromJson(JsonObject root) {
        SettingParser in = new SettingParser(root);
        Optional<Boolean> shown = in.flag("shown");
        Optional<Boolean> sigil = in.flag("sigil");
        Optional<Long> price = in.number("price", v -> v >= 1 && whole(v)).map(Double::longValue);
        Optional<Integer> pricePercent =
                in.number(
                                "pricePercent",
                                v ->
                                        v >= 1
                                                && v <= Constants.Bestiary.MOST_PRICE_PERCENT
                                                && whole(v))
                        .map(Double::intValue);
        if (price.isPresent() && pricePercent.isPresent()) {
            in.problems.add("price and pricePercent are both set; price is used");
        }
        Optional<Integer> kills =
                in.number("kills", v -> v >= 1 && v <= Integer.MAX_VALUE && whole(v))
                        .map(Double::intValue);
        Optional<Boolean> boss = in.flag("boss");
        Optional<Enums.LootMode> loot =
                in.value(
                        "loot",
                        e -> Enums.LootMode.valueOf(e.getAsString().toUpperCase(Locale.ROOT)));
        Optional<Double> scale = in.number("portraitScale", v -> v > 0 && v <= 10);
        Optional<Integer> profit =
                in.number("profitPercent", v -> v > -100 && v <= 10_000 && whole(v))
                        .map(Double::intValue);
        Optional<Double> counted = in.number("countedChance", v -> v >= 0 && v <= 1);
        Map<String, Double> keep = in.value("keep", OverrideModel::chances).orElse(Map.of());
        Optional<List<String>> codeDrops = in.value("codeDrops", OverrideModel::ids);
        Optional<String> trophy = in.value("trophy", JsonElement::getAsString);
        Optional<List<MilestoneEntity>> milestones =
                in.value("milestones", e -> MilestoneModel.fromJson(e, "milestones", in.problems));
        in.reportUnknown();
        return new OverrideModel(
                new CreatureOverrideEntity(
                        shown,
                        sigil,
                        price,
                        pricePercent,
                        kills,
                        boss,
                        loot,
                        scale,
                        profit,
                        counted,
                        keep,
                        codeDrops,
                        trophy,
                        milestones),
                in.problems);
    }

    /** Whether the number has no fraction. */
    private static boolean whole(double value) {
        return value == Math.rint(value);
    }

    /** Reads keep chances by item id, each from 0 to 1. */
    private static Map<String, Double> chances(JsonElement element) {
        Map<String, Double> chances = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            double chance = entry.getValue().getAsDouble();
            if (!(chance >= 0 && chance <= 1)) throw new IllegalArgumentException(entry.getKey());
            chances.put(entry.getKey(), chance);
        }
        return chances;
    }

    /** Reads a list of item ids. */
    private static List<String> ids(JsonElement element) {
        List<String> ids = new ArrayList<>();
        element.getAsJsonArray().forEach(e -> ids.add(e.getAsString()));
        return ids;
    }
}
