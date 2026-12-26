package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import java.util.Optional;

/** Gives a generator for free, as deeds do. */
public final class GrantGeneratorUseCase {
    /** The generators that exist. */
    private final GeneratorRepository generators;

    /** Grants the generators of {@code generators}. */
    public GrantGeneratorUseCase(GeneratorRepository generators) {
        this.generators = generators;
    }

    /** The granted generator, or empty when the pack defines none with that id. */
    public Optional<Generator> execute(GrantGeneratorParams params) {
        Optional<Generator> found = generators.find(params.generatorId());
        found.ifPresent(g -> params.estate().add(g.id()));
        return found;
    }
}
