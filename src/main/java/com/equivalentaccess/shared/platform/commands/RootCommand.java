package com.equivalentaccess.shared.platform.commands;

import com.equivalentaccess.core.constants.Constants;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/** {@code /equivalentaccess}, under which every command of the mod sits, for operators only. */
public final class RootCommand {
    /** Holds functions only: never made. */
    private RootCommand() {}

    /** The root for one command's subcommands; the game merges them into one tree. */
    public static LiteralArgumentBuilder<CommandSourceStack> literal() {
        return Commands.literal(Constants.Command.ROOT)
                .requires(s -> s.hasPermission(Constants.Command.PERMISSION));
    }
}
