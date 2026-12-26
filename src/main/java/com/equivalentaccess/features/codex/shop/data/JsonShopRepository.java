package com.equivalentaccess.features.codex.shop.data;

import com.equivalentaccess.features.codex.shop.domain.Shop;
import com.equivalentaccess.features.codex.shop.domain.ShopRepository;
import com.equivalentaccess.shared.config.ConfigSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import java.util.List;
import java.util.function.LongSupplier;

/** The shops of {@code config/equivalent_access/shops/}. */
public final class JsonShopRepository implements ShopRepository {
    /** The shop files, read again when they change. */
    private final ReloadingConfig<List<ShopModel>, List<Shop>> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonShopRepository(ConfigSource<List<ShopModel>> source, LongSupplier clock) {
        this.config =
                new ReloadingConfig<>(
                        source,
                        models -> models.stream().map(ShopModel::toEntity).toList(),
                        List.of(),
                        clock);
    }

    /** The shops of the last good read. */
    @Override
    public List<Shop> all() {
        return config.get();
    }
}
