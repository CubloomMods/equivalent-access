package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.app.TabSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.bestiary.client.BestiaryClient;
import com.equivalentaccess.features.bestiary.data.JsonBestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.sigil.domain.LootRule;
import com.equivalentaccess.features.bestiary.sigil.domain.SummonRules;
import com.equivalentaccess.features.bestiary.sigil.integration.Sigils;
import com.equivalentaccess.features.bestiary.usecases.BuySigilParams;
import com.equivalentaccess.features.bestiary.usecases.BuySigilUseCase;
import com.equivalentaccess.features.codex.domain.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import com.equivalentaccess.features.economy.value.domain.services.PriceListService;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The Bestiary: what the pack says about each creature. */
public final class BestiarySlice implements TabSlice {
    /** The pack's rules and creature files. */
    private final BestiaryRepository repository =
            new JsonBestiaryRepository(
                    ModPathCalculator.config(""), () -> System.nanoTime() / 1_000_000);

    /** Checks and charges a purchase. */
    private final BuySigilUseCase buy = new BuySigilUseCase();

    /** The players' money. */
    private final AccountsService accounts;

    /** Sounds and notices on the client. */
    private final ClientFeedbackService feedback;

    /** Settings, drops and prices of creatures. */
    private final SigilOffers offers;

    /** Writes the list of every creature's settings. */
    private final ReferenceWriter reference;

    /** Sends open journals what changed. */
    private final JournalFeed feed;

    // the tick each player was last answered, one entry a player
    /** The tick each player was last answered, one entry a player. */
    private final Map<UUID, Integer> answered = new HashMap<>();

    /** The page, only on a client that has it. */
    private Optional<BestiaryClient> client = Optional.empty();

    /** Prices from {@code prices}, paid from {@code accounts}, heard through {@code feedback}. */
    public BestiarySlice(
            AccountsService accounts, PriceListService prices, ClientFeedbackService feedback) {
        this.feedback = feedback;
        this.accounts = accounts;
        this.offers = new SigilOffers(repository, prices);
        this.reference = new ReferenceWriter(offers, () -> repository.rules().enabled());
        this.feed = new JournalFeed(repository, offers, prices, reference);
    }

    /** Returns "bestiary". */
    @Override
    public String name() {
        return "bestiary";
    }

    /** Adds the saved data, the messages and the reference file, and counts kills. */
    @Override
    public void registerCommon(IEventBus modBus) {
        BestiaryData.ATTACHMENTS.register(modBus);
        BestiaryItems.ITEMS.register(modBus);
        modBus.addListener(
                BuildCreativeModeTabContentsEvent.class,
                event -> {
                    if (!event.getTabKey().equals(CreativeModeTabs.INGREDIENTS)) return;
                    event.accept(BestiaryItems.WARDENS_HEART.get());
                    event.accept(BestiaryItems.ELDER_GUARDIAN_EYE.get());
                });
        TrophyDrop trophy = new TrophyDrop(id -> offers.settings(id).trophy());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, LivingDropsEvent.class, trophy::onDrops);
        KillCounter kills = new KillCounter(repository, offers, accounts, feed::line);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, LivingDeathEvent.class, kills::onDeath);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, LivingDropsEvent.class, kills::onDrops);
        modBus.addListener(RegisterPayloadHandlersEvent.class, this::registerMessages);
        BestiaryCommand command = new BestiaryCommand(repository, offers);
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class, e -> command.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, e -> reference.restart());
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, e -> feed.tick(e.getServer()));
        NeoForge.EVENT_BUS.addListener(
                ServerStoppedEvent.class,
                e -> {
                    reference.cancel();
                    feed.stop();
                    offers.reload();
                    answered.clear();
                });
        NeoForge.EVENT_BUS.addListener(
                OnDatapackSyncEvent.class,
                e -> {
                    if (e.getPlayer() == null) {
                        offers.reload();
                        reference.restart();
                    }
                });
    }

    /** Adds the Bestiary tab, unless the pack turns the page off. */
    @Override
    public void registerTabs(IEventBus modBus, HubTabsRegistry tabs) {
        if (!repository.rules().enabled()) return;
        BestiaryClient bestiary = new BestiaryClient(feedback);
        bestiary.register(tabs);
        client = Optional.of(bestiary);
    }

    /** Registers what the client and server say to each other. */
    private void registerMessages(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(
                BestiaryRequestPayload.TYPE,
                BestiaryRequestPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer player
                                            && CodexSessionState.isOpenFor(player)
                                            && mayAsk(player)) {
                                        feed.whole(player);
                                    }
                                }));
        registrar.playToServer(
                BestiaryBuyPayload.TYPE,
                BestiaryBuyPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer player
                                            && CodexSessionState.isOpenFor(player)) {
                                        buySigils(player, p.entityId(), p.count());
                                    }
                                }));
        registrar.playToServer(
                OpenCreaturePayload.TYPE,
                OpenCreaturePayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer player
                                            && CodexSessionState.isOpenFor(player)) {
                                        feed.opened(player, p.entityId());
                                    }
                                }));
        registrar.playToServer(
                ToggleCreatureFavouritePayload.TYPE,
                ToggleCreatureFavouritePayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer player
                                            && CodexSessionState.isOpenFor(player)) {
                                        pin(player, p.entityId());
                                    }
                                }));
        registrar.playToClient(
                RowPayload.TYPE,
                RowPayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
        registrar.playToClient(
                FavouritePayload.TYPE,
                FavouritePayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
        registrar.playToClient(
                MilestonePayload.TYPE,
                MilestonePayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
        registrar.playToClient(
                UnlockedPayload.TYPE,
                UnlockedPayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
        registrar.playToClient(
                PurchasePayload.TYPE,
                PurchasePayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
        registrar.playToClient(
                BestiaryStatePayload.TYPE,
                BestiaryStatePayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
    }

    /** Each answer looks at every creature, so a player is answered only so often. */
    private boolean mayAsk(ServerPlayer player) {
        int now = player.server.getTickCount();
        Integer last = answered.get(player.getUUID());
        if (last != null && now - last < Constants.Bestiary.REQUEST_TICKS) return false;
        answered.put(player.getUUID(), now);
        return true;
    }

    /** What sigils may do, by these settings. */
    public SummonRules summonRules() {
        return new SummonRules() {
            /** Whether the creature has a sigil. */
            @Override
            public boolean allows(String entityId) {
                return CreatureCatalog.has(entityId) && offers.settings(entityId).sigil();
            }

            /** The creature's loot settings. */
            @Override
            public LootRule loot(String entityId) {
                CreatureSettings settings = offers.settings(entityId);
                return new LootRule(settings.loot(), settings.keep());
            }
        };
    }

    /** Only a creature the player has met can be pinned, so the list cannot be flooded. */
    private void pin(ServerPlayer player, String entityId) {
        PlayerKillBook book = new PlayerKillBook(player);
        if (!CreatureCatalog.has(entityId) || !book.of(entityId).revealed()) return;
        book.toggleFavourite(entityId);
        PacketDistributor.sendToPlayer(
                player, new FavouritePayload(entityId, book.favourite(entityId)));
    }

    /** Sells sigils if the server's own rules allow it, and says how it went. */
    private void buySigils(ServerPlayer player, String entityId, int count) {
        ResourceLocation target = ResourceLocation.tryParse(entityId);
        if (!repository.rules().enabled() || target == null || !CreatureCatalog.has(entityId)) {
            return;
        }
        Optional<Failure> failure =
                buy.execute(
                        new BuySigilParams(
                                offers.settings(entityId),
                                new PlayerKillBook(player).of(entityId),
                                offers.offer(entityId).price(),
                                count,
                                accounts.of(player),
                                many ->
                                        ItemHandlerHelper.giveItemToPlayer(
                                                player, Sigils.of(target, many))));
        PacketDistributor.sendToPlayer(
                player,
                new PurchasePayload(
                        failure.isEmpty() ? count : 0,
                        failure.map(f -> f.reason().name()).orElse("")));
    }
}
