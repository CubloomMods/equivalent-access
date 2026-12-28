package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.equivalentaccess.shared.config.models.ReportingModel;
import java.util.List;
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

    /**
     * What does not work in the source, each line naming its file: that it cannot be read, or what
     * its model left out.
     */
    default List<String> problems() {
        try {
            M model = read();
            if (!(model instanceof ReportingModel reporting)) return List.of();
            return reporting.problems().stream().map(p -> name() + ": " + p).toList();
        } catch (ConfigException ex) {
            return List.of(name() + ": " + reason(ex));
        }
    }

    /** The innermost message of a failure, which says what is wrong. */
    static String reason(Throwable failure) {
        Throwable cause = failure;
        while (cause.getCause() != null) cause = cause.getCause();
        return String.valueOf(cause.getMessage());
    }

    /** Whether reading it is worth a log line; not while it is only allowed to be there. */
    default boolean announces() {
        return true;
    }
}
