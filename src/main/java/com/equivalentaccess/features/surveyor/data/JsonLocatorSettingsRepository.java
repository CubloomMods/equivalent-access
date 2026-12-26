package com.equivalentaccess.features.surveyor.data;

import com.equivalentaccess.features.surveyor.domain.LocatorSettings;
import com.equivalentaccess.features.surveyor.domain.LocatorSettingsRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.google.gson.JsonObject;
import java.util.function.LongSupplier;

/** The settings of {@code locator.json}. */
public final class JsonLocatorSettingsRepository implements LocatorSettingsRepository {
    /** The locator file, read again when it changes. */
    private final ReloadingConfigCache<LocatorSettingsModel, LocatorSettings> config;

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
    public LocatorSettings get() {
        return config.get();
    }
}
