package com.equivalentaccess.shared.config.commands;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.equivalentaccess.shared.platform.commands.RootCommand;
import com.mojang.brigadier.CommandDispatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** {@code /equivalentaccess check}: everything that does not work in the files and datapacks. */
public final class ConfigCheckCommand {
    /** The files to look at. */
    private final ConfigSourcesService sources;

    /** What only a running game can find wrong, one finder for each feature. */
    private final List<Function<CommandSourceStack, List<String>>> finders;

    /** Checks the files of {@code sources}, then asks each of the {@code finders}. */
    public ConfigCheckCommand(
            ConfigSourcesService sources,
            List<Function<CommandSourceStack, List<String>>> finders) {
        this.sources = sources;
        this.finders = List.copyOf(finders);
    }

    /** Adds the subcommand whenever commands are made. */
    public void register() {
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, e -> add(e.getDispatcher()));
    }

    /** Adds {@code check} under the mod's command. */
    private void add(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                RootCommand.literal()
                        .then(
                                Commands.literal("check")
                                        .requires(RootCommand::isOperator)
                                        .executes(c -> run(c.getSource()))));
    }

    /** Lists the problems, or says there are none. */
    private int run(CommandSourceStack source) {
        List<String> problems = new ArrayList<>(sources.problems());
        for (Function<CommandSourceStack, List<String>> finder : finders) {
            // pack content is read here and must not stop the server
            try {
                problems.addAll(finder.apply(source));
            } catch (RuntimeException ex) {
                Constants.Mod.LOG.error("A check of the config files failed", ex);
                problems.add("a check failed, see the server log");
            }
        }
        problems.stream()
                .limit(Constants.Config.MOST_PROBLEMS_SHOWN)
                .forEach(p -> source.sendFailure(Component.literal(p)));
        int hidden = problems.size() - Constants.Config.MOST_PROBLEMS_SHOWN;
        if (hidden > 0) {
            // the chat shows only the first, so the whole list goes where it can be read
            problems.forEach(problem -> Constants.Mod.LOG.warn("Check: {}", problem));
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
