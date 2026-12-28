package com.equivalentaccess.features.economy.domain.usecases;

import com.equivalentaccess.features.economy.domain.entities.RequirementEntity;
import com.equivalentaccess.features.economy.domain.gateways.CommandGateway;
import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import java.util.List;
import java.util.function.Supplier;

/**
 * Commands to run and what must hold afterwards. {@code after} reads the player's data again, to
 * see what the commands changed.
 */
public record RunVerifiedCommandsParams(
        String what,
        List<String> commands,
        List<RequirementEntity> verify,
        CommandGateway runner,
        Supplier<FactGateway> after) {
    /** Keeps its own copies of the lists. */
    public RunVerifiedCommandsParams {
        commands = List.copyOf(commands);
        verify = List.copyOf(verify);
    }
}
