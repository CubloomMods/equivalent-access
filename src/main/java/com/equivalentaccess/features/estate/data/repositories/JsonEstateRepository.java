package com.equivalentaccess.features.estate.data.repositories;

import com.equivalentaccess.features.estate.data.models.EstateModel;
import com.equivalentaccess.features.estate.domain.entities.EstateConfigEntity;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.repositories.IncomeSettingsRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.function.LongSupplier;

/** The holdings and settings of {@code estate/holdings.json}. */
public final class JsonEstateRepository implements HoldingRepository, IncomeSettingsRepository {
    /** The estate file, read again when it changes. */
    private final ReloadingConfigCache<EstateModel, EstateConfigEntity> config;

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
    public List<HoldingEntity> all() {
        return config.get().holdings();
    }

    /** The settings of the last good read. */
    @Override
    public IncomeSettingsEntity get() {
        return config.get().settings();
    }
}
