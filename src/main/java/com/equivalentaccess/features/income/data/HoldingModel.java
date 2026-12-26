package com.equivalentaccess.features.income.data;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.domain.Holding;
import com.equivalentaccess.features.income.domain.HoldingTier;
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
        List<HoldingTier> tiers,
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
                        tiersOf(o),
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

    /** The optional {@code tiers} list; a bad entry throws. */
    private static List<HoldingTier> tiersOf(JsonObject holding) {
        List<HoldingTier> tiers = new ArrayList<>();
        if (!holding.has("tiers")) return tiers;
        Set<Integer> counts = new HashSet<>();
        for (JsonElement element : holding.getAsJsonArray("tiers")) {
            HoldingTier tier = tierOf(element.getAsJsonObject());
            if (!counts.add(tier.at())) {
                throw new IllegalArgumentException("two tiers share 'at' " + tier.at());
            }
            tiers.add(tier);
        }
        return tiers;
    }

    /** One tier, which must change something and stay within bounds. */
    private static HoldingTier tierOf(JsonObject o) {
        HoldingTier tier =
                new HoldingTier(
                        o.get("at").getAsInt(),
                        o.has("percent") ? o.get("percent").getAsInt() : 0,
                        o.has("capMinutes")
                                ? Optional.of(o.get("capMinutes").getAsInt())
                                : Optional.empty(),
                        o.has("costGrowth")
                                ? Optional.of(o.get("costGrowth").getAsDouble())
                                : Optional.empty());
        boolean changes =
                tier.percent() > 0
                        || tier.capMinutes().isPresent()
                        || tier.costGrowth().isPresent();
        if (tier.at() < 1
                || tier.percent() < 0
                || tier.capMinutes().orElse(1) < 1
                || tier.costGrowth().orElse(1.0) <= 0
                || !changes) {
            throw new IllegalArgumentException(
                    "a tier needs an 'at' of at least 1 and a 'percent', 'capMinutes' or"
                            + " 'costGrowth' above 0");
        }
        return tier;
    }

    /** The domain value of what was read. */
    Holding toEntity() {
        return new Holding(
                id, name, icon, baseCost, incomePerMinute, costGrowth, tiers, capMinutes, scene);
    }
}
