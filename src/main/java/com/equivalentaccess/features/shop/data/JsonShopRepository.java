package com.equivalentaccess.features.shop.data;

import com.equivalentaccess.features.shop.domain.Shop;
import com.equivalentaccess.features.shop.domain.ShopRepository;
import com.equivalentaccess.shared.config.ReloadingConfig;
import java.util.List;

/** The shops of {@code config/equivalent_access/shops/}. */
public final class JsonShopRepository implements ShopRepository {
    private final ReloadingConfig<List<ShopModel>, List<Shop>> config;

    /** Serves what {@code config} holds. */
    public JsonShopRepository(ReloadingConfig<List<ShopModel>, List<Shop>> config) {
        this.config = config;
    }

    /** The shops of the last good read. */
    @Override
    public List<Shop> all() {
        return config.get();
    }
}
