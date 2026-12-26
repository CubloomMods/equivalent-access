package com.equivalentaccess.features.income.domain;

import com.equivalentaccess.core.constants.IncomeConstants;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * A virtual generator, bought with copper. Each one owned adds income, and the next one costs
 * {@code baseCost * costGrowth^owned}.
 *
 * @param id the name the pack and saved data use
 * @param name what the player reads
 * @param icon an item id
 * @param baseCost Copper for the first one
 * @param incomePerMinute Copper per minute each one pays
 * @param costGrowth how much more each further one costs
 * @param bonuses rewards for owning many, lowest count first
 * @param capMinutes how many minutes of income it holds, when it differs from the pack's default
 * @param scene the picture of its page, when the pack names one
 */
public record Generator(
        String id,
        String name,
        String icon,
        long baseCost,
        long incomePerMinute,
        double costGrowth,
        List<GeneratorBonus> bonuses,
        Optional<Integer> capMinutes,
        Optional<String> scene) {
    /** Copies the bonuses and puts them in the order they are reached. */
    public Generator {
        bonuses = bonuses.stream().sorted(Comparator.comparingInt(GeneratorBonus::at)).toList();
    }

    /** A generator without bonuses or a cap of its own. */
    public Generator(
            String id,
            String name,
            String icon,
            long baseCost,
            long incomePerMinute,
            double costGrowth) {
        this(
                id,
                name,
                icon,
                baseCost,
                incomePerMinute,
                costGrowth,
                List.of(),
                Optional.empty(),
                Optional.empty());
    }

    /** Copper per minute that {@code owned} of them pay together, capped well below overflow. */
    public long incomeOf(int owned) {
        long most = IncomeConstants.MOST_COPPER;
        long income = owned <= 0 ? 0 : times(Math.min(incomePerMinute, most), owned);
        for (GeneratorBonus bonus : bonuses) {
            if (owned >= bonus.at()) income = times(income, bonus.times());
        }
        return income;
    }

    /** The first bonus {@code owned} of them have not reached yet. */
    public Optional<GeneratorBonus> nextBonus(int owned) {
        return bonuses.stream().filter(b -> b.at() > owned).findFirst();
    }

    /** The price of the next {@code count} together, which is each one's price added up. */
    public long costOf(int owned, int count) {
        long total = 0;
        for (int i = 0; i < count; i++) {
            total = Math.min(total + costOfNext(owned + i), IncomeConstants.MOST_COPPER);
        }
        return total;
    }

    /** How many more {@code copper} pays for, up to {@code limit}. */
    public int affordable(int owned, long copper, int limit) {
        // no more than the most copper, so that costOf() never charges less than the prices
        long left = Math.min(copper, IncomeConstants.MOST_COPPER);
        int count = 0;
        while (count < limit && costOfNext(owned + count) <= left) {
            left -= costOfNext(owned + count);
            count++;
        }
        return count;
    }

    /**
     * How far the scene has grown with {@code owned}: 1 at first, one more at each bonus, or at 10,
     * 25 and 50 without bonuses; never more than 4.
     */
    public int sceneStage(int owned) {
        List<Integer> steps =
                bonuses.isEmpty()
                        ? IncomeConstants.SCENE_STEPS
                        : bonuses.stream().map(GeneratorBonus::at).toList();
        long reached = steps.stream().filter(at -> owned >= at).count();
        return (int) Math.min(reached, IncomeConstants.SCENE_STEPS.size()) + 1;
    }

    /** A product of two numbers of at least 0 that stops at the most copper. */
    private static long times(long copper, int factor) {
        long most = IncomeConstants.MOST_COPPER;
        return factor != 0 && copper > most / factor ? most : copper * factor;
    }

    /** The price of one more when {@code owned} are already owned, capped well below overflow. */
    public long costOfNext(int owned) {
        double cost = Math.ceil(baseCost * Math.pow(costGrowth, owned));
        return Math.min((long) cost, IncomeConstants.MOST_COPPER);
    }
}
