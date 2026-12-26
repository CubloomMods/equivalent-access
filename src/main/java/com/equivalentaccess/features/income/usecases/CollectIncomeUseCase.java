package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.Holdings;
import com.equivalentaccess.features.income.domain.StoredIncome;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Moves stored income into the owner's balance, all of it or nothing. */
public final class CollectIncomeUseCase {
    /** What can be collected from. */
    private final GeneratorRepository generators;

    /** What each of them holds. */
    private final Holdings holdings;

    /** Collects from the pack's generators. */
    public CollectIncomeUseCase(GeneratorRepository generators, Holdings holdings) {
        this.generators = generators;
        this.holdings = holdings;
    }

    /** Collects; with nothing stored it succeeds and changes nothing. */
    public Optional<Failure> execute(CollectIncomeParams params) {
        List<Generator> chosen =
                params.generatorId()
                        .map(id -> generators.find(id).stream().toList())
                        .orElseGet(generators::all);
        if (params.generatorId().isPresent() && chosen.isEmpty()) {
            return Failure.of(Enums.FailureReason.NOT_FOUND);
        }
        Map<String, StoredIncome> left = new HashMap<>();
        long total = 0;
        for (Generator g : chosen) {
            StoredIncome stored = holdings.at(params.estate(), g, params.now());
            // what would pass the most copper stays stored for the next time
            if (stored.copper() == 0 || stored.copper() > IncomeConstants.MOST_COPPER - total) {
                continue;
            }
            total += stored.copper();
            left.put(g.id(), stored.collected());
        }
        if (total == 0) return Optional.empty();
        if (!params.wallet().add(total)) return Failure.of(Enums.FailureReason.REFUSED);
        left.forEach(params.estate()::store);
        params.estate().addEarned(total);
        return Optional.empty();
    }
}
