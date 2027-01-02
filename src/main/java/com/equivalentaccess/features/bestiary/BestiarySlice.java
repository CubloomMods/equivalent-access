package com.equivalentaccess.features.bestiary;

import com.equivalentaccess.app.TabSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.bestiary.client.gateways.BestiaryFacesGateway;
import com.equivalentaccess.features.bestiary.client.handlers.BestiaryTabHandler;
import com.equivalentaccess.features.bestiary.data.repositories.JsonBestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.entities.ConfigReportEntity;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.domain.entities.LootRuleEntity;
import com.equivalentaccess.features.bestiary.domain.repositories.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.repositories.SummonRulesRepository;
import com.equivalentaccess.features.bestiary.domain.usecases.BuySigilParams;
import com.equivalentaccess.features.bestiary.domain.usecases.BuySigilUseCase;
import com.equivalentaccess.features.bestiary.domain.usecases.CheckBestiaryParams;
import com.equivalentaccess.features.bestiary.domain.usecases.CheckBestiaryUseCase;
import com.equivalentaccess.features.bestiary.domain.usecases.SummonCreatureUseCase;
import com.equivalentaccess.features.bestiary.game.commands.BestiaryCommand;
import com.equivalentaccess.features.bestiary.game.handlers.KillCounterHandler;
import com.equivalentaccess.features.bestiary.game.handlers.ReferenceWriterHandler;
import com.equivalentaccess.features.bestiary.game.handlers.SummonGriefHandler;
import com.equivalentaccess.features.bestiary.game.handlers.SummonMarkHandler;
import com.equivalentaccess.features.bestiary.game.handlers.SummonedLootHandler;
import com.equivalentaccess.features.bestiary.game.handlers.TrophyDropHandler;
import com.equivalentaccess.features.bestiary.game.items.SummonSigilItem;
import com.equivalentaccess.features.bestiary.game.payloads.BestiaryBuyPayload;
import com.equivalentaccess.features.bestiary.game.payloads.BestiaryOfferedPayload;
import com.equivalentaccess.features.bestiary.game.payloads.BestiaryRequestPayload;
import com.equivalentaccess.features.bestiary.game.payloads.BestiaryStatePayload;
import com.equivalentaccess.features.bestiary.game.payloads.FavouritePayload;
import com.equivalentaccess.features.bestiary.game.payloads.MilestonePayload;
import com.equivalentaccess.features.bestiary.game.payloads.OpenCreaturePayload;
import com.equivalentaccess.features.bestiary.game.payloads.PurchasePayload;
import com.equivalentaccess.features.bestiary.game.payloads.RowPayload;
import com.equivalentaccess.features.bestiary.game.payloads.ToggleCreatureFavouritePayload;
import com.equivalentaccess.features.bestiary.game.payloads.UnlockedPayload;
import com.equivalentaccess.features.bestiary.game.registries.BestiaryDataRegistry;
import com.equivalentaccess.features.bestiary.game.registries.BestiaryItemsRegistry;
import com.equivalentaccess.features.bestiary.game.registries.SummonItemsRegistry;
import com.equivalentaccess.features.bestiary.game.repositories.PlayerKillBookRepository;
import com.equivalentaccess.features.bestiary.game.services.CreatureCatalogService;
import com.equivalentaccess.features.bestiary.game.services.JournalFeedService;
import com.equivalentaccess.features.bestiary.game.services.SigilOffersService;
import com.equivalentaccess.features.bestiary.game.services.SigilService;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.codex.game.services.IconsService;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import com.equivalentaccess.shared.platform.handlers.PackModelsHandler;
import com.equivalentaccess.shared.settings.repositories.WorldSettingsRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.MobSplitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The Bestiary: what the pack says about each creature. */
public final class BestiarySlice implements TabSlice {
    /** The pack's rules and creature files. */
    private final BestiaryRepository repository;

    /** Checks and charges a purchase. */
    private final BuySigilUseCase buy = new BuySigilUseCase();

    /** The players' money. */
    private final AccountsService accounts;

    /** The Summoning Sigil. */
    private final Supplier<? extends Item> sigil;

    /** Sounds and notices on the client. */
    private final ClientFeedbackService feedback;

    /** Settings, drops and prices of creatures. */
    private final SigilOffersService offers;

    /** Writes the list of every creature's settings. */
    private final ReferenceWriterHandler reference;

    /** Sends open journals what changed. */
    private final JournalFeedService feed;

    // the tick each player was last answered, one entry a player
    /** The tick each player was last answered, one entry a player. */
    private final Map<UUID, Integer> answered = new HashMap<>();

    /** The page, only on a client that has it. */
    private Optional<BestiaryTabHandler> client = Optional.empty();

    /** Prices from {@code prices}, paid from {@code accounts}, heard through {@code feedback}. */
    public BestiarySlice(
            AccountsService accounts,
            PriceListService prices,
            ClientFeedbackService feedback,
            ConfigSourcesService sources,
            PriceListService standardPrices,
            WorldSettingsRepository world) {
        this.repository =
                new JsonBestiaryRepository(
                        ModPathCalculator.config(""), sources, () -> System.nanoTime() / 1_000_000);
        this.feedback = feedback;
        this.accounts = accounts;
        this.offers = new SigilOffersService(repository, prices, standardPrices, world::sigilPrice);
        this.reference = new ReferenceWriterHandler(offers, () -> repository.rules().enabled());
        this.feed = new JournalFeedService(repository, offers, prices, reference);
        SummonCreatureUseCase summon = new SummonCreatureUseCase(summonRules());
        this.sigil =
                SummonItemsRegistry.ITEMS.register(
                        "summon_sigil",
                        () ->
                                new SummonSigilItem(
                                        new Item.Properties().stacksTo(Constants.Summon.MAX_STACK),
                                        summon));
    }

    /** Returns "bestiary". */
    @Override
    public String name() {
        return "bestiary";
    }

    /** Unknown creatures and items in the Bestiary files, and what creature files get wrong. */
    @Override
    public List<String> problems(CommandSourceStack source) {
        // the shared rules file's own problems are already among the config files' problems
        List<ConfigReportEntity> reports =
                repository.reports().stream()
                        .map(r ->
                                r.file().equals(Constants.Bestiary.RULES_FILE)
                                        ? new ConfigReportEntity(
                                                r.file(), r.entityId(), List.of(), r.items())
                                        : r)
                        .toList();
        return new CheckBestiaryUseCase()
                .execute(
                        new CheckBestiaryParams(
                                reports,
                                CreatureCatalogService::has,
                                item -> IconsService.of(item).isPresent()));
    }

    /** Adds the saved data, the messages and the reference file, and counts kills. */
    @Override
    public void registerClient(IEventBus modBus) {
        PackModelsHandler.register(
                modBus,
                sigil,
                stack ->
                        Optional.ofNullable(stack.get(SummonItemsRegistry.TARGET.get()))
                                .map(Object::toString));
    }

    @Override
    public void registerCommon(IEventBus modBus) {
        // before the kill counter: both thin and read drops at the lowest priority, so this order
        // keeps it from noting a drop that a summoned creature did not leave
        registerSummons(modBus);
        BestiaryDataRegistry.ATTACHMENTS.register(modBus);
        BestiaryItemsRegistry.ITEMS.register(modBus);
        modBus.addListener(
                BuildCreativeModeTabContentsEvent.class,
                event -> {
                    if (!event.getTabKey().equals(CreativeModeTabs.INGREDIENTS)) return;
                    event.accept(BestiaryItemsRegistry.WARDENS_HEART.get());
                    event.accept(BestiaryItemsRegistry.ELDER_GUARDIAN_EYE.get());
                });
        TrophyDropHandler trophy = new TrophyDropHandler(id -> offers.settings(id).trophy());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, LivingDropsEvent.class, trophy::onDrops);
        KillCounterHandler kills = new KillCounterHandler(repository, offers, accounts, feed::line);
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
                    // on joining and after a reload
                    e.getRelevantPlayers().forEach(this::sayWhetherOffered);
                });
        NeoForge.EVENT_BUS.addListener(
                PlayerContainerEvent.Open.class,
                e -> {
                    // an opening Codex hears of a config file edited since
                    if (e.getContainer() instanceof CodexSessionState
                            && e.getEntity() instanceof ServerPlayer player) {
                        sayWhetherOffered(player);
                    }
                });
    }

    /** The sigil item and what keeps a summoned creature's drops as the pack says. */
    private void registerSummons(IEventBus modBus) {
        SummonItemsRegistry.COMPONENTS.register(modBus);
        SummonItemsRegistry.ITEMS.register(modBus);
        SummonedLootHandler loot = new SummonedLootHandler(summonRules());
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, MobSplitEvent.class, SummonMarkHandler::onSplit);
        NeoForge.EVENT_BUS.addListener(
                LivingConversionEvent.Post.class, SummonMarkHandler::onConversion);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LivingDropsEvent.class, loot::onDrops);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, LivingExperienceDropEvent.class, loot::onExperience);
        SummonGriefHandler grief = new SummonGriefHandler();
        modBus.addListener(
                FMLCommonSetupEvent.class,
                e -> {
                    // NeoForge itself logs and rethrows what queued work throws
                    var unused = e.enqueueWork(grief::registerRule);
                });
        NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent.class, grief::onJoin);
        NeoForge.EVENT_BUS.addListener(EntityMobGriefingEvent.class, grief::onGrief);
    }

    /** Adds the Bestiary tab, shown while the server says the pack has the page. */
    @Override
    public void registerTabs(IEventBus modBus, HubTabsRegistry tabs) {
        BestiaryTabHandler bestiary = new BestiaryTabHandler(feedback);
        bestiary.register(tabs);
        tabs.offerFaces(new BestiaryFacesGateway(), bestiary::offered);
        client = Optional.of(bestiary);
    }

    /** Tells a player's game whether to show the Bestiary. */
    private void sayWhetherOffered(ServerPlayer player) {
        PacketDistributor.sendToPlayer(
                player, new BestiaryOfferedPayload(repository.rules().enabled()));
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
                BestiaryOfferedPayload.TYPE,
                BestiaryOfferedPayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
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
    private SummonRulesRepository summonRules() {
        return new SummonRulesRepository() {
            /** Whether the creature has a sigil. */
            @Override
            public boolean allows(String entityId) {
                return CreatureCatalogService.has(entityId) && offers.settings(entityId).sigil();
            }

            /** The creature's loot settings. */
            @Override
            public LootRuleEntity loot(String entityId) {
                CreatureSettingsEntity settings = offers.settings(entityId);
                return new LootRuleEntity(settings.loot(), settings.keep());
            }
        };
    }

    /** Only a creature the player has met can be pinned, so the list cannot be flooded. */
    private void pin(ServerPlayer player, String entityId) {
        PlayerKillBookRepository book = new PlayerKillBookRepository(player);
        if (!CreatureCatalogService.has(entityId) || !book.of(entityId).revealed()) return;
        book.toggleFavourite(entityId);
        PacketDistributor.sendToPlayer(
                player, new FavouritePayload(entityId, book.favourite(entityId)));
    }

    /** Sells sigils if the server's own rules allow it, and says how it went. */
    private void buySigils(ServerPlayer player, String entityId, int count) {
        ResourceLocation target = ResourceLocation.tryParse(entityId);
        if (!repository.rules().enabled()
                || target == null
                || !CreatureCatalogService.has(entityId)) {
            return;
        }
        Optional<Failure> failure =
                buy.execute(
                        new BuySigilParams(
                                offers.settings(entityId),
                                new PlayerKillBookRepository(player).of(entityId),
                                offers.offer(entityId).price(),
                                count,
                                accounts.of(player),
                                many ->
                                        ItemHandlerHelper.giveItemToPlayer(
                                                player, SigilService.of(target, many))));
        PacketDistributor.sendToPlayer(
                player,
                new PurchasePayload(
                        failure.isEmpty() ? count : 0,
                        failure.map(f -> f.reason().name()).orElse("")));
    }
}
