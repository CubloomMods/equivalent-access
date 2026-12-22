package com.equivalentaccess.core;

import com.equivalentaccess.income.Ledger;
import com.equivalentaccess.projecte.ProjectEBridge;
import net.minecraft.server.level.ServerPlayer;

import java.math.BigInteger;

/** The player statistics that unlock things (milestones, shop entries): emc, income, generators, earned. */
public final class PlayerStats {
    private PlayerStats() {}

    public static BigInteger get(ServerPlayer player, String stat) {
        return switch (stat) {
            case "income" -> BigInteger.valueOf(Ledger.ratePerMinute(player));
            case "generators" -> BigInteger.valueOf(Ledger.totalOwned(player));
            case "earned" -> BigInteger.valueOf(Ledger.earned(player));
            default -> ProjectEBridge.emc(player).orElse(BigInteger.ZERO);
        };
    }

    /** The same in a few characters, for narrow lines: "100 EMC/min". */
    public static String describeBrief(String stat, long value) {
        String n = String.format(java.util.Locale.US, "%,d", value);
        return switch (stat) {
            case "income" -> n + " EMC/min";
            case "generators" -> n + " generators";
            case "earned" -> n + " earned";
            default -> n + " EMC";
        };
    }

    /** Human wording for a requirement, e.g. "an income of 1,000 EMC/min". */
    public static String describe(String stat, long value) {
        String n = String.format(java.util.Locale.US, "%,d", value);
        return switch (stat) {
            case "income" -> "an income of " + n + " EMC/min";
            case "generators" -> n + " generators";
            case "earned" -> n + " EMC earned in total";
            default -> n + " EMC in your account";
        };
    }
}
