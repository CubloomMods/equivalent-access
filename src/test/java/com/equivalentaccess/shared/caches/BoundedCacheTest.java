package com.equivalentaccess.shared.caches;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BoundedCache}. */
class BoundedCacheTest {
    /** A cache of two. */
    private final BoundedCache<String, Integer> cache = new BoundedCache<>(2);

    /** The keys that had to be worked out. */
    private final List<String> computed = new ArrayList<>();

    /** Reads a key, noting when it was computed. */
    private int get(String key) {
        return cache.get(
                key,
                k -> {
                    computed.add(k);
                    return k.length();
                });
    }

    /** Cases for {@code get()}. */
    @Nested
    @DisplayName("Method get() behaves correctly")
    class GetCalls {
        /** The point of the cache is not to do the work again. */
        @Test
        void getComputesAKnownKeyOnce() {
            get("a");

            assertEquals(1, get("a"));
            assertEquals(List.of("a"), computed);
        }

        /** The cache must not grow without end, and keeps what is still in use. */
        @Test
        void getForgetsTheKeyUnusedForLongest() {
            get("a");
            get("b");
            get("a");
            get("c");
            get("a");
            get("b");

            assertEquals(List.of("a", "b", "c", "b"), computed);
        }
    }
}
