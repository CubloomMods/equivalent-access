package com.equivalentaccess.shared.config.exceptions;

/** A config file or folder that cannot be read or does not hold what it should. */
public final class ConfigException extends Exception {
    /** Required of a serializable class; never read. */
    private static final long serialVersionUID = 1L;

    /** Says what could not be read and why. */
    public ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
