package com.equivalentaccess.features.economy.data.models;

import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;

/**
 * The vouchers the mod ships: an object of tier name to the money a fresh one holds.
 *
 * @param tiers lowest first, as written
 */
public record VoucherTiersModel(List<Map.Entry<String, Long>> tiers) {
    /** Keeps its own copy. */
    public VoucherTiersModel {
        tiers = List.copyOf(tiers);
    }

    /** Reads the shipped file; anything wrong in it is a fault of the build and throws. */
    public static VoucherTiersModel fromJson(JsonObject root) {
        return new VoucherTiersModel(
                root.entrySet().stream()
                        .map(e -> Map.entry(e.getKey(), e.getValue().getAsLong()))
                        .toList());
    }
}
