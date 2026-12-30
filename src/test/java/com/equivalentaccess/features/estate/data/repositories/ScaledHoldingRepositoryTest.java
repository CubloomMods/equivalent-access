package com.equivalentaccess.features.estate.data.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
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
