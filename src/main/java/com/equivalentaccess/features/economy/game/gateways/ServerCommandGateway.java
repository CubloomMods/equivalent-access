package com.equivalentaccess.features.economy.game.gateways;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.errors.CommandFailedException;
import com.equivalentaccess.features.economy.domain.gateways.CommandGateway;
import com.equivalentaccess.shared.text.formatters.PlaceholderFormatter;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

/** Runs a purchase's commands as the buyer, with full permission: the pack maker wrote them. */
public final class ServerCommandGateway implements CommandGateway {
    /** The buyer the commands run as. */
    private final ServerPlayer player;

    /** Runs commands as this player. */
    public ServerCommandGateway(ServerPlayer player) {
        this.player = player;
    }

    /** A syntax error, a result of 0 or a throwing command all count as failure. */
    @Override
    public void run(String command) throws CommandFailedException {
        // quiet: the mod says what was bought; a command's own messages, such as say, still show
        CommandSourceStack source =
                player.createCommandSourceStack().withPermission(4).withSuppressedOutput();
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
