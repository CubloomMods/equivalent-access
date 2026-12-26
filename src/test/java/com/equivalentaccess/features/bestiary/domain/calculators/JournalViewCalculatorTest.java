package com.equivalentaccess.features.bestiary.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.features.bestiary.domain.entities.ProgressEntity;
import com.equivalentaccess.features.bestiary.domain.entities.StandingEntity;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link JournalViewCalculator}. */
class JournalViewCalculatorTest {
    /** Met creatures at different stages of their seals. */
    private static final List<JournalRowEntity> KNOWN =
            List.of(
                    new JournalRowEntity("minecraft:zombie", new ProgressEntity(14, 0), 10, true),
                    new JournalRowEntity("minecraft:pig", new ProgressEntity(7, 0), 10, true),
                    new JournalRowEntity("other:spider", new ProgressEntity(4, 0), 10, true),
                    new JournalRowEntity(
                            "minecraft:ender_dragon", new ProgressEntity(1, 0), 10, false),
                    new JournalRowEntity("minecraft:cow", new ProgressEntity(0, 2), 10, true));

    /** The ids listed for a search and filter. */
    private static List<String> ids(String query, Enums.JournalFilter filter) {
        return JournalViewCalculator.rows(
                        KNOWN, row -> row.id().substring(row.id().indexOf(':') + 1), query, filter)
                .stream()
                .map(JournalRowEntity::id)
                .toList();
    }

    /** Cases for {@code rows()}. */
    @Nested
    @DisplayName("Method rows() behaves correctly")
    class Rows {
        /** The whole page reads by name. */
        @Test
        void rowsListsEveryKnownCreatureByName() {
            assertEquals(
                    List.of(
                            "minecraft:cow",
                            "minecraft:ender_dragon",
                            "minecraft:pig",
                            "other:spider",
                            "minecraft:zombie"),
                    ids("", Enums.JournalFilter.ALL));
        }

        /** Only unlocked sigils are sealed. */
        @Test
        void rowsKeepsOnlyUnlockedSigilsUnderSealed() {
            assertEquals(List.of("minecraft:zombie"), ids("", Enums.JournalFilter.SEALED));
        }

        /** The nearest to unlocking leads; no sigil and no progress stay out. */
        @Test
        void rowsOrdersTheCloseOnesByHowCloseTheyAre() {
            assertEquals(
                    List.of("minecraft:pig", "other:spider"), ids("", Enums.JournalFilter.CLOSE));
        }

        /** Pinned creatures lead under every filter. */
        @Test
        void rowsPutsPinnedCreaturesFirst() {
            List<JournalRowEntity> known =
                    List.of(
                            new JournalRowEntity("m:ant", new ProgressEntity(1, 0), 10, true),
                            new JournalRowEntity(
                                    "m:zebra",
                                    new ProgressEntity(1, 0),
                                    10,
                                    true,
                                    0,
                                    List.of(),
                                    1,
                                    true,
                                    StandingEntity.NONE));
            for (Enums.JournalFilter filter :
                    List.of(Enums.JournalFilter.ALL, Enums.JournalFilter.CLOSE)) {
                assertEquals(
                        "m:zebra",
                        JournalViewCalculator.rows(known, JournalRowEntity::id, "", filter)
                                .get(0)
                                .id());
            }
        }

        /** Search works by name and by mod. */
        @Test
        void rowsSearchesByNameAndByMod() {
            assertEquals(List.of("other:spider"), ids("SPI", Enums.JournalFilter.ALL));
            assertEquals(List.of("other:spider"), ids("@oth", Enums.JournalFilter.ALL));
        }
    }
}
