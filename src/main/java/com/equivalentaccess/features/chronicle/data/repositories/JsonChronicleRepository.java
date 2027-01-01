package com.equivalentaccess.features.chronicle.data.repositories;

import com.equivalentaccess.features.chronicle.data.models.ChronicleModel;
import com.equivalentaccess.features.chronicle.domain.entities.ChronicleConfigEntity;
import com.equivalentaccess.features.chronicle.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.IncomeSettingsRepository;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.function.LongSupplier;

/** The stories and settings of {@code chronicle/stories.json}. */
public final class JsonChronicleRepository implements StoryRepository, IncomeSettingsRepository {
    /** The chronicle file, read again when it changes. */
    private final ReloadingConfigCache<ChronicleModel, ChronicleConfigEntity> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonChronicleRepository(ConfigDataSource<ChronicleModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(
                        source,
                        ChronicleModel::toEntity,
                        ChronicleModel.fromJson(new JsonObject()).toEntity(),
                        clock);
    }

    /** The stories of the last good read. */
    @Override
    public List<StoryEntity> all() {
        return config.get().stories();
    }

    /** The settings of the last good read. */
    @Override
    public IncomeSettingsEntity get() {
        return config.get().settings();
    }
}
