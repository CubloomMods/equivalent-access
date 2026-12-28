package com.equivalentaccess.shared.config.caches;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.shared.config.datasources.FakeSource;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ReloadingConfigCache}. */
class ReloadingConfigCacheTest {

    /** The source the test changes. */
    private final FakeSource source = new FakeSource();

    /** The clock the config reads. */
    private final AtomicLong clock = new AtomicLong();

    /** Keeps the source's text in capitals. */
    private final ReloadingConfigCache<String, String> config =
            new ReloadingConfigCache<>(
                    source, s -> s.toUpperCase(java.util.Locale.ROOT), "", clock::get);

    /** Cases for {@code get()}. */
    @Nested
    @DisplayName("Method get() behaves correctly")
    class Get {
        /** Callers see the mapped value, never the model. */
        @Test
        void getReturnsTheMappedContent() {
            assertEquals("FIRST", config.get());
        }

        /** The disk is not touched on every tick. */
        @Test
        void getDoesNotLookAgainWithinASecond() {
            config.get();
            source.stamp = 2;
            source.content = "second";
            clock.set(999);

            assertEquals("FIRST", config.get());
            assertEquals(1, source.looks);
        }

        /** Pack makers rely on reloading without a restart. */
        @Test
        void getReadsAChangedSourceAfterASecond() {
            config.get();
            source.stamp = 2;
            source.content = "second";
            clock.set(1_000);

            assertEquals("SECOND", config.get());
        }

        /** Prices are worked out right after a datapack load, within the second. */
        @Test
        void getLooksAtOnceAfterANewGeneration() {
            config.get();
            source.generation = 1;
            source.stamp = 2;
            source.content = "second";

            assertEquals("SECOND", config.get());
        }

        /** A half-saved file must not empty the pack. */
        @Test
        void getKeepsThePreviousValueWhenTheSourceBreaks() {
            config.get();
            source.stamp = 2;
            source.broken = true;
            clock.set(1_000);

            assertEquals("FIRST", config.get());
        }

        /** Parsing again would be wasted work. */
        @Test
        void getDoesNotReadAgainWhenTheStampIsUnchanged() {
            config.get();
            source.content = "second";
            clock.set(1_000);

            assertEquals("FIRST", config.get());
        }

        /** A failed read must not be remembered as read. */
        @Test
        void getReadsAgainAfterABrokenReadIsRepaired() {
            source.broken = true;
            config.get();
            source.broken = false;
            clock.set(1_000);

            assertEquals("FIRST", config.get());
        }

        /** Features work before any file exists. */
        @Test
        void getReturnsTheInitialValueWhenThereIsNothingToRead() {
            source.stamp = -1;

            assertEquals("", config.get());
        }
    }
}
