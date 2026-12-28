package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.util.OptionalLong;

/**
 * One external source of configuration.
 *
 * @param <M> the model the source holds
 */
public interface ConfigDataSource<M> {
    /** What the source is called in log messages. */
    String name();

    /**
     * A number that changes whenever the content changes, or empty when there is nothing to read.
     *
     * @throws ConfigException when the source cannot be looked at
     */
    OptionalLong stamp() throws ConfigException;

    /**
     * Reads the current content.
     *
     * @throws ConfigException when it cannot be read or parsed
     */
    M read() throws ConfigException;

    /** A number that costs nothing to ask; when it changes the source is looked at at once. */
    default long generation() {
        return 0;
    }

    /** Whether reading it is worth a log line; not while it is only allowed to be there. */
    default boolean announces() {
        return true;
    }
}
