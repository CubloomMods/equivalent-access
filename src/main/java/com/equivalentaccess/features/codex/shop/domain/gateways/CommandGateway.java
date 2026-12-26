package com.equivalentaccess.features.codex.shop.domain.gateways;

import com.equivalentaccess.core.errors.CommandFailedException;

/** Runs one console command as the buyer. */
public interface CommandGateway {
    /**
     * Runs a command.
     *
     * @throws CommandFailedException when it fails or does nothing
     */
    void run(String command) throws CommandFailedException;
}
