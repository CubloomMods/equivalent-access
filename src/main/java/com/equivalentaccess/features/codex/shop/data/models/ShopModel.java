package com.equivalentaccess.features.codex.shop.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntity;
import com.equivalentaccess.features.economy.condition.data.models.FactsModel;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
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
    /** Keeps its own copies of what it is given. */
    public ShopModel {
        facts = Collections.unmodifiableMap(new LinkedHashMap<>(facts));
        categories = List.copyOf(categories);
        entries = List.copyOf(entries);
    }

    /**
     * Reads one shop.
     *
     * @throws IllegalArgumentException when an entry contradicts itself or names an undeclared fact
     */
    public static ShopModel fromJson(JsonObject o) {
        Map<String, String> facts = FactsModel.fromJson(o);
        List<ShopCategoryModel> categories = new ArrayList<>();
        if (o.has("categories")) {
            for (JsonElement e : o.getAsJsonArray("categories")) {
                categories.add(ShopCategoryModel.fromJson(e.getAsJsonObject()));
            }
        }
        List<ShopEntryModel> entries = new ArrayList<>();
        if (o.has("entries")) {
            for (JsonElement e : o.getAsJsonArray("entries")) {
                ShopEntryModel entry = ShopEntryModel.fromJson(e.getAsJsonObject(), facts);
                if (entries.stream().anyMatch(known -> known.id().equals(entry.id()))) {
                    Constants.Mod.LOG.warn("A shop lists the entry '{}' twice", entry.id());
                } else {
                    entries.add(entry);
                }
            }
        }
        String id = o.get("id").getAsString();
        return new ShopModel(
                id,
                o.has("title") ? o.get("title").getAsString() : id,
                o.has("icon") ? o.get("icon").getAsString() : Constants.Shop.DEFAULT_ICON,
                o.has("order") ? o.get("order").getAsInt() : Constants.Shop.DEFAULT_ORDER,
                facts,
                categories,
                entries);
    }

    /** The shop the file defines. */
    public ShopEntity toEntity() {
        return new ShopEntity(
                id,
                title,
                icon,
                order,
                facts,
                categories.stream().map(ShopCategoryModel::toEntity).toList(),
                entries.stream().map(ShopEntryModel::toEntity).toList());
    }
}
