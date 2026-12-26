package com.equivalentaccess.features.income.domain;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalLong;

/** The sums the Estate page shows next to what the server told it. */
public final class EstateView {
    /** Only the static sums are used. */
    private EstateView() {}

    /**
     * Whole minutes, rounded up, for {@code perMinute} to add up to {@code copper}; empty when it
     * never does. Nothing to wait for is 0.
     */
    public static OptionalLong minutesFor(long copper, long perMinute) {
        if (copper <= 0) return OptionalLong.of(0);
        if (perMinute <= 0) return OptionalLong.empty();
        return OptionalLong.of(divideUp(copper, perMinute));
    }

    /**
     * The holdings with something waiting, largest first. Past {@code most} of them the rest come
     * as one last share without a name.
     */
    public static List<Share> shares(List<Share> waiting, int most) {
        List<Share> sorted =
                waiting.stream()
                        .filter(s -> s.copper() > 0)
                        .sorted(Comparator.comparingLong(Share::copper).reversed())
                        .toList();
        if (sorted.size() <= most) return sorted;
        List<Share> shown = new ArrayList<>(sorted.subList(0, most));
        long rest =
                sorted.stream()
                        .skip(most)
                        .mapToLong(Share::copper)
                        .reduce(0, (a, b) -> Math.min(a + b, Constants.Income.MOST_COPPER));
        shown.add(new Share("", rest));
        return shown;
    }

    /** What clicking a holding does: only an owned one has a page, and the first is bought. */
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

    /** Whether a holding that stores income has no room left. */
    public static boolean full(long stored, long capacity) {
        return capacity > 0 && stored >= capacity;
    }

    /** The same wait in the largest unit that keeps the number short. */
    public static Span span(long minutes) {
        if (minutes <= Constants.Income.LONGEST_IN_MINUTES) {
            return new Span(minutes, Enums.SpanUnit.MINUTES);
        }
        long hours = divideUp(minutes, 60);
        if (hours <= Constants.Income.LONGEST_IN_HOURS)
            return new Span(hours, Enums.SpanUnit.HOURS);
        return new Span(divideUp(hours, 24), Enums.SpanUnit.DAYS);
    }

    /** A quotient of positive numbers, rounded up without overflow. */
    private static long divideUp(long a, long b) {
        return a / b + (a % b == 0 ? 0 : 1);
    }
}
