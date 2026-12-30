package com.equivalentaccess.features.economy.data.repositories;

import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.repositories.EconomyRepository;
import com.equivalentaccess.shared.settings.calculators.PercentCalculator;
import java.util.function.IntSupplier;

/** The pack's economy with its sales scaled by the world; a sale never pays more than buying. */
public final class ScaledEconomyRepository implements EconomyRepository {
    /** What the pack set. */
    private final EconomyRepository pack;

    /** The world's sale income, in percent. */
    private final IntSupplier saleIncome;

    /** Scales what {@code pack} sets by {@code saleIncome} percent. */
    public ScaledEconomyRepository(EconomyRepository pack, IntSupplier saleIncome) {
        this.pack = pack;
        this.saleIncome = saleIncome;
    }

    /** The pack's settings with the sale percentage scaled and held at the buy percentage. */
    @Override
    public EconomySettingsEntity get() {
        EconomySettingsEntity set = pack.get();
        long sell = PercentCalculator.of(set.sellPercent(), saleIncome.getAsInt());
        return new EconomySettingsEntity(
                set.buyPercent(), (int) Math.min(sell, set.buyPercent()), set.money());
    }
}
