package com.equivalentaccess.shared.caches;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Remembers computed values up to a limit; the one unused for longest goes first. Not thread-safe.
 *
 * @param <K> what a value is looked up by
 * @param <V> the value
 */
public final class BoundedCache<K, V> {
    /** The kept values, least recently used first. */
    private final Map<K, V> values;

    /** Keeps at most {@code limit} values. */
    public BoundedCache(int limit) {
        this.values =
                new LinkedHashMap<>(16, 0.75f, true) {
                    /** Required of a serializable class; never read. */
                    private static final long serialVersionUID = 1L;

                    /** Drops the value unused for longest once there are too many. */
                    @Override
                    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                        return size() > limit;
                    }
                };
    }

    /** Remembers a value in place of whatever was there. */
    public void put(K key, V value) {
        values.put(key, value);
    }

    /** The remembered value, computed with {@code compute} when there is none. */
    public V get(K key, Function<K, V> compute) {
        return values.computeIfAbsent(key, compute);
    }
}
