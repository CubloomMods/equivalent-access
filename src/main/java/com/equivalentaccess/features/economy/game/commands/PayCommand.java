package com.equivalentaccess.features.economy.game.commands;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.usecases.PayParams;
import com.equivalentaccess.features.economy.domain.usecases.PayUseCase;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.shared.platform.commands.RootCommand;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code /equivalentaccess pay <player> <amount>}: sends the sender's coins to an online player.
 */
public final class PayCommand {
    /** Moves the coins. */
    private final PayUseCase pay;

    /** The players' accounts. */
    private final AccountsService accounts;

    /** Sends coins between {@code accounts} through {@code pay}. */
    public PayCommand(PayUseCase pay, AccountsService accounts) {
        this.pay = pay;
        this.accounts = accounts;
    }

    /** Adds the pay subcommand, open to everyone. */
    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                RootCommand.literal()
                        .then(
                                Commands.literal("pay")
                                        .then(
                                                Commands.argument("player", EntityArgument.player())
                                                        .then(
                                                                Commands.argument(
                                                                                "amount",
                                                                                LongArgumentType
                                                                                        .longArg(1))
                                                                        .executes(this::run)))));
    }

    /** Sends the coins and tells both players, or tells the sender why not. */
    private int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer from = source.getPlayerOrException();
        ServerPlayer to = EntityArgument.getPlayer(context, "player");
        long amount = LongArgumentType.getLong(context, "amount");
        Optional<Failure> refused =
                pay.execute(
                        new PayParams(
                                accounts.of(from),
                                accounts.of(to),
                                from.getUUID().equals(to.getUUID()),
                                amount));
        if (refused.isPresent()) {
            source.sendFailure(Component.translatable(reason(refused.get().reason())));
            return 0;
        }
        source.sendSuccess(
                () ->
                        Component.translatable(
                                "message.equivalent_access.paid",
                                CoinLabelsFormatter.readable(amount),
                                to.getDisplayName()),
                false);
        to.sendSystemMessage(
                Component.translatable(
                        "message.equivalent_access.was_paid",
                        from.getDisplayName(),
                        CoinLabelsFormatter.readable(amount)));
        return 1;
    }

    /** The message that says why nothing was sent. */
    private static String reason(Enums.FailureReason reason) {
        return switch (reason) {
            case CANNOT_AFFORD -> "message.equivalent_access.pay_cannot_afford";
            case NO_ROOM -> "message.equivalent_access.pay_no_room";
            default -> "message.equivalent_access.pay_self";
        };
    }
}
