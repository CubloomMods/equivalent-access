package com.equivalentaccess.features.skills.data.repositories;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.skills.data.models.SchoolModel;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.features.skills.domain.repositories.SchoolRepository;
import com.equivalentaccess.shared.config.caches.ReloadingConfigCache;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import java.util.Comparator;
import java.util.List;
import java.util.function.LongSupplier;

/** The schools of {@code config/equivalent_access/skills/}. */
public final class JsonSchoolRepository implements SchoolRepository {
    /** The school files, read again when they change. */
    private final ReloadingConfigCache<List<SchoolModel>, List<SchoolEntity>> config;

    /** Reads {@code source}, looking at it no more often than {@code clock} allows. */
    public JsonSchoolRepository(ConfigDataSource<List<SchoolModel>> source, LongSupplier clock) {
        this.config =
                new ReloadingConfigCache<>(source, JsonSchoolRepository::schools, List.of(), clock);
    }

    /** The schools of the last good read. */
    @Override
    public List<SchoolEntity> all() {
        return config.get();
    }

    /** The first schools in order that have a rank, up to the limit; problems are logged. */
    private static List<SchoolEntity> schools(List<SchoolModel> models) {
        for (SchoolModel model : models) {
            for (String problem : model.problems()) {
                Constants.Mod.LOG.warn("School '{}': {}", model.entity().id(), problem);
            }
        }
        List<SchoolEntity> all =
                models.stream()
                        .map(SchoolModel::entity)
                        .filter(s -> !s.ranks().isEmpty())
                        .sorted(Comparator.comparingInt(SchoolEntity::order))
                        .toList();
        if (all.size() <= Constants.Skills.MAX_SCHOOLS) return all;
        Constants.Mod.LOG.warn("Only {} schools are shown", Constants.Skills.MAX_SCHOOLS);
        return all.subList(0, Constants.Skills.MAX_SCHOOLS);
    }
}
