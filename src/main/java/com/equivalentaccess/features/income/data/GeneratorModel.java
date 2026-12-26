package com.equivalentaccess.features.income.data;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorBonus;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** One generator as {@code generators.json} holds it. */
record GeneratorModel(
        String id,
        String name,
        String icon,
        long baseCost,
        long incomePerMinute,
        double costGrowth,
        List<GeneratorBonus> bonuses,
        Optional<Integer> capMinutes,
        Optional<String> scene) {
    /** Reads one element of the file; a missing required field throws. */
    static GeneratorModel fromJson(JsonObject o) {
        GeneratorModel model =
                new GeneratorModel(
                        o.get("id").getAsString(),
                        o.get("name").getAsString(),
                        o.has("icon") ? o.get("icon").getAsString() : IncomeConstants.DEFAULT_ICON,
                        o.get("baseCost").getAsLong(),
                        o.get("incomePerMinute").getAsLong(),
                        o.has("costGrowth")
                                ? o.get("costGrowth").getAsDouble()
                                : IncomeConstants.DEFAULT_COST_GROWTH,
                        bonusesOf(o),
                        o.has("capMinutes")
                                ? Optional.of(o.get("capMinutes").getAsInt())
                                : Optional.empty(),
                        o.has("scene")
                                ? Optional.of(o.get("scene").getAsString())
                                : Optional.empty());
        if (model.baseCost < 0
                || model.incomePerMinute < 0
                || model.costGrowth <= 0
                || model.capMinutes.orElse(0) < 0) {
            throw new IllegalArgumentException(
                    "'"
                            + model.id
                            + "' needs a cost, income and cap of at least 0 and a growth above 0");
        }
        return model;
    }

    /** The optional {@code bonuses} list; a bad entry throws. */
    private static List<GeneratorBonus> bonusesOf(JsonObject generator) {
        List<GeneratorBonus> bonuses = new ArrayList<>();
        if (!generator.has("bonuses")) return bonuses;
        Set<Integer> counts = new HashSet<>();
        for (JsonElement element : generator.getAsJsonArray("bonuses")) {
            JsonObject o = element.getAsJsonObject();
            GeneratorBonus bonus =
                    new GeneratorBonus(o.get("at").getAsInt(), o.get("times").getAsInt());
            if (bonus.at() < 1 || bonus.times() < 2 || !counts.add(bonus.at())) {
                throw new IllegalArgumentException(
                        "a bonus needs its own 'at' of at least 1 and 'times' of at least 2");
            }
            bonuses.add(bonus);
        }
        return bonuses;
    }

    /** The domain value of what was read. */
    Generator toEntity() {
        return new Generator(
                id, name, icon, baseCost, incomePerMinute, costGrowth, bonuses, capMinutes, scene);
    }
}
