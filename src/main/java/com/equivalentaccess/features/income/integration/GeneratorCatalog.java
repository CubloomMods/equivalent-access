package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.data.GeneratorsModel;
import com.equivalentaccess.features.income.data.JsonGeneratorRepository;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.equivalentaccess.shared.platform.ModPaths;
import java.util.List;
import java.util.Optional;

/** All generators of the pack. */
final class GeneratorCatalog {
    private static final GeneratorRepository REPOSITORY =
            new JsonGeneratorRepository(
                    new ReloadingConfig<>(
                            new JsonFileSource<>(
                                    ModPaths.config("generators.json"),
                                    IncomeConstants.GENERATORS_SAMPLE,
                                    GeneratorsModel::fromJson),
                            GeneratorsModel::toEntity,
                            GeneratorsModel.fromJson(new com.google.gson.JsonObject()).toEntity(),
                            System::currentTimeMillis));

    private GeneratorCatalog() {}

    static List<Generator> all() {
        return REPOSITORY.all();
    }

    static Optional<Generator> find(String id) {
        return REPOSITORY.find(id);
    }
}
