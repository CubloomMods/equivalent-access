package com.equivalentaccess.features.summon.data;

import com.equivalentaccess.features.summon.domain.SummonSettings;
import com.equivalentaccess.features.summon.domain.SummonSettingsRepository;
import com.equivalentaccess.shared.config.ConfigSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.google.gson.JsonObject;
import java.util.function.LongSupplier;

/** The settings of {@code summon.json}. */
public final class JsonSummonSettingsRepository implements SummonSettingsRepository {
    private final ReloadingConfig<SummonSettingsModel, SummonSettings> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonSummonSettingsRepository(
            ConfigSource<SummonSettingsModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfig<>(
                        source,
                        SummonSettingsModel::toEntity,
                        SummonSettingsModel.fromJson(new JsonObject()).toEntity(),
                        clock);
    }

    /** The settings of the last good read. */
    @Override
    public SummonSettings get() {
        return config.get();
    }
}
