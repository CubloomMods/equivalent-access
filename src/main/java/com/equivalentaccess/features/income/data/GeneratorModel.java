package com.equivalentaccess.features.income.data;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.domain.Generator;
import com.google.gson.JsonObject;

/** One generator as {@code generators.json} holds it. */
record GeneratorModel(
        String id,
        String name,
        String icon,
        long baseCost,
        long incomePerMinute,
        double costGrowth) {
    static GeneratorModel fromJson(JsonObject o) {
        return new GeneratorModel(
                o.get("id").getAsString(),
                o.get("name").getAsString(),
                o.has("icon") ? o.get("icon").getAsString() : IncomeConstants.DEFAULT_ICON,
                o.get("baseCost").getAsLong(),
                o.get("incomePerMinute").getAsLong(),
                o.has("costGrowth")
                        ? o.get("costGrowth").getAsDouble()
                        : IncomeConstants.DEFAULT_COST_GROWTH);
    }

    Generator toEntity() {
        return new Generator(id, name, icon, baseCost, incomePerMinute, costGrowth);
    }
}
