package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.features.income.data.GeneratorCatalog;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.shared.platform.ProjectEBridge;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side of the Ledger screen: builds the state and handles purchases. */
final class LedgerService {
    private LedgerService() {}

    static void sendState(ServerPlayer player) {
        List<LedgerPayloads.Row> rows = new ArrayList<>();
        for (Generator g : GeneratorCatalog.all()) {
            int owned = Ledger.owned(player, g.id());
            rows.add(
                    new LedgerPayloads.Row(
                            g.id(),
                            g.name(),
                            g.icon(),
                            g.costOfNext(owned),
                            g.incomePerMinute(),
                            owned));
        }
        BigInteger emc = ProjectEBridge.emc(player).orElse(BigInteger.ZERO);
        long emcShown = emc.bitLength() > 62 ? Long.MAX_VALUE / 4 : emc.longValue();
        PacketDistributor.sendToPlayer(
                player,
                new LedgerPayloads.State(
                        rows, emcShown, Ledger.ratePerMinute(player), Ledger.earned(player)));
    }

    static void buy(ServerPlayer player, String generatorId) {
        if (Ledger.buy(player, generatorId)) {
            player.displayClientMessage(
                    Component.translatable("message.equivalent_access.generator_bought"), true);
        } else {
            player.displayClientMessage(
                    Component.translatable("message.equivalent_access.generator_cannot_buy"), true);
        }
        sendState(player);
    }
}
