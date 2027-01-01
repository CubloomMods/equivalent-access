package com.equivalentaccess.features.chronicle.domain.calculators;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.chronicle.domain.entities.ShareEntity;
import com.equivalentaccess.features.chronicle.domain.entities.SpanEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalLong;

/** The sums the Chronicle page shows next to what the server told it. */
public final class ChronicleViewCalculator {
    /** Only the static sums are used. */
    private ChronicleViewCalculator() {}

    /**
     * Whole minutes, rounded up, for {@code perMinute} to add up to {@code amount}; empty when it
     * never does. Nothing to wait for is 0.
     */
    public static OptionalLong minutesFor(long amount, long perMinute) {
        if (amount <= 0) return OptionalLong.of(0);
        if (perMinute <= 0) return OptionalLong.empty();
        return OptionalLong.of(divideUp(amount, perMinute));
    }

    /**
     * The stories with something waiting, largest first. Past {@code most} of them the rest come as
     * one last share without a name.
     */
    public static List<ShareEntity> shares(List<ShareEntity> waiting, int most) {
        List<ShareEntity> sorted =
                waiting.stream()
                        .filter(s -> s.amount() > 0)
                        .sorted(Comparator.comparingLong(ShareEntity::amount).reversed())
                        .toList();
        if (sorted.size() <= most) return sorted;
        List<ShareEntity> shown = new ArrayList<>(sorted.subList(0, most));
        long rest =
                sorted.stream()
                        .skip(most)
                        .mapToLong(ShareEntity::amount)
                        .reduce(0, (a, b) -> Math.min(a + b, Constants.Income.MOST_AMOUNT));
        shown.add(new ShareEntity("", rest));
        return shown;
    }

    /** What clicking a story does: only an owned one has a page, and the first is bought. */
    public static Enums.RowClick click(int owned, long cost, long balance) {
        if (owned > 0) return Enums.RowClick.OPEN;
        return balance >= cost ? Enums.RowClick.BUY : Enums.RowClick.NOTHING;
    }

    /** A tier's number as a book writes it; numbers past 39 stay as digits. */
    public static String roman(int number) {
        if (number < 1 || number > 39) return Integer.toString(number);
        String[] ones = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};
        return "X".repeat(number / 10) + ones[number % 10];
    }

    /** Whether a story that stores income has no room left. */
    public static boolean full(long stored, long capacity) {
        return capacity > 0 && stored >= capacity;
    }

    /** The same wait in the largest unit that keeps the number short. */
    public static SpanEntity span(long minutes) {
        if (minutes <= Constants.Income.LONGEST_IN_MINUTES) {
            return new SpanEntity(minutes, Enums.SpanUnit.MINUTES);
        }
        long hours = divideUp(minutes, 60);
        if (hours <= Constants.Income.LONGEST_IN_HOURS)
            return new SpanEntity(hours, Enums.SpanUnit.HOURS);
        return new SpanEntity(divideUp(hours, 24), Enums.SpanUnit.DAYS);
    }

    /** A quotient of positive numbers, rounded up without overflow. */
    private static long divideUp(long a, long b) {
        return a / b + (a % b == 0 ? 0 : 1);
    }
}
