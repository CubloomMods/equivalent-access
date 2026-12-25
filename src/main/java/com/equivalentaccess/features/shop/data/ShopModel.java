package com.equivalentaccess.features.shop.data;

import com.equivalentaccess.core.constants.ShopConstants;
import com.equivalentaccess.features.shop.domain.Shop;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One shop file, {@code config/equivalent_access/shops/<name>.json}. The format is in {@code
 * docs/PACK_MAKERS.md}.
 */
public record ShopModel(
        String id,
        String title,
        String icon,
        int order,
        Map<String, String> facts,
        List<ShopCategoryModel> categories,
        List<ShopEntryModel> entries) {
    /**
     * Reads one shop.
     *
     * @throws IllegalArgumentException when an entry contradicts itself or names an undeclared fact
     */
    public static ShopModel fromJson(JsonObject o) {
        Map<String, String> facts = new LinkedHashMap<>();
        if (o.has("facts")) {
            o.getAsJsonObject("facts")
                    .entrySet()
                    .forEach(f -> facts.put(f.getKey(), f.getValue().getAsString()));
        }
        List<ShopCategoryModel> categories = new ArrayList<>();
        if (o.has("categories")) {
            for (JsonElement e : o.getAsJsonArray("categories")) {
                categories.add(ShopCategoryModel.fromJson(e.getAsJsonObject()));
            }
        }
        List<ShopEntryModel> entries = new ArrayList<>();
        if (o.has("entries")) {
            for (JsonElement e : o.getAsJsonArray("entries")) {
                entries.add(ShopEntryModel.fromJson(e.getAsJsonObject(), facts));
            }
        }
        String id = o.get("id").getAsString();
        return new ShopModel(
                id,
                o.has("title") ? o.get("title").getAsString() : id,
                o.has("icon") ? o.get("icon").getAsString() : ShopConstants.DEFAULT_ICON,
                o.has("order") ? o.get("order").getAsInt() : ShopConstants.DEFAULT_ORDER,
                facts,
                categories,
                entries);
    }

    /** The shop the file defines. */
    public Shop toEntity() {
        return new Shop(
                id,
                title,
                icon,
                order,
                facts,
                categories.stream().map(ShopCategoryModel::toEntity).toList(),
                entries.stream().map(ShopEntryModel::toEntity).toList());
    }
}
