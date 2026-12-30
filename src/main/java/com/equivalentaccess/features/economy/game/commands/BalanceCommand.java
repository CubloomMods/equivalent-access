package com.equivalentaccess.features.economy.game.commands;

import com.equivalentaccess.features.economy.domain.entities.AccountEntity;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.shared.platform.commands.RootCommand;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.function.BiPredicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code /equivalentaccess balance}: a player's own coins. Operators also see and change another
 * player's with {@code balance <player> [give|take|set <amount>]}.
 */
public final class BalanceCommand {
    /** The players' accounts. */
    private final AccountsService accounts;

    /** Reads and changes {@code accounts}. */
    public BalanceCommand(AccountsService accounts) {
        this.accounts = accounts;
    }

    /** Adds the balance subcommands. */
    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                RootCommand.literal()
                        .then(
                                Commands.literal("balance")
                                        .executes(this::own)
                                        .then(
                                                Commands.argument("player", EntityArgument.player())
                                                        .requires(RootCommand::isOperator)
                                                        .executes(this::other)
                                                        .then(
                                                                change(
                                                                        "give",
                                                                        1,
                                                                        AccountEntity::add,
                                                                        "give_no_room"))
                                                        .then(
                                                                change(
                                                                        "take",
                                                                        1,
                                                                        AccountEntity::tryCharge,
                                                                        "balance_too_low"))
                                                        .then(
                                                                change(
                                                                        "set",
                                                                        0,
                                                                        AccountEntity::set,
                                                                        "balance_too_low")))));
    }

    /** One of {@code give}, {@code take} and {@code set}, taking an amount of {@code least}. */
    private LiteralArgumentBuilder<CommandSourceStack> change(
            String name, long least, BiPredicate<AccountEntity, Long> apply, String refused) {
        return Commands.literal(name)
                .then(
                        Commands.argument("amount", LongArgumentType.longArg(least))
                                .executes(c -> run(c, apply, refused)));
    }

    /** Says what the sender holds; a console has no account and is told so. */
    private int own(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        long balance = accounts.of(source.getPlayerOrException()).balance();
        source.sendSuccess(
                () ->
                        Component.translatable(
                                "message.equivalent_access.balance_own",
                                CoinLabelsFormatter.readable(balance)),
                false);
        return 1;
    }

    /** Says what another player holds. */
    private int other(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        say(context.getSource(), player, false);
        return 1;
    }

    /** Changes another player's balance and says what it is now. */
    private int run(
            CommandContext<CommandSourceStack> context,
            BiPredicate<AccountEntity, Long> apply,
            String refused)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        if (!apply.test(accounts.of(player), LongArgumentType.getLong(context, "amount"))) {
            source.sendFailure(
                    Component.translatable(
                            "message.equivalent_access." + refused, player.getDisplayName()));
            return 0;
        }
        say(source, player, true);
        return 1;
    }

    /** Says a player's balance, to the other operators too when it was changed. */
    private void say(CommandSourceStack source, ServerPlayer player, boolean changed) {
        long balance = accounts.of(player).balance();
        source.sendSuccess(
                () ->
                        Component.translatable(
                                "message.equivalent_access.balance_other",
                                player.getDisplayName(),
                                CoinLabelsFormatter.readable(balance)),
                changed);
    }
}
