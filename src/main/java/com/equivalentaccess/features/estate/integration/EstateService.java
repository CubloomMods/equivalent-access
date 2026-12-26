package com.equivalentaccess.features.estate.integration;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.account.domain.entities.AccountEntity;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import com.equivalentaccess.features.estate.domain.Estate;
import com.equivalentaccess.features.estate.domain.Holding;
import com.equivalentaccess.features.estate.domain.HoldingRepository;
import com.equivalentaccess.features.estate.domain.HoldingStores;
import com.equivalentaccess.features.estate.domain.HoldingTier;
import com.equivalentaccess.features.estate.domain.IncomeRate;
import com.equivalentaccess.features.estate.domain.IncomeSettingsRepository;
import com.equivalentaccess.features.estate.domain.Quote;
import com.equivalentaccess.features.estate.usecases.BuyHoldingParams;
import com.equivalentaccess.features.estate.usecases.BuyHoldingUseCase;
import com.equivalentaccess.features.estate.usecases.CollectIncomeParams;
import com.equivalentaccess.features.estate.usecases.CollectIncomeUseCase;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side of the Estate tab: builds its state and handles purchases. */
final class EstateService {
    /** The holdings that exist. */
    private final HoldingRepository holdings;

    /** What an estate earns. */
    private final IncomeRate rate;

    /** Decides a purchase. */
    private final BuyHoldingUseCase buy;

    /** How buying and the hover work. */
    private final IncomeSettingsRepository settings;

    /** What each holding holds. */
    private final HoldingStores stores;

    /** The collecting operation. */
    private final CollectIncomeUseCase collect;

    /** The players' money. */
    private final AccountsService accounts;

    /** Reads holdings and rates, buys through {@code buy}. */
    EstateService(
            HoldingRepository holdings,
            IncomeRate rate,
            BuyHoldingUseCase buy,
            IncomeSettingsRepository settings,
            HoldingStores stores,
            CollectIncomeUseCase collect,
            AccountsService accounts) {
        this.holdings = holdings;
        this.rate = rate;
        this.buy = buy;
        this.settings = settings;
        this.stores = stores;
        this.collect = collect;
        this.accounts = accounts;
    }

    /** Sends the player what the Estate tab shows. */
    void sendState(ServerPlayer player) {
        Estate estate = new PlayerEstate(player);
        List<EstateRow> rows = new ArrayList<>();
        long now = IncomeSlice.gameTime(player);
        long balance = accounts.of(player).balance();
        long waiting = 0;
        for (Holding g : holdings.all()) {
            EstateRow row = row(estate, g, balance, now);
            waiting = Math.min(waiting + row.stored(), Constants.Income.MOST_COPPER);
            rows.add(row);
        }
        PacketDistributor.sendToPlayer(
                player,
                new EstateStatePayload(
                        rows,
                        rate.perMinute(estate),
                        waiting,
                        settings.get().bulk(),
                        settings.get().listed()));
    }

    /** What the owner is told about one holding. */
    private EstateRow row(Estate estate, Holding g, long balance, long now) {
        int owned = estate.owned(g.id());
        long income = g.incomeOf(owned);
        Quote all = g.quote(owned, balance, settings.get().mostPerPurchase());
        Optional<HoldingTier> tier = g.nextTier(owned);
        return new EstateRow(
                g.id(),
                g.name(),
                g.icon(),
                owned,
                g.costOfNext(owned),
                g.costOf(owned, settings.get().bulk()),
                all.count(),
                all.copper(),
                income,
                g.incomeOf(owned + 1) - income,
                stores.at(estate, g, now).copper(),
                stores.capacity(g, owned),
                g.tiers().isEmpty() ? 0 : g.tiersReached(owned) + 1,
                tier.map(HoldingTier::at).orElse(0),
                tier.map(HoldingTier::percent).orElse(0),
                stores.capMinutes(g, owned),
                tier.map(t -> stores.capMinutes(g, t.at())).orElse(0),
                tier.map(t -> Double.compare(g.growthAt(t.at()), g.growthAt(owned))).orElse(0),
                g.scene().orElse(Constants.Income.DEFAULT_SCENE),
                g.sceneStage(owned));
    }

    /** Buys one holding, tells the player and sends the new state. */
    void buy(ServerPlayer player, String holdingId, Enums.BuyAmount amount) {
        AccountEntity account = accounts.of(player);
        boolean bought =
                buy.execute(
                                new BuyHoldingParams(
                                        holdingId,
                                        amount,
                                        new PlayerEstate(player),
                                        account,
                                        account.balance(),
                                        IncomeSlice.gameTime(player)))
                        .isEmpty();
        String key = bought ? "holding_bought" : "holding_cannot_buy";
        player.displayClientMessage(
                Component.translatable("message.equivalent_access." + key), true);
        sendState(player);
    }

    /** Collects one holding's store or all of them, says so and sends the new state. */
    void collect(ServerPlayer player, Optional<String> holdingId) {
        boolean collected =
                collect.execute(
                                new CollectIncomeParams(
                                        holdingId,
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
