package com.equivalentaccess.features.bestiary.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link DropLines}. */
class DropLinesTest {
    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        /** Likeliest first, unseen ones unnamed, and seen extras at the end. */
        @Test
        void ofHidesUnseenDropsAndAddsSeenExtras() {
            List<DropLine> lines =
                    DropLines.of(
                            Map.of("m:rare", 0.05, "m:often", 0.5, "m:some", 0.1),
                            List.of("m:often", "m:sword"));

            assertEquals(
                    List.of(
                            new DropLine(Optional.of("m:often"), Enums.DropRarity.COMMON),
                            new DropLine(Optional.empty(), Enums.DropRarity.UNCOMMON),
                            new DropLine(Optional.empty(), Enums.DropRarity.RARE),
                            new DropLine(Optional.of("m:sword"), Enums.DropRarity.RARE)),
                    lines);
        }
    }
}
