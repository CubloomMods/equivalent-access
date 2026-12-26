package com.equivalentaccess.features.milestones.data.repositories;

import com.equivalentaccess.features.milestones.data.models.MilestoneSetModel;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneSetEntity;
import com.equivalentaccess.features.milestones.domain.repositories.MilestoneRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.google.gson.JsonObject;
import java.util.function.LongSupplier;

/** The milestones of {@code milestones.json}. */
public final class JsonMilestoneRepository implements MilestoneRepository {
    /** The milestone file, read again when it changes. */
    private final ReloadingConfigCache<MilestoneSetModel, MilestoneSetEntity> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonMilestoneRepository(ConfigDataSource<MilestoneSetModel> source, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(
                        source,
                        MilestoneSetModel::toEntity,
                        MilestoneSetModel.fromJson(new JsonObject()).toEntity(),
                        clock);
    }

    /** The milestones of the last good read. */
    @Override
    public MilestoneSetEntity current() {
        return config.get();
    }
}
