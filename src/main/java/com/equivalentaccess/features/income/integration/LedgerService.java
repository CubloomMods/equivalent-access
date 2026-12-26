package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.account.Account;
import com.equivalentaccess.features.account.Accounts;
import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorBonus;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.Holdings;
import com.equivalentaccess.features.income.domain.IncomeRate;
import com.equivalentaccess.features.income.usecases.BuyGeneratorParams;
import com.equivalentaccess.features.income.usecases.BuyGeneratorUseCase;
import com.equivalentaccess.features.income.usecases.CollectIncomeParams;
import com.equivalentaccess.features.income.usecases.CollectIncomeUseCase;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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

    /** What each generator holds. */
    private final Holdings holdings;

    /** The collecting operation. */
    private final CollectIncomeUseCase collect;

    /** The players' money. */
    private final Accounts accounts;

    /** Reads generators and rates, buys through {@code buy}. */
    LedgerService(
            GeneratorRepository generators,
            IncomeRate rate,
            BuyGeneratorUseCase buy,
            Holdings holdings,
            CollectIncomeUseCase collect,
            Accounts accounts) {
        this.generators = generators;
        this.rate = rate;
        this.buy = buy;
        this.holdings = holdings;
        this.collect = collect;
        this.accounts = accounts;
    }

    /** Sends the player what the Estate tab shows. */
    void sendState(ServerPlayer player) {
        Estate estate = new PlayerEstate(player);
        List<LedgerRow> rows = new ArrayList<>();
        long now = IncomeSlice.gameTime(player);
        long balance = accounts.of(player).balance();
        long waiting = 0;
        for (Generator g : generators.all()) {
            LedgerRow row = row(estate, g, balance, now);
            waiting = Math.min(waiting + row.stored(), IncomeConstants.MOST_COPPER);
            rows.add(row);
        }
        PacketDistributor.sendToPlayer(
                player,
                new LedgerStatePayload(rows, rate.perMinute(estate), estate.earned(), waiting));
    }

    /** What that many minutes of the income come to, stopping at the most copper. */
    private static long capacity(long perMinute, int minutes) {
        long most = IncomeConstants.MOST_COPPER;
        return minutes > 0 && perMinute > most / minutes ? most : perMinute * minutes;
    }

    /** What the owner is told about one generator. */
    private LedgerRow row(Estate estate, Generator g, long balance, long now) {
        int owned = estate.owned(g.id());
        long income = g.incomeOf(owned);
        int all = g.affordable(owned, balance, IncomeConstants.MOST_PER_PURCHASE);
        Optional<GeneratorBonus> bonus = g.nextBonus(owned);
        return new LedgerRow(
                g.id(),
                g.name(),
                g.icon(),
                owned,
                g.costOfNext(owned),
                g.costOf(owned, IncomeConstants.TEN),
                all,
                g.costOf(owned, all),
                income,
                g.incomeOf(owned + 1) - income,
                holdings.at(estate, g, now).copper(),
                capacity(income, holdings.capMinutes(g)),
                bonus.map(GeneratorBonus::at).orElse(0),
                bonus.map(GeneratorBonus::times).orElse(0),
                g.scene().orElse(IncomeConstants.DEFAULT_SCENE),
                g.sceneStage(owned));
    }

    /** Buys one generator, tells the player and sends the new state. */
    void buy(ServerPlayer player, String generatorId, Enums.BuyAmount amount) {
        Account account = accounts.of(player);
        boolean bought =
                buy.execute(
                                new BuyGeneratorParams(
                                        generatorId,
                                        amount,
                                        new PlayerEstate(player),
                                        account,
                                        account.balance(),
                                        IncomeSlice.gameTime(player)))
                        .isEmpty();
        String key = bought ? "generator_bought" : "generator_cannot_buy";
        player.displayClientMessage(
                Component.translatable("message.equivalent_access." + key), true);
        sendState(player);
    }

    /** Collects one generator's store or all of them, says so and sends the new state. */
    void collect(ServerPlayer player, Optional<String> generatorId) {
        boolean collected =
                collect.execute(
                                new CollectIncomeParams(
                                        generatorId,
                                        new PlayerEstate(player),
                                        accounts.of(player),
                                        IncomeSlice.gameTime(player)))
                        .isEmpty();
        String key = collected ? "income_collected" : "income_not_collected";
        player.displayClientMessage(
                Component.translatable("message.equivalent_access." + key), true);
        sendState(player);
    }
}
