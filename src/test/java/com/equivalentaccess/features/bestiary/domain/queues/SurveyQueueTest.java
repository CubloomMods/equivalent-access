package com.equivalentaccess.features.bestiary.domain.queues;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SurveyQueue}. */
class SurveyQueueTest {
    /** Takes every creature off the queue, in order. */
    private static List<String> drain(SurveyQueue queue) {
        List<String> taken = new ArrayList<>();
        for (var id = queue.next(); id.isPresent(); id = queue.next()) taken.add(id.get());
        return taken;
    }

    /** Cases for {@code want()}. */
    @Nested
    @DisplayName("Method want() behaves correctly")
    class Want {
        /** Turns are kept and nothing waits twice. */
        @Test
        void wantKeepsTheOrderWithoutRepeats() {
            SurveyQueue queue = new SurveyQueue();
            List.of("a", "b", "a").forEach(queue::want);

            assertEquals(List.of("a", "b"), drain(queue));
        }
    }

    /** Cases for {@code first()}. */
    @Nested
    @DisplayName("Method first() behaves correctly")
    class First {
        /** A waiting one moves up, a new one goes ahead, and neither is learned twice. */
        @Test
        void firstPutsTheCreatureInFront() {
            SurveyQueue queue = new SurveyQueue();
            List.of("a", "b", "c").forEach(queue::want);

            queue.first("c");
            queue.first("d");

            assertEquals(List.of("d", "c", "a", "b"), drain(queue));
        }
    }
}
