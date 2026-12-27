package com.equivalentaccess.features.estate.domain.entities;

import com.equivalentaccess.core.constants.Constants;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * A virtual holding, bought with copper. Each one owned adds income, and each further one costs
 * {@code costGrowth} times the one before, until a tier changes that.
 *
 * @param id the name the pack and saved data use
 * @param name what the player reads
 * @param icon an item id
 * @param baseCost Copper for the first one
 * @param incomePerMinute Copper per minute each one pays
 * @param costGrowth how much more each further one costs
 * @param tiers what changes at each number owned, lowest first
 * @param capMinutes how many minutes of income it holds, when it differs from the pack's default
 * @param scene the picture of its page, when the pack names one
 * @param maxOwned how many a player can own, when the pack limits it
 */
public record HoldingEntity(
        String id,
        String name,
        String icon,
        long baseCost,
        long incomePerMinute,
        double costGrowth,
        List<HoldingTierEntity> tiers,
        Optional<Integer> capMinutes,
        Optional<String> scene,
        Optional<Integer> maxOwned) {
    /** Copies the tiers and puts them in the order they are reached. */
    public HoldingEntity {
        tiers = tiers.stream().sorted(Comparator.comparingInt(HoldingTierEntity::at)).toList();
    }

    /** A holding without tiers, a cap of its own or a limit. */
    public HoldingEntity(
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
                Optional.empty(),
                Optional.empty());
    }

    /** How many more a player who has {@code owned} may get. */
    public int room(int owned) {
        return maxOwned.map(most -> Math.max(0, most - owned)).orElse(Integer.MAX_VALUE);
    }

    /** Copper per minute that {@code owned} of them pay together, capped well below overflow. */
    public long incomeOf(int owned) {
        if (owned <= 0) return 0;
        long plain = times(Math.min(incomePerMinute, Constants.Income.MOST_COPPER), owned);
        long percent = percentAt(owned);
        // the hundreds and the rest apart, so that a large income is not lost to overflow
        long extra = times(plain / 100, percent) + times(plain % 100, percent) / 100;
        return Math.min(
                plain + Math.min(extra, Constants.Income.MOST_COPPER),
                Constants.Income.MOST_COPPER);
    }

    /** The percentages of every tier {@code owned} of them have reached, added up. */
    public long percentAt(int owned) {
        return tiers.stream()
                .filter(t -> t.at() <= owned)
                .mapToLong(HoldingTierEntity::percent)
                .sum();
    }

    /** How many tiers {@code owned} of them have reached. */
    public int tiersReached(int owned) {
        return (int) tiers.stream().filter(t -> t.at() <= owned).count();
    }

    /** The first tier {@code owned} of them have not reached yet and still can. */
    public Optional<HoldingTierEntity> nextTier(int owned) {
        int most = maxOwned.orElse(Integer.MAX_VALUE);
        return tiers.stream().filter(t -> t.at() > owned && t.at() <= most).findFirst();
    }

    /**
     * How many minutes of income {@code owned} of them store, given the pack's default; 0 for no
     * cap, which no tier turns back on.
     */
    public int capMinutesAt(int owned, int fallback) {
        int minutes = capMinutes.orElse(fallback);
        if (minutes == 0) return 0;
        for (HoldingTierEntity tier : tiers) {
            if (tier.at() <= owned) minutes = tier.capMinutes().orElse(minutes);
        }
        return minutes;
    }

    /** How much more the one bought after {@code owned} costs than the one before it. */
    public double growthAt(int owned) {
        double growth = costGrowth;
        for (HoldingTierEntity tier : tiers) {
            if (tier.at() <= owned) growth = tier.costGrowth().orElse(growth);
        }
        return growth;
    }

    /** The price of the next {@code count} together, which is each one's price added up. */
    public long costOf(int owned, int count) {
        long total = 0;
        for (int i = 0; i < count; i++) {
            total = Math.min(total + costOfNext(owned + i), Constants.Income.MOST_COPPER);
        }
        return total;
    }

    /**
     * How many more {@code copper} pays for, up to {@code limit}, and their price together. Each
     * price is worked out once, as this runs for every holding a player is shown.
     */
    public QuoteEntity quote(int owned, long copper, int limit) {
        // no more than the most copper, so that the total never wraps around
        long most = Math.min(copper, Constants.Income.MOST_COPPER);
        long total = 0;
        int count = 0;
        while (count < limit) {
            long next = costOfNext(owned + count);
            if (next > most - total) break;
            total += next;
            count++;
        }
        return new QuoteEntity(count, total);
    }

    /**
     * How far the scene has grown with {@code owned}: 1 at first, one more at each tier, or at 10,
     * 25 and 50 without tiers; never more than 4.
     */
    public int sceneStage(int owned) {
        List<Integer> steps =
                tiers.isEmpty()
                        ? Constants.Income.SCENE_STEPS
                        : tiers.stream().map(HoldingTierEntity::at).toList();
        long reached = steps.stream().filter(at -> owned >= at).count();
        return (int) Math.min(reached, Constants.Income.SCENE_STEPS.size()) + 1;
    }

    /** A product of two numbers of at least 0 that stops at the most copper. */
    private static long times(long copper, long factor) {
        long most = Constants.Income.MOST_COPPER;
        return factor != 0 && copper > most / factor ? most : copper * factor;
    }

    /**
     * The price of one more when {@code owned} are already owned, capped well below overflow. A
     * tier's growth counts only from its own number on, so a price never drops on reaching it.
     */
    public long costOfNext(int owned) {
        double cost = baseCost;
        double growth = costGrowth;
        int from = 1;
        for (HoldingTierEntity tier : tiers) {
            if (tier.at() > owned || tier.costGrowth().isEmpty()) continue;
            cost *= Math.pow(growth, tier.at() - from);
            growth = tier.costGrowth().get();
            from = tier.at();
        }
        cost *= Math.pow(growth, owned - from + 1);
        return Math.min((long) Math.ceil(cost), Constants.Income.MOST_COPPER);
    }
}
