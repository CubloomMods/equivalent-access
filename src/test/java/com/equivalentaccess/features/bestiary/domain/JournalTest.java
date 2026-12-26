package com.equivalentaccess.features.bestiary.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Journal}. */
class JournalTest {
    /** One met creature and two unmet ones. */
    private static final Journal JOURNAL =
            new Journal(List.of(new JournalRow("m:a", new Progress(1, 0), 10, true)), 2);

    /** Cases for {@code with()}. */
    @Nested
    @DisplayName("Method with() behaves correctly")
    class With {
        /** A known creature's line is replaced and nothing else moves. */
        @Test
        void withReplacesAKnownRow() {
            JournalRow newer = new JournalRow("m:a", new Progress(2, 0), 10, true);

            assertEquals(new Journal(List.of(newer), 2), JOURNAL.with(newer));
        }

        /** A first kill adds the line and takes one from the unknown. */
        @Test
        void withAddsANewRowFromTheUnknown() {
            Journal grown = JOURNAL.with(new JournalRow("m:b", new Progress(1, 0), 10, true));

            assertEquals(2, grown.known().size());
            assertEquals(1, grown.unknown());
        }
    }

    /** Cases for {@code pinned()}. */
    @Nested
    @DisplayName("Method pinned() behaves correctly")
    class Pinned {
        /** Only the named creature changes. */
        @Test
        void pinnedMarksTheCreature() {
            assertTrue(JOURNAL.pinned("m:a", true).known().get(0).favourite());
            assertEquals(JOURNAL, JOURNAL.pinned("m:z", true));
        }
    }
}
