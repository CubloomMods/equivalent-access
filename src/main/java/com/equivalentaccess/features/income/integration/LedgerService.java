package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.features.account.Accounts;
import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.IncomeRate;
import com.equivalentaccess.features.income.usecases.BuyGeneratorParams;
import com.equivalentaccess.features.income.usecases.BuyGeneratorUseCase;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side of the Estate tab: builds its state and handles purchases. */
final class LedgerService {
    /** The generators that exist. */
    private final GeneratorRepository generators;

    /** What an estate earns. */
    private final IncomeRate rate;

    /** Decides a purchase. */
    private final BuyGeneratorUseCase buy;

    /** The players' money. */
    private final Accounts accounts;

    /** Reads generators and rates, buys through {@code buy}. */
    LedgerService(
            GeneratorRepository generators,
            IncomeRate rate,
            BuyGeneratorUseCase buy,
            Accounts accounts) {
        this.generators = generators;
        this.rate = rate;
        this.buy = buy;
        this.accounts = accounts;
    }

    /** Sends the player what the Estate tab shows. */
    void sendState(ServerPlayer player) {
        Estate estate = new PlayerEstate(player);
        List<LedgerRow> rows = new ArrayList<>();
        for (Generator g : generators.all()) {
            int owned = estate.owned(g.id());
            rows.add(
                    new LedgerRow(
                            g.id(),
                            g.name(),
                            g.icon(),
                            g.costOfNext(owned),
                            g.incomePerMinute(),
                            owned));
        }
        PacketDistributor.sendToPlayer(
                player, new LedgerStatePayload(rows, rate.perMinute(estate), estate.earned()));
    }

    /** Buys one generator, tells the player and sends the new state. */
    void buy(ServerPlayer player, String generatorId) {
        boolean bought =
                buy.execute(
                                new BuyGeneratorParams(
                                        generatorId, new PlayerEstate(player), accounts.of(player)))
                        .isEmpty();
        String key = bought ? "generator_bought" : "generator_cannot_buy";
        player.displayClientMessage(
                Component.translatable("message.equivalent_access." + key), true);
        sendState(player);
    }
}
