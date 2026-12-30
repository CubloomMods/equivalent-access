package com.equivalentaccess.features.estate.data.repositories;

import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.shared.settings.calculators.PercentCalculator;
import java.util.List;
import java.util.function.IntSupplier;

/** The pack's holdings, earning the world's generator income. */
public final class ScaledHoldingRepository implements HoldingRepository {
    /** The holdings the pack defines. */
    private final HoldingRepository pack;

    /** The world's generator income, in percent. */
    private final IntSupplier generatorIncome;

    /** The pack's holdings the last answer was made from. */
    private List<HoldingEntity> from = List.of();

    /** The percentage the last answer was made with. */
    private int with = 100;

    /** The last answer, kept because holdings are asked for every tick. */
    private List<HoldingEntity> scaled = List.of();

    /** Scales what {@code pack} holds by {@code generatorIncome} percent. */
    public ScaledHoldingRepository(HoldingRepository pack, IntSupplier generatorIncome) {
        this.pack = pack;
        this.generatorIncome = generatorIncome;
    }

    /** Every holding with its income scaled. */
    @Override
    public List<HoldingEntity> all() {
        List<HoldingEntity> set = pack.all();
        int percent = generatorIncome.getAsInt();
        if (percent == 100) return set;
        if (set != from || percent != with) {
            scaled = set.stream().map(holding -> scale(holding, percent)).toList();
            from = set;
            with = percent;
        }
        return scaled;
    }

    /** The holding earning the percentage, at least 1 while it earns anything at all. */
    private static HoldingEntity scale(HoldingEntity holding, int percent) {
        long income = PercentCalculator.of(holding.incomePerMinute(), percent);
        if (percent > 0 && holding.incomePerMinute() > 0) income = Math.max(1, income);
        return new HoldingEntity(
                holding.id(),
                holding.name(),
                holding.icon(),
                holding.baseCost(),
                income,
                holding.costGrowth(),
                holding.tiers(),
                holding.capMinutes(),
                holding.scene(),
                holding.maxOwned());
    }
}
