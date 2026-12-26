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
    /** What each sellable item pays. */
    private static final Map<String, Long> PRICES =
            Map.of("m:often", 4L, "m:rare", 100L, "m:sword", 9L);

    /** An item's sale value, if it has one. */
    private static Optional<Long> sells(String item) {
        return Optional.ofNullable(PRICES.get(item));
    }

    /** A creature with a common, a rare and a certain drop. */
    private static final SigilOffer OFFER =
            new SigilOffer(
                    1,
                    Map.of("m:often", 0.5, "m:rare", 0.05),
                    Map.of("m:often", 1.5, "m:rare", 0.05));

    /** A drop the player has not had, under this setting. */
    private static DropLine unseen(Enums.UnseenDrops mode) {
        return DropLines.of(OFFER, List.of("m:often"), mode, DropLinesTest::sells).get(1);
    }

    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        /** A seen drop tells everything. */
        @Test
        void ofTellsEverythingOfASeenDrop() {
            assertEquals(
                    new DropLine(
                            Optional.of("m:often"),
                            Enums.DropRarity.COMMON,
                            true,
                            Optional.of(0.5),
                            Optional.of(1.5),
                            Optional.of(4L)),
                    DropLines.of(
                                    OFFER,
                                    List.of("m:often"),
                                    Enums.UnseenDrops.SECRET,
                                    DropLinesTest::sells)
                            .get(0));
        }

        /** Each mode gives away only its share, and never the value. */
        @Test
        void ofGivesAwayOnlyWhatTheModeAllows() {
            assertEquals(
                    new DropLine(
                            Optional.empty(),
                            Enums.DropRarity.RARE,
                            false,
                            Optional.empty(),
                            Optional.empty(),
                            Optional.empty()),
                    unseen(Enums.UnseenDrops.SECRET));
            assertEquals(
                    new DropLine(
                            Optional.empty(),
                            Enums.DropRarity.RARE,
                            false,
                            Optional.of(0.05),
                            Optional.empty(),
                            Optional.empty()),
                    unseen(Enums.UnseenDrops.CHANCE));
            assertEquals(
                    new DropLine(
                            Optional.of("m:rare"),
                            Enums.DropRarity.RARE,
                            false,
                            Optional.of(0.05),
                            Optional.empty(),
                            Optional.empty()),
                    unseen(Enums.UnseenDrops.SHOWN));
        }

        /** Gear seen but not in the loot is listed without odds. */
        @Test
        void ofAddsSeenExtrasAtTheEnd() {
            List<DropLine> lines =
                    DropLines.of(
                            OFFER,
                            List.of("m:sword"),
                            Enums.UnseenDrops.CHANCE,
                            DropLinesTest::sells);

            assertEquals(3, lines.size());
            assertEquals(Optional.of("m:sword"), lines.get(2).item());
            assertEquals(Optional.empty(), lines.get(2).chance());
            assertEquals(Optional.of(9L), lines.get(2).value());
        }
    }
}
