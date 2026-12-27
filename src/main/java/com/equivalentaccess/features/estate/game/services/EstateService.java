package com.equivalentaccess.features.estate.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.account.domain.entities.AccountEntity;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import com.equivalentaccess.features.estate.IncomeSlice;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.HoldingTierEntity;
import com.equivalentaccess.features.estate.domain.entities.QuoteEntity;
import com.equivalentaccess.features.estate.domain.repositories.EstateRepository;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.repositories.IncomeSettingsRepository;
import com.equivalentaccess.features.estate.domain.services.HoldingStoresService;
import com.equivalentaccess.features.estate.domain.services.IncomeRateService;
import com.equivalentaccess.features.estate.domain.usecases.BuyHoldingParams;
import com.equivalentaccess.features.estate.domain.usecases.BuyHoldingUseCase;
import com.equivalentaccess.features.estate.domain.usecases.CollectIncomeParams;
import com.equivalentaccess.features.estate.domain.usecases.CollectIncomeUseCase;
import com.equivalentaccess.features.estate.game.dtos.EstateRowDto;
import com.equivalentaccess.features.estate.game.payloads.EstateStatePayload;
import com.equivalentaccess.features.estate.game.repositories.PlayerEstateRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side of the Estate tab: builds its state and handles purchases. */
public final class EstateService {
    /** The holdings that exist. */
    private final HoldingRepository holdings;

    /** What an estate earns. */
    private final IncomeRateService rate;

    /** Decides a purchase. */
    private final BuyHoldingUseCase buy;

    /** How buying and the hover work. */
    private final IncomeSettingsRepository settings;

    /** What each holding holds. */
    private final HoldingStoresService stores;

    /** The collecting operation. */
    private final CollectIncomeUseCase collect;

    /** The players' money. */
    private final AccountsService accounts;

    /** Reads holdings and rates, buys through {@code buy}. */
    public EstateService(
            HoldingRepository holdings,
            IncomeRateService rate,
            BuyHoldingUseCase buy,
            IncomeSettingsRepository settings,
            HoldingStoresService stores,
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
    public void sendState(ServerPlayer player) {
        EstateRepository estate = new PlayerEstateRepository(player);
        List<EstateRowDto> rows = new ArrayList<>();
        long now = IncomeSlice.gameTime(player);
        long balance = accounts.of(player).balance();
        long waiting = 0;
        for (HoldingEntity g : holdings.all()) {
            EstateRowDto row = row(estate, g, balance, now);
            waiting = Math.min(waiting + row.stored(), Constants.Income.MOST_COPPER);
            rows.add(row);
        }
        PacketDistributor.sendToPlayer(
                player,
                new EstateStatePayload(
                        rows, rate.perMinute(estate), waiting, settings.get().listed()));
    }

    /** What the owner is told about one holding. */
    private EstateRowDto row(EstateRepository estate, HoldingEntity g, long balance, long now) {
        int owned = estate.owned(g.id());
        long income = g.incomeOf(owned);
        int room = g.room(owned);
        int bulk = Math.min(settings.get().bulk(), room);
        QuoteEntity all = g.quote(owned, balance, Math.min(settings.get().mostPerPurchase(), room));
        Optional<HoldingTierEntity> tier = g.nextTier(owned);
        return new EstateRowDto(
                g.id(),
                g.name(),
                g.icon(),
                owned,
                g.costOfNext(owned),
                g.costOf(owned, bulk),
                bulk,
                all.count(),
                all.copper(),
                income,
                g.incomeOf(owned + 1) - income,
                stores.at(estate, g, now).copper(),
                stores.capacity(g, owned),
                g.tiers().isEmpty() ? 0 : g.tiersReached(owned) + 1,
                tier.map(HoldingTierEntity::at).orElse(0),
                tier.map(HoldingTierEntity::percent).orElse(0),
                stores.capMinutes(g, owned),
                tier.map(t -> stores.capMinutes(g, t.at())).orElse(0),
                tier.map(t -> Double.compare(g.growthAt(t.at()), g.growthAt(owned))).orElse(0),
                g.scene().orElse(Constants.Income.DEFAULT_SCENE),
                g.sceneStage(owned));
    }

    /** Buys one holding, tells the player and sends the new state. */
    public void buy(ServerPlayer player, String holdingId, Enums.BuyAmount amount) {
        AccountEntity account = accounts.of(player);
        Optional<Failure> refused =
                buy.execute(
                        new BuyHoldingParams(
                                holdingId,
                                amount,
                                new PlayerEstateRepository(player),
                                account,
                                account.balance(),
                                IncomeSlice.gameTime(player)));
        String key =
                refused.map(f ->
                                f.reason() == Enums.FailureReason.LIMIT_REACHED
                                        ? "holding_maxed"
                                        : "holding_cannot_buy")
                        .orElse("holding_bought");
        String name = holdings.find(holdingId).map(HoldingEntity::name).orElse(holdingId);
        player.displayClientMessage(
                Component.translatable("message.equivalent_access." + key, name), true);
        sendState(player);
    }

    /** Collects one holding's store or all of them, says so and sends the new state. */
    public void collect(ServerPlayer player, Optional<String> holdingId) {
        boolean collected =
                collect.execute(
                                new CollectIncomeParams(
                                        holdingId,
                                        new PlayerEstateRepository(player),
                                        accounts.of(player),
                                        IncomeSlice.gameTime(player)))
                        .isEmpty();
        String key = collected ? "income_collected" : "income_not_collected";
        player.displayClientMessage(
                Component.translatable("message.equivalent_access." + key), true);
        sendState(player);
    }
}
