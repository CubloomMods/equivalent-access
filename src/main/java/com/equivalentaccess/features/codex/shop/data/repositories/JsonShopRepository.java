package com.equivalentaccess.features.codex.shop.data.repositories;

import com.equivalentaccess.features.codex.shop.data.models.ShopModel;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.shop.domain.repositories.ShopRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import java.util.List;
import java.util.function.LongSupplier;

/** The shops of {@code config/equivalent_access/shops/}. */
public final class JsonShopRepository implements ShopRepository {
    /** The shop files, read again when they change. */
    private final ReloadingConfigCache<List<ShopModel>, List<ShopEntity>> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonShopRepository(ConfigDataSource<List<ShopModel>> source, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(
                        source,
                        models -> models.stream().map(ShopModel::toEntity).toList(),
                        List.of(),
                        clock);
    }

    /** The shops of the last good read. */
    @Override
    public List<ShopEntity> all() {
        return config.get();
    }
}
