package com.equivalentaccess.features.income.data;

import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.shared.config.ReloadingConfig;
import java.util.List;

/** The generators of {@code generators.json}. */
public final class JsonGeneratorRepository implements GeneratorRepository {
    private final ReloadingConfig<GeneratorsModel, List<Generator>> config;

    /** Serves what {@code config} holds. */
    public JsonGeneratorRepository(ReloadingConfig<GeneratorsModel, List<Generator>> config) {
        this.config = config;
    }

    /** The generators of the last good read. */
    @Override
    public List<Generator> all() {
        return config.get();
    }
}
