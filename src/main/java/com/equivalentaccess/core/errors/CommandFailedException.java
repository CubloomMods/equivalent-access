package com.equivalentaccess.core.errors;

/** A console command that failed or did nothing. */
public final class CommandFailedException extends Exception {
    /** Required of a serializable class; never read. */
    private static final long serialVersionUID = 1L;

    /** Says which command failed and how. */
    public CommandFailedException(String message) {
        super(message);
    }
}
