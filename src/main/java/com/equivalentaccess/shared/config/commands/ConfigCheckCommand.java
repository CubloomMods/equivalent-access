package com.equivalentaccess.shared.config.commands;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.mojang.brigadier.CommandDispatcher;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** {@code /equivalentaccess check}: what does not work in the config files and datapacks. */
public final class ConfigCheckCommand {
    /** The files to look at. */
    private final ConfigSourcesService sources;

    /** Checks the files of {@code sources}. */
    public ConfigCheckCommand(ConfigSourcesService sources) {
        this.sources = sources;
    }

    /** Adds the subcommand whenever commands are made. */
    public void register() {
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, e -> add(e.getDispatcher()));
    }

    /** Adds {@code check} under the mod's command. */
    private void add(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("equivalentaccess")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.literal("check").executes(c -> run(c.getSource()))));
    }

    /** Lists the problems, or says there are none. */
    private int run(CommandSourceStack source) {
        List<String> problems = sources.problems();
        problems.stream()
                .limit(Constants.Config.MOST_PROBLEMS_SHOWN)
                .forEach(p -> source.sendFailure(Component.literal(p)));
        int hidden = problems.size() - Constants.Config.MOST_PROBLEMS_SHOWN;
        if (hidden > 0) {
            source.sendFailure(
                    Component.translatable("command.equivalent_access.check_more", hidden));
        }
        source.sendSuccess(
                () ->
                        Component.translatable(
                                "command.equivalent_access.check_done", problems.size()),
                false);
        return problems.isEmpty() ? 1 : 0;
    }
}
