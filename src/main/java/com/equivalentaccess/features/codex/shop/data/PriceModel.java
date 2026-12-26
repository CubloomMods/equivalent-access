package com.equivalentaccess.features.codex.shop.data;

import com.equivalentaccess.features.codex.shop.domain.FixedPrice;
import com.equivalentaccess.features.codex.shop.domain.PerMissingPrice;
import com.equivalentaccess.features.codex.shop.domain.Price;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;

/** A {@code price}: a number, or an object that scales with a declared fact. */
public record PriceModel(Price entity) {
    /**
     * Reads a price.
     *
     * @throws IllegalArgumentException when it names an undeclared fact or a rate of 0 or less
     */
    public static PriceModel fromJson(
            String entryId, JsonElement element, Map<String, String> facts) {
        if (!element.isJsonObject()) return new PriceModel(new FixedPrice(element.getAsLong()));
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
        return new PriceModel(new PerMissingPrice(fact, o.get("target").getAsDouble(), per));
    }

    /** The price itself. */
    public Price toEntity() {
        return entity;
    }
}
