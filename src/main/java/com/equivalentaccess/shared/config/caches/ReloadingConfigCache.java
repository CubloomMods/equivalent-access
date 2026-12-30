package com.equivalentaccess.shared.config.caches;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.datasources.ConfigDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.util.OptionalLong;
import java.util.function.Function;
import java.util.function.LongSupplier;

/**
 * The last good content of a source, read again after the source changes. The source is looked at
 * no more than once a second, however often the value is asked for.
 *
 * @param <M> the model the source holds
 * @param <E> what the model is turned into
 */
public final class ReloadingConfigCache<M, E> {
    /** Where the settings come from. */
    private final ConfigDataSource<M> source;

    /** Turns what was read into what is used. */
    private final Function<M, E> mapper;

    /** Milliseconds, to limit how often the source is looked at. */
    private final LongSupplier clock;

    /** The source's generation when it was last looked at. */
    private long generation;

    /** The last good value. */
    private E value;

    /** The source's stamp when it was last read. */
    private long stamp = Long.MIN_VALUE;

    /** When the source was last looked at. */
    private long lookedAt = Long.MIN_VALUE;

    /** Holds {@code initial} until the source has been read once. */
    public ReloadingConfigCache(
            ConfigDataSource<M> source, Function<M, E> mapper, E initial, LongSupplier clock) {
        this.source = source;
        this.mapper = mapper;
        this.value = initial;
        this.clock = clock;
    }

    /** Looks at the source again at the next ask, for after the mod itself wrote to it. */
    public synchronized void expire() {
        lookedAt = Long.MIN_VALUE;
    }

    /** The current value; a source that cannot be read leaves the previous one in place. */
    public synchronized E get() {
        long now = clock.getAsLong();
        long loaded = source.generation();
        if (lookedAt != Long.MIN_VALUE
                && now - lookedAt < Constants.Config.LOOK_MILLIS
                && loaded == generation) return value;
        generation = loaded;
        lookedAt = now;
        try {
            OptionalLong current = source.stamp();
            if (current.isPresent() && current.getAsLong() != stamp) {
                value = mapper.apply(source.read());
                stamp = current.getAsLong();
                if (source.announces()) Constants.Mod.LOG.info("Loaded {}", source.name());
            }
        } catch (ConfigException ex) {
            Constants.Mod.LOG.error(
                    "Could not read {}; keeping previous values", source.name(), ex);
        }
        return value;
    }
}
