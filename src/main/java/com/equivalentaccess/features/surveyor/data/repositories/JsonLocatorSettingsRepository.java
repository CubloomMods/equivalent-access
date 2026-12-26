package com.equivalentaccess.features.surveyor.data.repositories;

import com.equivalentaccess.features.surveyor.data.models.LocatorSettingsModel;
import com.equivalentaccess.features.surveyor.domain.entities.LocatorSettingsEntity;
import com.equivalentaccess.features.surveyor.domain.repositories.LocatorSettingsRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.google.gson.JsonObject;
import java.util.function.LongSupplier;

/** The settings of {@code locator.json}. */
public final class JsonLocatorSettingsRepository implements LocatorSettingsRepository {
    /** The locator file, read again when it changes. */
    private final ReloadingConfigCache<LocatorSettingsModel, LocatorSettingsEntity> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonLocatorSettingsRepository(
            ConfigDataSource<LocatorSettingsModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(
                        source,
                        LocatorSettingsModel::toEntity,
                        LocatorSettingsModel.fromJson(new JsonObject()).toEntity(),
                        clock);
    }

    /** The settings of the last good read. */
    @Override
    public LocatorSettingsEntity get() {
        return config.get();
    }
}
