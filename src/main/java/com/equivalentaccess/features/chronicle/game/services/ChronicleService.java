package com.equivalentaccess.features.chronicle.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.chronicle.IncomeSlice;
import com.equivalentaccess.features.chronicle.domain.entities.QuoteEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryTierEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.ChronicleRepository;
import com.equivalentaccess.features.chronicle.domain.repositories.IncomeSettingsRepository;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.features.chronicle.domain.services.IncomeRateService;
import com.equivalentaccess.features.chronicle.domain.services.StoryStoresService;
import com.equivalentaccess.features.chronicle.domain.usecases.BuyStoryParams;
import com.equivalentaccess.features.chronicle.domain.usecases.BuyStoryUseCase;
import com.equivalentaccess.features.chronicle.domain.usecases.CollectIncomeParams;
import com.equivalentaccess.features.chronicle.domain.usecases.CollectIncomeUseCase;
import com.equivalentaccess.features.chronicle.game.dtos.ChronicleRowDto;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleStatePayload;
import com.equivalentaccess.features.chronicle.game.repositories.PlayerChronicleRepository;
import com.equivalentaccess.features.economy.domain.entities.AccountEntity;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side of the Chronicle tab: builds its state and handles purchases. */
public final class ChronicleService {
    /** The stories that exist. */
    private final StoryRepository stories;

    /** What a chronicle earns. */
    private final IncomeRateService rate;

    /** Decides a purchase. */
    private final BuyStoryUseCase buy;

    /** How buying and the hover work. */
    private final IncomeSettingsRepository settings;

    /** What each story holds. */
    private final StoryStoresService stores;

    /** The collecting operation. */
    private final CollectIncomeUseCase collect;

    /** The players' money. */
    private final AccountsService accounts;

    /** Whether the world has the feature on. */
    private final BooleanSupplier on;

    /** Reads stories and rates, buys through {@code buy}. */
    public ChronicleService(
            BooleanSupplier on,
            StoryRepository stories,
            IncomeRateService rate,
            BuyStoryUseCase buy,
            IncomeSettingsRepository settings,
            StoryStoresService stores,
            CollectIncomeUseCase collect,
            AccountsService accounts) {
        this.on = on;
        this.stories = stories;
        this.rate = rate;
        this.buy = buy;
        this.settings = settings;
        this.stores = stores;
        this.collect = collect;
        this.accounts = accounts;
    }

    /** Sends the player what the Chronicle tab shows. */
    public void sendState(ServerPlayer player) {
        ChronicleRepository chronicle = new PlayerChronicleRepository(player);
        List<ChronicleRowDto> rows = new ArrayList<>();
        long now = IncomeSlice.gameTime(player);
        long balance = accounts.of(player).balance();
        long waiting = 0;
        // no rows takes the tab away
        for (StoryEntity g : on.getAsBoolean() ? stories.all() : List.<StoryEntity>of()) {
            ChronicleRowDto row = row(chronicle, g, balance, now);
            waiting = Math.min(waiting + row.stored(), Constants.Income.MOST_AMOUNT);
            rows.add(row);
        }
        PacketDistributor.sendToPlayer(
                player,
                new ChronicleStatePayload(
                        rows, rate.perMinute(chronicle), waiting, settings.get().listed()));
    }

    /** What the owner is told about one story. */
    private ChronicleRowDto row(
            ChronicleRepository chronicle, StoryEntity g, long balance, long now) {
        int owned = chronicle.owned(g.id());
        long income = g.incomeOf(owned);
        int room = g.room(owned);
        int bulk = Math.min(settings.get().bulk(), room);
        QuoteEntity all = g.quote(owned, balance, Math.min(settings.get().mostPerPurchase(), room));
        Optional<StoryTierEntity> tier = g.nextTier(owned);
        return new ChronicleRowDto(
                g.id(),
                g.name(),
                g.icon(),
                owned,
                g.costOfNext(owned),
                g.costOf(owned, bulk),
                bulk,
                all.count(),
                all.amount(),
                income,
                g.incomeOf(owned + 1) - income,
                stores.at(chronicle, g, now).amount(),
                stores.capacity(g, owned),
                g.tiers().isEmpty() ? 0 : g.tiersReached(owned) + 1,
                tier.map(StoryTierEntity::at).orElse(0),
                tier.map(StoryTierEntity::percent).orElse(0),
                stores.capMinutes(g, owned),
                tier.map(t -> stores.capMinutes(g, t.at())).orElse(0),
                tier.map(t -> Double.compare(g.growthAt(t.at()), g.growthAt(owned))).orElse(0),
                g.scene().orElse(Constants.Income.DEFAULT_SCENE),
                g.sceneStage(owned));
    }

    /** Buys one story, tells the player and sends the new state. */
    public void buy(ServerPlayer player, String storyId, Enums.BuyAmount amount) {
        AccountEntity account = accounts.of(player);
        Optional<Failure> refused =
                buy.execute(
                        new BuyStoryParams(
                                storyId,
                                amount,
                                new PlayerChronicleRepository(player),
                                account,
                                account.balance(),
                                IncomeSlice.gameTime(player)));
        String key =
                refused.map(f ->
                                f.reason() == Enums.FailureReason.LIMIT_REACHED
                                        ? "story_maxed"
                                        : "story_cannot_buy")
                        .orElse("story_bought");
        String name = stories.find(storyId).map(StoryEntity::name).orElse(storyId);
        player.displayClientMessage(
                Component.translatable("message.equivalent_access." + key, name), true);
        sendState(player);
    }

    /** Collects one story's store or all of them, says so and sends the new state. */
    public void collect(ServerPlayer player, Optional<String> storyId) {
        boolean collected =
                collect.execute(
                                new CollectIncomeParams(
                                        storyId,
                                        new PlayerChronicleRepository(player),
                                        accounts.of(player),
                                        IncomeSlice.gameTime(player)))
                        .isEmpty();
        String key = collected ? "income_collected" : "income_not_collected";
        player.displayClientMessage(
                Component.translatable("message.equivalent_access." + key), true);
        sendState(player);
    }
}
