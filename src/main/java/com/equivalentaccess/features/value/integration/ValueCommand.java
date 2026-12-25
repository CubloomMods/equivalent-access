package com.equivalentaccess.features.value.integration;

import com.equivalentaccess.features.value.domain.SoldAs;
import com.equivalentaccess.features.value.usecases.ChangeValueParams;
import com.equivalentaccess.features.value.usecases.ChangeValueUseCase;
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
final class ValueCommand {
    private final ChangeValueUseCase change;

    /** Changes values through {@code change}. */
    ValueCommand(ChangeValueUseCase change) {
        this.change = change;
    }

    /** Adds the value subcommands. */
    void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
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

    private static RequiredArgumentBuilder<CommandSourceStack, Holder.Reference<Item>> item(
            CommandBuildContext context) {
        return Commands.argument("item", ResourceArgument.resource(context, Registries.ITEM));
    }

    private RequiredArgumentBuilder<CommandSourceStack, Long> amount() {
        return Commands.argument("copper", LongArgumentType.longArg(1))
                .executes(c ->
                        run(c, Optional.of(LongArgumentType.getLong(c, "copper")), "value_set"));
    }

    private int run(CommandContext<CommandSourceStack> context, Optional<Long> value, String done)
            throws CommandSyntaxException {
        // a potion or an enchanted book trades as its base, so that is what has a value to change
        String id =
                SoldAs.itemId(
                        ResourceArgument.getResource(context, "item", Registries.ITEM)
                                .key()
                                .location()
                                .toString());
        CommandSourceStack source = context.getSource();
        if (change.execute(new ChangeValueParams(id, value)).isPresent()) {
            source.sendFailure(
                    Component.translatable("message.equivalent_access.value_file_broken"));
            return 0;
        }
        source.sendSuccess(
                () ->
                        Component.translatable(
                                "message.equivalent_access." + done, id, value.orElse(0L)),
                true);
        return 1;
    }
}
