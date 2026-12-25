package com.equivalentaccess.features.shop.data;

import com.equivalentaccess.core.constants.ShopConstants;
import com.equivalentaccess.features.shop.domain.ShopCategory;
import com.google.gson.JsonObject;

/** One element of {@code categories}. */
record ShopCategoryModel(String id, String name, String icon) {
    /** Reads one element of the file; a missing required field throws. */
    static ShopCategoryModel fromJson(JsonObject o) {
        return new ShopCategoryModel(
                o.get("id").getAsString(),
                o.get("name").getAsString(),
                o.has("icon") ? o.get("icon").getAsString() : ShopConstants.DEFAULT_ICON);
    }

    /** The domain value of what was read. */
    ShopCategory toEntity() {
        return new ShopCategory(id, name, icon);
    }
}
