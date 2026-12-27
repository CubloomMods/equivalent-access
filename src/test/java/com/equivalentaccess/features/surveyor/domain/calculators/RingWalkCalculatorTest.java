package com.equivalentaccess.features.surveyor.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.surveyor.domain.entities.CellEntity;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RingWalkCalculator}. */
class RingWalkCalculatorTest {
    /** Cases for {@code ring()}. */
    @Nested
    @DisplayName("Method ring() behaves correctly")
    class Ring {
        /** The search starts in its own cell. */
        @Test
        void ringZeroIsTheMiddle() {
            assertEquals(List.of(new CellEntity(0, 0)), RingWalkCalculator.ring(0));
        }

        /** Each ring is the edge of a square, each cell once. */
        @Test
        void ringHoldsEveryEdgeCellOnce() {
            List<CellEntity> cells = RingWalkCalculator.ring(3);

            assertEquals(24, cells.size());
            assertEquals(24, cells.stream().distinct().count());
            assertTrue(
                    cells.stream().allMatch(c -> Math.max(Math.abs(c.x()), Math.abs(c.z())) == 3));
        }
    }
}
