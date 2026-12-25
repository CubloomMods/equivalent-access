package com.equivalentaccess.shared.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ReloadingConfig}. */
class ReloadingConfigTest {
    private static final class FakeSource implements ConfigSource<String> {
        private long stamp = 1;
        private String content = "first";
        private boolean broken;
        private int looks;

        /** Test double name. */
        @Override
        public String name() {
            return "fake";
        }

        /** Test double: counts each look. */
        @Override
        public OptionalLong stamp() {
            looks++;
            return stamp < 0 ? OptionalLong.empty() : OptionalLong.of(stamp);
        }

        /** Test double: the content, or a failure when broken. */
        @Override
        public String read() throws ConfigException {
            if (broken) throw new ConfigException("broken", new IllegalStateException());
            return content;
        }
    }

    private final FakeSource source = new FakeSource();
    private final AtomicLong clock = new AtomicLong();
    private final ReloadingConfig<String, String> config =
            new ReloadingConfig<>(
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
