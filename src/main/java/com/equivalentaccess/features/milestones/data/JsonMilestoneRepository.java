package com.equivalentaccess.features.milestones.data;

import com.equivalentaccess.features.milestones.domain.MilestoneRepository;
import com.equivalentaccess.features.milestones.domain.MilestoneSet;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.google.gson.JsonObject;
import java.util.function.LongSupplier;

/** The milestones of {@code milestones.json}. */
public final class JsonMilestoneRepository implements MilestoneRepository {
    /** The milestone file, read again when it changes. */
    private final ReloadingConfigCache<MilestoneSetModel, MilestoneSet> config;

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
    public MilestoneSet current() {
        return config.get();
    }
}
