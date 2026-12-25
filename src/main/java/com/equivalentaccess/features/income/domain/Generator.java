package com.equivalentaccess.features.income.domain;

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
 */
public record Generator(
        String id,
        String name,
        String icon,
        long baseCost,
        long incomePerMinute,
        double costGrowth) {
    /** The price of one more when {@code owned} are already owned, capped well below overflow. */
    public long costOfNext(int owned) {
        double cost = Math.ceil(baseCost * Math.pow(costGrowth, owned));
        return (long) Math.min(cost, (double) (Long.MAX_VALUE / 4));
    }
}
