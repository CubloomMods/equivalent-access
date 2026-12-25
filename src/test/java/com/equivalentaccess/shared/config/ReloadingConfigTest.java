package com.equivalentaccess.shared.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ReloadingConfigTest {
    private static final class FakeSource implements ConfigSource<String> {
        private long stamp = 1;
        private String content = "first";
        private boolean broken;
        private int looks;

        @Override
        public String name() {
            return "fake";
        }

        @Override
        public OptionalLong stamp() {
            looks++;
            return stamp < 0 ? OptionalLong.empty() : OptionalLong.of(stamp);
        }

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

    @Nested
    @DisplayName("Method get() behaves correctly")
    class Get {
        @Test
        void getReturnsTheMappedContent() {
            assertEquals("FIRST", config.get());
        }

        @Test
        void getDoesNotLookAgainWithinASecond() {
            config.get();
            source.stamp = 2;
            source.content = "second";
            clock.set(999);

            assertEquals("FIRST", config.get());
            assertEquals(1, source.looks);
        }

        @Test
        void getReadsAChangedSourceAfterASecond() {
            config.get();
            source.stamp = 2;
            source.content = "second";
            clock.set(1_000);

            assertEquals("SECOND", config.get());
        }

        @Test
        void getKeepsThePreviousValueWhenTheSourceBreaks() {
            config.get();
            source.stamp = 2;
            source.broken = true;
            clock.set(1_000);

            assertEquals("FIRST", config.get());
        }

        @Test
        void getDoesNotReadAgainWhenTheStampIsUnchanged() {
            config.get();
            source.content = "second";
            clock.set(1_000);

            assertEquals("FIRST", config.get());
        }

        @Test
        void getReadsAgainAfterABrokenReadIsRepaired() {
            source.broken = true;
            config.get();
            source.broken = false;
            clock.set(1_000);

            assertEquals("FIRST", config.get());
        }

        @Test
        void getReturnsTheInitialValueWhenThereIsNothingToRead() {
            source.stamp = -1;

            assertEquals("", config.get());
        }
    }
}
