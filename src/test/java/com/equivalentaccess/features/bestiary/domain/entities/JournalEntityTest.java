package com.equivalentaccess.features.bestiary.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link JournalEntity}. */
class JournalEntityTest {
    /** One met creature and two unmet ones. */
    private static final JournalEntity JOURNAL =
            new JournalEntity(
                    List.of(new JournalRowEntity("m:a", new ProgressEntity(1, 0), 10, true)), 2);

    /** Cases for {@code with()}. */
    @Nested
    @DisplayName("Method with() behaves correctly")
    class With {
        /** A known creature's line is replaced and nothing else moves. */
        @Test
        void withReplacesAKnownRow() {
            JournalRowEntity newer =
                    new JournalRowEntity("m:a", new ProgressEntity(2, 0), 10, true);

            assertEquals(new JournalEntity(List.of(newer), 2), JOURNAL.with(newer));
        }

        /** A first kill adds the line and takes one from the unknown. */
        @Test
        void withAddsANewRowFromTheUnknown() {
            JournalEntity grown =
                    JOURNAL.with(new JournalRowEntity("m:b", new ProgressEntity(1, 0), 10, true));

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
