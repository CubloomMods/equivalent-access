package com.equivalentaccess.features.locator.data;

import com.equivalentaccess.features.locator.domain.LocatorSettings;
import com.equivalentaccess.features.locator.domain.LocatorSettingsRepository;
import com.equivalentaccess.shared.config.ReloadingConfig;

/** The settings of {@code locator.json}. */
public final class JsonLocatorSettingsRepository implements LocatorSettingsRepository {
    private final ReloadingConfig<LocatorSettingsModel, LocatorSettings> config;

    /** Serves what {@code config} holds. */
    public JsonLocatorSettingsRepository(
            ReloadingConfig<LocatorSettingsModel, LocatorSettings> config) {
        this.config = config;
    }

    /** The settings of the last good read. */
    @Override
    public LocatorSettings get() {
        return config.get();
    }
}
