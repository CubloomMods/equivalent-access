package com.equivalentaccess.features.codex.shop.domain;

import com.equivalentaccess.core.errors.CommandFailedException;

/** Runs one console command as the buyer. */
public interface CommandRunner {
    /**
     * Runs a command.
     *
     * @throws CommandFailedException when it fails or does nothing
     */
    void run(String command) throws CommandFailedException;
}
