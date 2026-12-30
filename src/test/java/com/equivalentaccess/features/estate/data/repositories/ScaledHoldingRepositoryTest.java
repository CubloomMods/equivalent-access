package com.equivalentaccess.features.estate.data.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ScaledHoldingRepository}. */
class ScaledHoldingRepositoryTest {
    /** One holding that earns {@code income} a minute. */
    private static List<HoldingEntity> earning(long income) {
        return List.of(new HoldingEntity("farm", "Farm", "minecraft:wheat", 10, income, 1.5));
    }

    /** What that holding earns at a generator income. */
    private static long income(long income, int percent) {
        List<HoldingEntity> set = earning(income);
        return new ScaledHoldingRepository(() -> set, () -> percent).all().get(0).incomePerMinute();
    }

    /** Cases for {@code all()}. */
    @Nested
    @DisplayName("Method all() behaves correctly")
    class All {
        /** None, half and double. */
        @Test
        void allWithAGeneratorIncomeScalesTheIncome() {
            assertEquals(0, income(40, 0));
            assertEquals(20, income(40, 50));
            assertEquals(80, income(40, 200));
        }

        /** At 100 the pack's own list is handed on. */
        @Test
        void allAtAHundredPercentReturnsThePacksList() {
            List<HoldingEntity> set = earning(40);

            assertSame(set, new ScaledHoldingRepository(() -> set, () -> 100).all());
        }

        /** Nothing stays nothing, and 0 percent stops even a small holding. */
        @Test
        void allWithNothingToScaleEarnsNothing() {
            assertEquals(0, income(0, 200));
            assertEquals(0, income(1, 0));
        }

        /** An edited pack file is scaled again at the same percentage. */
        @Test
        void allWithAChangedPackScalesTheNewList() {
            AtomicReference<List<HoldingEntity>> set = new AtomicReference<>(earning(40));
            ScaledHoldingRepository scaled = new ScaledHoldingRepository(set::get, () -> 200);
            scaled.all();

            set.set(earning(10));

            assertEquals(20, scaled.all().get(0).incomePerMinute());
        }

        /** A small holding does not stop earning through rounding. */
        @Test
        void allWithASmallIncomeKeepsItAtOne() {
            assertEquals(1, income(1, 50));
        }

        /** The answer is made again only when the percentage changes. */
        @Test
        void allWithTheSameInputsReturnsTheSameList() {
            List<HoldingEntity> set = earning(40);
            AtomicInteger percent = new AtomicInteger(50);
            ScaledHoldingRepository scaled = new ScaledHoldingRepository(() -> set, percent::get);

            List<HoldingEntity> first = scaled.all();
            assertSame(first, scaled.all());

            percent.set(200);
            assertEquals(80, scaled.all().get(0).incomePerMinute());
        }
    }
}
