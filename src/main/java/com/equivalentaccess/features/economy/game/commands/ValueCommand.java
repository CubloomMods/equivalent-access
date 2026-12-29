package com.equivalentaccess.features.economy.game.commands;

import com.equivalentaccess.features.economy.domain.usecases.ChangeValueParams;
import com.equivalentaccess.features.economy.domain.usecases.ChangeValueUseCase;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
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

/** {@code /equivalentaccess value set|reset|remove <item>}, for pack makers and operators. */
public final class ValueCommand {
    /** Changes a pack's value of an item. */
    private final ChangeValueUseCase change;

    /** Changes values through {@code change}. */
    public ValueCommand(ChangeValueUseCase change) {
        this.change = change;
    }

    /** Adds the value subcommands. */
    public void register(
            CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(
                Commands.literal("equivalentaccess")
                        .requires(s -> s.hasPermission(2))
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
        String id =
                ResourceArgument.getResource(context, "item", Registries.ITEM)
                        .key()
                        .location()
                        .toString();
        CommandSourceStack source = context.getSource();
        if (change.execute(new ChangeValueParams(id, value)).isPresent()) {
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
