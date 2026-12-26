package com.equivalentaccess.features.estate.data;

import com.equivalentaccess.features.estate.domain.EstateConfig;
import com.equivalentaccess.features.estate.domain.Holding;
import com.equivalentaccess.features.estate.domain.HoldingRepository;
import com.equivalentaccess.features.estate.domain.IncomeSettings;
import com.equivalentaccess.features.estate.domain.IncomeSettingsRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.function.LongSupplier;

/** The holdings and settings of {@code estate.json}. */
public final class JsonEstateRepository implements HoldingRepository, IncomeSettingsRepository {
    /** The estate file, read again when it changes. */
    private final ReloadingConfigCache<EstateModel, EstateConfig> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonEstateRepository(ConfigDataSource<EstateModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(
                        source,
                        EstateModel::toEntity,
                        EstateModel.fromJson(new JsonObject()).toEntity(),
                        clock);
    }

    /** The holdings of the last good read. */
    @Override
    public List<Holding> all() {
        return config.get().holdings();
    }

    /** The settings of the last good read. */
    @Override
    public IncomeSettings get() {
        return config.get().settings();
    }
}
