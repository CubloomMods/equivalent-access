package com.equivalentaccess.features.bestiary.domain.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.entities.BestiaryRulesEntity;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.domain.entities.DropSurveyEntity;
import com.equivalentaccess.shared.settings.calculators.PercentCalculator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * What one sigil costs: what its creature's usual drops sell for without Looting, less the margin,
 * so that farming earns that margin; a rarer drop comes on top. A price the pack fixed wins.
 */
public final class SigilPriceCalculator {
    /** Holds functions only: never made. */
    private SigilPriceCalculator() {}

    /**
     * The price, at least 1.
     *
     * @param saleValue what selling one of an item pays; empty for an item without value
     */
    public static long of(
            String entityId,
            CreatureSettingsEntity settings,
            DropSurveyEntity survey,
            Function<String, Optional<Double>> saleValue,
            BestiaryRulesEntity rules) {
        if (settings.price().isPresent()) return settings.price().get();
        double total = 0;
        boolean unpriced = false;
        double usual = 0;
        Map<String, Double> shares = dropped(settings, survey).shares();
        for (Map.Entry<String, Double> drop : expected(settings, survey).entrySet()) {
            Optional<Double> value = saleValue.apply(drop.getKey());
            unpriced |= value.isEmpty();
            double worth = value.orElse(0.0) * drop.getValue();
            total += worth;
            double chance =
                    shares.getOrDefault(drop.getKey(), 1.0)
                            * settings.keep().getOrDefault(drop.getKey(), 1.0);
            if (chance >= settings.countedChance()) usual += worth;
        }
        // a creature whose only drops to sell are rare is priced by them, or it would be a bargain
        if (usual > 0) total = usual;
        long price =
                total <= 0
                        ? rules.emptyPrice()
                        // the small addition keeps a whole result from being cut 1 short
                        : Math.max(
                                1,
                                (long)
                                        Math.floor(
                                                total * 100 / (100 + settings.profitPercent())
                                                        + 1e-6));
        boolean modded = !entityId.startsWith(Constants.Bestiary.VANILLA + ":");
        if (settings.boss() && modded && (unpriced || total <= 0)) {
            price = Math.max(price, rules.moddedBossMinimum());
        }
        return scaled(price, settings.pricePercent());
    }

    /** A price at the world's percentage, never below 1 for what costs something. */
    public static long scaled(long price, int percent) {
        return price <= 0 ? price : Math.max(1, PercentCalculator.of(price, percent));
    }

    /**
     * What one kill gives before the settings take any away: the loot, with one more of each drop
     * added by code and of the trophy, which every kill gives.
     */
    public static DropSurveyEntity dropped(
            CreatureSettingsEntity settings, DropSurveyEntity survey) {
        Map<String, Double> counts = new HashMap<>(survey.counts());
        Map<String, Double> shares = new HashMap<>(survey.shares());
        Stream.concat(settings.codeDrops().stream(), settings.trophy().stream())
                .forEach(item -> {
                    counts.merge(item, 1.0, Double::sum);
                    shares.put(item, 1.0);
                });
        return new DropSurveyEntity(counts, shares);
    }

    /**
     * How many of each item one summoned kill gives on average: the loot, the drops added by code
     * and the trophy, each less what the settings take away.
     */
    public static Map<String, Double> expected(
            CreatureSettingsEntity settings, DropSurveyEntity survey) {
        if (settings.loot() == Enums.LootMode.NONE) return Map.of();
        Map<String, Double> counts = new HashMap<>(dropped(settings, survey).counts());
        counts.replaceAll((item, count) -> count * settings.keep().getOrDefault(item, 1.0));
        return counts;
    }
}
