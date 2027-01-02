package com.equivalentaccess.shared.platform.commands;

import com.equivalentaccess.core.constants.Constants;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/** {@code /eqa}, a short form of {@code /equivalentaccess} with all that sits under it. */
public final class RootAliasCommand {
    /** Holds functions only: never made. */
    private RootAliasCommand() {}

    /** Points the short form at the root; call once every command has been added to it. */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        CommandNode<CommandSourceStack> root =
                dispatcher.getRoot().getChild(Constants.Command.ROOT);
        if (root != null) {
            dispatcher.register(Commands.literal(Constants.Command.ALIAS).redirect(root));
        }
    }
}
