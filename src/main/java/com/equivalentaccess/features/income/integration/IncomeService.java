package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.equivalentaccess.shared.platform.ProjectEBridge;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Pays every online player their passive EMC every few ticks. The rate is per minute, so each
 * payout adds rate * intervalTicks to a carry counter and pays out the whole EMC in it (one minute
 * = 1200 ticks). Lossless.
 */
final class IncomeService {
    private static final long TICKS_PER_MINUTE = 20L * 60L;

    private IncomeService() {}

    static void onServerTick(MinecraftServer server) {
        IncomeSettings s = Ledger.settings();
        if (server.getTickCount() % s.intervalTicks() != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            long carry =
                    player.getData(IncomeSlice.CARRY.get())
                            + Ledger.ratePerMinute(player) * s.intervalTicks();
            long pay = carry / TICKS_PER_MINUTE;
            player.setData(IncomeSlice.CARRY.get(), carry % TICKS_PER_MINUTE);
            if (pay > 0 && ProjectEBridge.addEmc(player, pay)) Ledger.addEarned(player, pay);
        }
    }
}
