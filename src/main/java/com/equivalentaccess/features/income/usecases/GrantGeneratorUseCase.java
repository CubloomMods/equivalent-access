package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.Holdings;
import java.util.Optional;

/** Gives a generator for free, as deeds do. */
public final class GrantGeneratorUseCase {
    /** The generators that exist. */
    private final GeneratorRepository generators;

    /** Settled before the number owned changes. */
    private final Holdings holdings;

    /** Grants the generators of {@code generators}. */
    public GrantGeneratorUseCase(GeneratorRepository generators, Holdings holdings) {
        this.generators = generators;
        this.holdings = holdings;
    }

    /** The granted generator, or empty when the pack defines none with that id. */
    public Optional<Generator> execute(GrantGeneratorParams params) {
        Optional<Generator> found = generators.find(params.generatorId());
        found.ifPresent(g -> {
            holdings.settle(params.estate(), g, params.now());
            params.estate().add(g.id());
        });
        return found;
    }
}
