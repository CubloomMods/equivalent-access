package com.equivalentaccess.features.surveyor.data.repositories;

import com.equivalentaccess.features.surveyor.data.models.CompassCatalogModel;
import com.equivalentaccess.features.surveyor.domain.entities.CompassCatalogEntity;
import com.equivalentaccess.features.surveyor.domain.repositories.CompassRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.google.gson.JsonObject;
import java.util.function.LongSupplier;

/** The catalog of {@code compasses/places.json}. */
public final class JsonCompassRepository implements CompassRepository {
    /** The file, read again when it changes. */
    private final ReloadingConfigCache<CompassCatalogModel, CompassCatalogEntity> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonCompassRepository(ConfigDataSource<CompassCatalogModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(
                        source,
                        CompassCatalogModel::toEntity,
                        CompassCatalogModel.fromJson(new JsonObject()).toEntity(),
                        clock);
    }

    /** The catalog of the last good read. */
    @Override
    public CompassCatalogEntity get() {
        return config.get();
    }
}
