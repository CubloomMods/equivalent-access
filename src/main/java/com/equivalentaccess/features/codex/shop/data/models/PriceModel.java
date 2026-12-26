package com.equivalentaccess.features.codex.shop.data.models;

import com.equivalentaccess.features.codex.shop.domain.entities.FixedPriceEntity;
import com.equivalentaccess.features.codex.shop.domain.entities.PerMissingPriceEntity;
import com.equivalentaccess.features.codex.shop.domain.entities.PriceEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;

/** A {@code price}: a number, or an object that scales with a declared fact. */
public record PriceModel(PriceEntity entity) {
    /**
     * Reads a price.
     *
     * @throws IllegalArgumentException when it names an undeclared fact or a rate of 0 or less
     */
    public static PriceModel fromJson(
            String entryId, JsonElement element, Map<String, String> facts) {
        if (!element.isJsonObject())
            return new PriceModel(new FixedPriceEntity(element.getAsLong()));
        JsonObject o = element.getAsJsonObject();
        String fact = o.get("fact").getAsString();
        if (!facts.containsKey(fact)) {
            throw new IllegalArgumentException(
                    "entry '" + entryId + "': the price uses the undeclared fact '" + fact + "'");
        }
        double per = o.get("perMissing").getAsDouble();
        if (per <= 0) {
            throw new IllegalArgumentException(
                    "entry '" + entryId + "': perMissing must be above 0");
        }
        return new PriceModel(new PerMissingPriceEntity(fact, o.get("target").getAsDouble(), per));
    }

    /** The price itself. */
    public PriceEntity toEntity() {
        return entity;
    }
}
