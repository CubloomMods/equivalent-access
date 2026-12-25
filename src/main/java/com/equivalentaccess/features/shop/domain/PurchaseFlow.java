package com.equivalentaccess.features.shop.domain;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * The rules of buying one shop entry, free of Minecraft types so they can be tested. Order matters:
 * nothing is delivered unless the player was charged, and a charge is returned if a command fails,
 * so nobody pays for something they did not get.
 */
public final class PurchaseFlow {
    public enum Result {
        BOUGHT,
        LOCKED,
        LIMIT_REACHED,
        CANNOT_AFFORD,
        COMMAND_FAILED,
        VERIFY_FAILED
    }

    public interface Wallet {
        /** Takes the EMC if the player has it. */
        boolean tryCharge(long emc);

        void refund(long emc);
    }

    /**
     * Runs one console command as the buyer. A command that fails throws; it does not return
     * normally.
     */
    public interface CommandRunner {
        void run(String command) throws CommandFailed;
    }

    public static final class CommandFailed extends Exception {
        public CommandFailed(String message) {
            super(message);
        }
    }

    private PurchaseFlow() {}

    /**
     * @param lockReason empty when every requirement is met
     * @param commands run in order when non-empty; otherwise `deliver` hands over the stack
     * @param verified asked once after the commands ran: false means they did not do what the entry
     *     promised, so the charge is returned
     */
    public static Result buy(
            long price,
            int limit,
            int alreadyBought,
            String lockReason,
            List<String> commands,
            Wallet wallet,
            CommandRunner runner,
            BooleanSupplier verified,
            Runnable deliver) {
        if (!lockReason.isEmpty()) return Result.LOCKED;
        if (limit > 0 && alreadyBought >= limit) return Result.LIMIT_REACHED;
        if (!wallet.tryCharge(price)) return Result.CANNOT_AFFORD;
        if (commands.isEmpty()) {
            deliver.run();
            return Result.BOUGHT;
        }
        try {
            for (String command : commands) runner.run(command);
        } catch (CommandFailed failure) {
            wallet.refund(price);
            return Result.COMMAND_FAILED;
        }
        if (!verified.getAsBoolean()) {
            wallet.refund(price);
            return Result.VERIFY_FAILED;
        }
        return Result.BOUGHT;
    }
}
