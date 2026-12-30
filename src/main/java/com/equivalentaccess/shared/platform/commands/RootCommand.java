package com.equivalentaccess.shared.platform.commands;

import com.equivalentaccess.core.constants.Constants;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/**
 * {@code /equivalentaccess}, under which every command of the mod sits. The root is open to all, so
 * each subcommand that is not for players must require {@link #isOperator}.
 */
public final class RootCommand {
    /** Holds functions only: never made. */
    private RootCommand() {}

    /** The root for one command's subcommands; the game merges them into one tree. */
    public static LiteralArgumentBuilder<CommandSourceStack> literal() {
        return Commands.literal(Constants.Command.ROOT);
    }

    /** Whether the sender is an operator. */
    public static boolean isOperator(CommandSourceStack source) {
        return source.hasPermission(Constants.Command.PERMISSION);
    }
}
