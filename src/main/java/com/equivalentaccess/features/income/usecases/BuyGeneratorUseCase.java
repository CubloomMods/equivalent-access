package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.Holdings;
import java.util.Optional;

/** Buys one, ten or all affordable of a generator with copper. */
public final class BuyGeneratorUseCase {
    /** The generators that exist. */
    private final GeneratorRepository generators;

    /** Settled before the number owned changes. */
    private final Holdings holdings;

    /** Sells the generators of {@code generators}. */
    public BuyGeneratorUseCase(GeneratorRepository generators, Holdings holdings) {
        this.generators = generators;
        this.holdings = holdings;
    }

    /** Buys it, or says why not and changes nothing. */
    public Optional<Failure> execute(BuyGeneratorParams params) {
        Optional<Generator> found = generators.find(params.generatorId());
        if (found.isEmpty()) return Failure.of(Enums.FailureReason.NOT_FOUND);
        Generator generator = found.get();
        int owned = params.estate().owned(params.generatorId());
        int count =
                switch (params.amount()) {
                    case ONE -> 1;
                    case TEN -> IncomeConstants.TEN;
                    case ALL ->
                            generator.affordable(
                                    owned, params.balance(), IncomeConstants.MOST_PER_PURCHASE);
                };
        if (count == 0 || !params.wallet().tryCharge(generator.costOf(owned, count))) {
            return Failure.of(Enums.FailureReason.CANNOT_AFFORD);
        }
        holdings.settle(params.estate(), generator, params.now());
        for (int i = 0; i < count; i++) params.estate().add(params.generatorId());
        return Optional.empty();
    }
}
