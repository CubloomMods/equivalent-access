package com.equivalentaccess.features.income.data;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.domain.Holding;
import com.equivalentaccess.features.income.domain.HoldingBonus;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** One holding as {@code estate.json} holds it. */
record HoldingModel(
        String id,
        String name,
        String icon,
        long baseCost,
        long incomePerMinute,
        double costGrowth,
        List<HoldingBonus> bonuses,
        Optional<Integer> capMinutes,
        Optional<String> scene) {
    /** Reads one element of the file; a missing required field throws. */
    static HoldingModel fromJson(JsonObject o) {
        HoldingModel model =
                new HoldingModel(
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
    private static List<HoldingBonus> bonusesOf(JsonObject holding) {
        List<HoldingBonus> bonuses = new ArrayList<>();
        if (!holding.has("bonuses")) return bonuses;
        Set<Integer> counts = new HashSet<>();
        for (JsonElement element : holding.getAsJsonArray("bonuses")) {
            JsonObject o = element.getAsJsonObject();
            HoldingBonus bonus =
                    new HoldingBonus(o.get("at").getAsInt(), o.get("times").getAsInt());
            if (bonus.at() < 1 || bonus.times() < 2 || !counts.add(bonus.at())) {
                throw new IllegalArgumentException(
                        "a bonus needs its own 'at' of at least 1 and 'times' of at least 2");
            }
            bonuses.add(bonus);
        }
        return bonuses;
    }

    /** The domain value of what was read. */
    Holding toEntity() {
        return new Holding(
                id, name, icon, baseCost, incomePerMinute, costGrowth, bonuses, capMinutes, scene);
    }
}
