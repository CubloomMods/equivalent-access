package com.equivalentaccess.features.codex.shop.integration;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.errors.CommandFailedException;
import com.equivalentaccess.features.codex.shop.domain.CommandRunner;
import com.equivalentaccess.shared.text.formatters.PlaceholderFormatter;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

/** Runs a shop entry's commands as the buyer, with full permission: the pack maker wrote them. */
final class ServerCommands implements CommandRunner {
    /** The buyer the commands run as. */
    private final ServerPlayer player;

    /** Runs commands as this player. */
    ServerCommands(ServerPlayer player) {
        this.player = player;
    }

    /** A syntax error, a result of 0 or a throwing command all count as failure. */
    @Override
    public void run(String command) throws CommandFailedException {
        CommandSourceStack source = player.createCommandSourceStack().withPermission(4);
        String filled = PlaceholderFormatter.fill(command, player.getGameProfile().getName());
        try {
            int result = player.server.getCommands().getDispatcher().execute(filled, source);
            if (result <= 0) {
                throw new CommandFailedException(
                        "'" + command + "' did nothing (result " + result + ")");
            }
        } catch (CommandSyntaxException ex) {
            throw new CommandFailedException("'" + command + "': " + ex.getMessage());
        } catch (RuntimeException ex) {
            // The command belongs to another mod: its error fails the purchase, not the server.
            Constants.Mod.LOG.error("Command '{}' threw", command, ex);
            throw new CommandFailedException("'" + command + "' threw");
        }
    }
}
