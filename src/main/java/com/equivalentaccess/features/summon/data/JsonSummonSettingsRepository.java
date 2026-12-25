package com.equivalentaccess.features.summon.data;

import com.equivalentaccess.features.summon.domain.SummonSettings;
import com.equivalentaccess.features.summon.domain.SummonSettingsRepository;
import com.equivalentaccess.shared.config.ReloadingConfig;

/** The settings of {@code summon.json}. */
public final class JsonSummonSettingsRepository implements SummonSettingsRepository {
    private final ReloadingConfig<SummonSettingsModel, SummonSettings> config;

    /** Serves what {@code config} holds. */
    public JsonSummonSettingsRepository(
            ReloadingConfig<SummonSettingsModel, SummonSettings> config) {
        this.config = config;
    }

    /** The settings of the last good read. */
    @Override
    public SummonSettings get() {
        return config.get();
    }
}
