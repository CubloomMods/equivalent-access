package com.equivalentaccess.features.condition.integration;

import com.equivalentaccess.features.condition.domain.KilledStat;
import com.equivalentaccess.features.income.integration.Ledger;
import com.equivalentaccess.shared.platform.ProjectEBridge;
import java.math.BigInteger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;

/**
 * The player statistics that unlock things (milestones, shop entries): emc, income, generators,
 * earned.
 */
public final class PlayerStats {
    private PlayerStats() {}

    public static BigInteger get(ServerPlayer player, String stat) {
        var killed = KilledStat.entity(stat);
        if (killed.isPresent()) {
            ResourceLocation id = ResourceLocation.tryParse(killed.get());
            if (id == null) return BigInteger.ZERO;
            return BuiltInRegistries.ENTITY_TYPE
                    .getOptional(id)
                    .map(type ->
                            BigInteger.valueOf(
                                    player.getStats().getValue(Stats.ENTITY_KILLED.get(type))))
                    .orElse(BigInteger.ZERO);
        }
        return switch (stat) {
            case "income" -> BigInteger.valueOf(Ledger.ratePerMinute(player));
            case "generators" -> BigInteger.valueOf(Ledger.totalOwned(player));
            case "earned" -> BigInteger.valueOf(Ledger.earned(player));
            default -> ProjectEBridge.emc(player).orElse(BigInteger.ZERO);
        };
    }

    /** The same in a few characters, for narrow lines: "100 EMC/min". */
    public static String describeBrief(String stat, long value) {
        var killed = KilledStat.entity(stat);
        if (killed.isPresent()) return KilledStat.brief(killed.get(), value);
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
        var killed = KilledStat.entity(stat);
        if (killed.isPresent()) return KilledStat.describe(killed.get(), value);
        String n = String.format(java.util.Locale.US, "%,d", value);
        return switch (stat) {
            case "income" -> "an income of " + n + " EMC/min";
            case "generators" -> n + " generators";
            case "earned" -> n + " EMC earned in total";
            default -> n + " EMC in your account";
        };
    }
}
