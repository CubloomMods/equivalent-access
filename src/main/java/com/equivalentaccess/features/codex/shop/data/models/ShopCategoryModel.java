package com.equivalentaccess.features.codex.shop.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopCategoryEntity;
import com.google.gson.JsonObject;

/** One element of {@code categories}. */
record ShopCategoryModel(String id, String name, String icon) {
    /** Reads one element of the file; a missing required field throws. */
    static ShopCategoryModel fromJson(JsonObject o) {
        return new ShopCategoryModel(
                o.get("id").getAsString(),
                o.get("name").getAsString(),
                o.has("icon") ? o.get("icon").getAsString() : Constants.Shop.DEFAULT_ICON);
    }

    /** The domain value of what was read. */
    ShopCategoryEntity toEntity() {
        return new ShopCategoryEntity(id, name, icon);
    }
}
