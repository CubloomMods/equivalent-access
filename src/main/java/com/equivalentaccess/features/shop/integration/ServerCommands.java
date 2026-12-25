package com.equivalentaccess.features.shop.integration;

import com.equivalentaccess.features.shop.domain.Placeholders;
import com.equivalentaccess.features.shop.domain.PurchaseFlow;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

/**
 * Runs a shop entry's commands as the buyer, with full permission (the pack maker wrote them; the
 * player never types them).
 */
final class ServerCommands implements PurchaseFlow.CommandRunner {
    private final ServerPlayer player;

    ServerCommands(ServerPlayer player) {
        this.player = player;
    }

    @Override
    public void run(String command) throws PurchaseFlow.CommandFailed {
        CommandSourceStack source = player.createCommandSourceStack().withPermission(4);
        try {
            int result =
                    player.server
                            .getCommands()
                            .getDispatcher()
                            .execute(
                                    Placeholders.fill(command, player.getGameProfile().getName()),
                                    source);
            if (result <= 0)
                throw new PurchaseFlow.CommandFailed(
                        "'" + command + "' did nothing (result " + result + ")");
        } catch (CommandSyntaxException ex) {
            throw new PurchaseFlow.CommandFailed("'" + command + "': " + ex.getMessage());
        }
    }
}
