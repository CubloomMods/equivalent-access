package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.income.domain.Holding;
import com.equivalentaccess.features.income.domain.HoldingRepository;
import com.equivalentaccess.features.income.domain.HoldingStores;
import com.equivalentaccess.features.income.domain.StoredIncome;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Moves stored income into the owner's balance, all of it or nothing. */
public final class CollectIncomeUseCase {
    /** What can be collected from. */
    private final HoldingRepository holdings;

    /** What each of them holds. */
    private final HoldingStores stores;

    /** Collects from the pack's holdings. */
    public CollectIncomeUseCase(HoldingRepository holdings, HoldingStores stores) {
        this.holdings = holdings;
        this.stores = stores;
    }

    /** Collects; with nothing stored it succeeds and changes nothing. */
    public Optional<Failure> execute(CollectIncomeParams params) {
        List<Holding> chosen =
                params.holdingId()
                        .map(id -> holdings.find(id).stream().toList())
                        .orElseGet(holdings::all);
        if (params.holdingId().isPresent() && chosen.isEmpty()) {
            return Failure.of(Enums.FailureReason.NOT_FOUND);
        }
        Map<String, StoredIncome> left = new HashMap<>();
        long total = 0;
        for (Holding g : chosen) {
            StoredIncome stored = stores.at(params.estate(), g, params.now());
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
