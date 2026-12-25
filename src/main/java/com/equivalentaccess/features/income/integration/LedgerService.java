package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.IncomeRate;
import com.equivalentaccess.features.income.usecases.BuyGeneratorParams;
import com.equivalentaccess.features.income.usecases.BuyGeneratorUseCase;
import com.equivalentaccess.shared.platform.ProjectE;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side of the Estate tab: builds its state and handles purchases. */
final class LedgerService {
    private final GeneratorRepository generators;
    private final IncomeRate rate;
    private final BuyGeneratorUseCase buy;
    private final ProjectE projectE;

    LedgerService(
            GeneratorRepository generators,
            IncomeRate rate,
            BuyGeneratorUseCase buy,
            ProjectE projectE) {
        this.generators = generators;
        this.rate = rate;
        this.buy = buy;
        this.projectE = projectE;
    }

    void sendState(ServerPlayer player) {
        Estate estate = new PlayerEstate(player);
        List<LedgerPayloads.Row> rows = new ArrayList<>();
        for (Generator g : generators.all()) {
            int owned = estate.owned(g.id());
            rows.add(
                    new LedgerPayloads.Row(
                            g.id(),
                            g.name(),
                            g.icon(),
                            g.costOfNext(owned),
                            g.incomePerMinute(),
                            owned));
        }
        BigInteger emc = projectE.emc(player).orElse(BigInteger.ZERO);
        long shown = emc.bitLength() > 62 ? Long.MAX_VALUE / 4 : emc.longValue();
        PacketDistributor.sendToPlayer(
                player,
                new LedgerPayloads.State(rows, shown, rate.perMinute(estate), estate.earned()));
    }

    void buy(ServerPlayer player, String generatorId) {
        boolean bought =
                buy.execute(
                                new BuyGeneratorParams(
                                        generatorId,
                                        new PlayerEstate(player),
                                        projectE.wallet(player)))
                        .isEmpty();
        String key = bought ? "generator_bought" : "generator_cannot_buy";
        player.displayClientMessage(
                Component.translatable("message.equivalent_access." + key), true);
        sendState(player);
    }
}
