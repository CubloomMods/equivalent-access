package com.equivalentaccess.features.chronicle.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryTierEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** One story as {@code chronicle/stories.json} holds it. */
record StoryModel(
        String id,
        String name,
        String icon,
        long baseCost,
        long incomePerMinute,
        double costGrowth,
        List<StoryTierEntity> tiers,
        Optional<Integer> capMinutes,
        Optional<String> scene,
        Optional<Integer> maxOwned) {
    /** Reads one element of the file; a missing required field throws. */
    static StoryModel fromJson(JsonObject o) {
        StoryModel model =
                new StoryModel(
                        o.get("id").getAsString(),
                        o.get("name").getAsString(),
                        o.has("icon") ? o.get("icon").getAsString() : Constants.Income.DEFAULT_ICON,
                        o.get("baseCost").getAsLong(),
                        o.get("incomePerMinute").getAsLong(),
                        o.has("costGrowth")
                                ? o.get("costGrowth").getAsDouble()
                                : Constants.Income.DEFAULT_COST_GROWTH,
                        tiersOf(o),
                        o.has("capMinutes")
                                ? Optional.of(o.get("capMinutes").getAsInt())
                                : Optional.empty(),
                        o.has("scene")
                                ? Optional.of(o.get("scene").getAsString())
                                : Optional.empty(),
                        o.has("maxOwned")
                                ? Optional.of(o.get("maxOwned").getAsInt())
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
        if (model.maxOwned.orElse(1) < 1) {
            throw new IllegalArgumentException(
                    "'" + model.id + "' needs a 'maxOwned' of at least 1");
        }
        return model;
    }

    /** The optional {@code tiers} list; a bad entry throws. */
    private static List<StoryTierEntity> tiersOf(JsonObject story) {
        List<StoryTierEntity> tiers = new ArrayList<>();
        if (!story.has("tiers")) return tiers;
        Set<Integer> counts = new HashSet<>();
        for (JsonElement element : story.getAsJsonArray("tiers")) {
            StoryTierEntity tier = tierOf(element.getAsJsonObject());
            if (!counts.add(tier.at())) {
                throw new IllegalArgumentException("two tiers share 'at' " + tier.at());
            }
            tiers.add(tier);
        }
        return tiers;
    }

    /** One tier, which must change something and stay within bounds. */
    private static StoryTierEntity tierOf(JsonObject o) {
        StoryTierEntity tier =
                new StoryTierEntity(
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
    StoryEntity toEntity() {
        return new StoryEntity(
                id,
                name,
                icon,
                baseCost,
                incomePerMinute,
                costGrowth,
                tiers,
                capMinutes,
                scene,
                maxOwned);
    }
}
