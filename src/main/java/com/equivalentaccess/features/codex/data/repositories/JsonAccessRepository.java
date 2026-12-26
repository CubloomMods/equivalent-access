package com.equivalentaccess.features.codex.data.repositories;

import com.equivalentaccess.features.codex.data.models.AccessModel;
import com.equivalentaccess.features.codex.domain.entities.AccessSettingsEntity;
import com.equivalentaccess.features.codex.domain.repositories.AccessRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import java.util.function.LongSupplier;

/** The settings of {@code access.json}; a file that is wrong keeps the last good settings. */
public final class JsonAccessRepository implements AccessRepository {
    /** The access file, read again when it changes. */
    private final ReloadingConfigCache<AccessModel, AccessSettingsEntity> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonAccessRepository(ConfigDataSource<AccessModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(
                        source,
                        AccessModel::toEntity,
                        new AccessSettingsEntity(true, true, true),
                        clock);
    }

    /** The settings of the last good read. */
    @Override
    public AccessSettingsEntity get() {
        return config.get();
    }
}
