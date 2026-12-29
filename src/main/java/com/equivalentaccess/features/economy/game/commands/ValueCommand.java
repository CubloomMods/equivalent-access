package com.equivalentaccess.features.economy.game.commands;

import com.equivalentaccess.features.economy.domain.repositories.OverrideRepository;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.shared.platform.commands.RootCommand;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

/** {@code /equivalentaccess value set|reset|remove|learns}, for pack makers and operators. */
public final class ValueCommand {
    /** The pack's value changes. */
    private final OverrideRepository overrides;

    /** Changes values in {@code overrides}. */
    public ValueCommand(OverrideRepository overrides) {
        this.overrides = overrides;
    }

    /** Adds the value subcommands. */
    public void register(
            CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(
                RootCommand.literal()
                        .then(
                                Commands.literal("value")
                                        .then(
                                                Commands.literal("set")
                                                        .then(item(context).then(amount())))
                                        .then(
                                                Commands.literal("reset")
                                                        .then(
                                                                item(context)
                                                                        .executes(c ->
                                                                                run(
                                                                                        c,
                                                                                        Optional
                                                                                                .empty(),
                                                                                        "value_reset"))))
                                        .then(Commands.literal("learns").then(learns(context)))
                                        .then(
                                                Commands.literal("remove")
                                                        .then(
                                                                item(context)
                                                                        .executes(c ->
                                                                                run(
                                                                                        c,
                                                                                        Optional.of(
                                                                                                0L),
                                                                                        "value_removed"))))));
    }

    /** {@code learns <item>}, then another item or {@code nothing}. */
    private RequiredArgumentBuilder<CommandSourceStack, Holder.Reference<Item>> learns(
            CommandBuildContext context) {
        return item(context)
                .then(Commands.literal("nothing").executes(c -> teach(c, Optional.empty())))
                .then(
                        Commands.argument(
                                        "target",
                                        ResourceArgument.resource(context, Registries.ITEM))
                                .executes(c -> teach(c, Optional.of(id(c, "target")))));
    }

    /** Writes what a sale of the item teaches and says so. */
    private int teach(CommandContext<CommandSourceStack> context, Optional<String> target)
            throws CommandSyntaxException {
        String id = id(context, "item");
        CommandSourceStack source = context.getSource();
        if (overrides.teach(id, target).isPresent()) {
            source.sendFailure(
                    Component.translatable("message.equivalent_access.value_file_broken"));
            return 0;
        }
        source.sendSuccess(
                () ->
                        Component.translatable(
                                "message.equivalent_access."
                                        + (target.isPresent() ? "value_learns" : "value_no_learns"),
                                id,
                                target.orElse("")),
                true);
        return 1;
    }

    /** The id of an item argument. */
    private static String id(CommandContext<CommandSourceStack> context, String name)
            throws CommandSyntaxException {
        return ResourceArgument.getResource(context, name, Registries.ITEM)
                .key()
                .location()
                .toString();
    }

    /** The item argument of a subcommand. */
    private static RequiredArgumentBuilder<CommandSourceStack, Holder.Reference<Item>> item(
            CommandBuildContext context) {
        return Commands.argument("item", ResourceArgument.resource(context, Registries.ITEM));
    }

    /** The price argument of the set subcommand. */
    private RequiredArgumentBuilder<CommandSourceStack, Long> amount() {
        return Commands.argument("value", LongArgumentType.longArg(1))
                .executes(c ->
                        run(c, Optional.of(LongArgumentType.getLong(c, "value")), "value_set"));
    }

    /** Applies the change and says how it went. */
    private int run(CommandContext<CommandSourceStack> context, Optional<Long> value, String done)
            throws CommandSyntaxException {
        String id = id(context, "item");
        CommandSourceStack source = context.getSource();
        if (overrides.change(id, value).isPresent()) {
            source.sendFailure(
                    Component.translatable("message.equivalent_access.value_file_broken"));
            return 0;
        }
        source.sendSuccess(
                () ->
                        Component.translatable(
                                "message.equivalent_access." + done,
                                id,
                                CoinLabelsFormatter.readable(value.orElse(0L))),
                true);
        return 1;
    }
}
