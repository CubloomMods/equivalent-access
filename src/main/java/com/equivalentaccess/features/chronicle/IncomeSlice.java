package com.equivalentaccess.features.chronicle;

import com.equivalentaccess.app.TabSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.client.handlers.ChronicleTabHandler;
import com.equivalentaccess.features.chronicle.data.codecs.StoredIncomeCodec;
import com.equivalentaccess.features.chronicle.data.models.ChronicleModel;
import com.equivalentaccess.features.chronicle.data.repositories.JsonChronicleRepository;
import com.equivalentaccess.features.chronicle.data.repositories.ScaledStoryRepository;
import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.features.chronicle.domain.services.IncomeRateService;
import com.equivalentaccess.features.chronicle.domain.services.StoryStoresService;
import com.equivalentaccess.features.chronicle.domain.usecases.BuyStoryUseCase;
import com.equivalentaccess.features.chronicle.domain.usecases.CollectIncomeUseCase;
import com.equivalentaccess.features.chronicle.domain.usecases.GrantStoryUseCase;
import com.equivalentaccess.features.chronicle.domain.usecases.PayIncomeParams;
import com.equivalentaccess.features.chronicle.domain.usecases.PayIncomeUseCase;
import com.equivalentaccess.features.chronicle.game.handlers.FullNoticesHandler;
import com.equivalentaccess.features.chronicle.game.items.KeepsakeItem;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleBuyPayload;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleCollectPayload;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleFullPayload;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleRequestPayload;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleStatePayload;
import com.equivalentaccess.features.chronicle.game.repositories.PlayerChronicleRepository;
import com.equivalentaccess.features.chronicle.game.services.ChronicleService;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.economy.domain.gateways.StatGateway;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.equivalentaccess.shared.platform.codecs.CountCodec;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import com.equivalentaccess.shared.platform.handlers.PackModelsHandler;
import com.equivalentaccess.shared.settings.repositories.WorldSettingsRepository;
import com.equivalentaccess.shared.throttles.RequestThrottle;
import com.mojang.serialization.Codec;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The chronicle: a passive base income plus virtual stories bought with coins, both set in {@code
 * chronicle/stories.json}. Nothing exists in the world. Keepsakes give a story for free.
 */
public final class IncomeSlice implements TabSlice {
    /** Where the keepsake's item data types are registered. */
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, Constants.Mod.MOD_ID);

    /** Where the saved chronicle is registered. */
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.Mod.MOD_ID);

    /** Which story a keepsake gives. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            KEEPSAKE_STORY =
                    COMPONENTS.registerComponentType(
                            "story",
                            b ->
                                    b.persistent(Codec.STRING)
                                            .networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** Stories owned, by id. */
    public static final Supplier<AttachmentType<Map<String, Integer>>> OWNED =
            ATTACHMENTS.register(
                    "stories_owned",
                    () ->
                            AttachmentType.<Map<String, Integer>>builder(
                                            () -> new HashMap<String, Integer>())
                                    .serialize(CountCodec.INSTANCE)
                                    .copyOnDeath()
                                    .build());

    /** What each story holds until it is collected. */
    public static final Supplier<AttachmentType<Map<String, StoredIncomeEntity>>> STORED =
            ATTACHMENTS.register(
                    "income_stored",
                    () ->
                            AttachmentType.<Map<String, StoredIncomeEntity>>builder(
                                            () -> new HashMap<String, StoredIncomeEntity>())
                                    .serialize(StoredIncomeCodec.INSTANCE)
                                    .copyOnDeath()
                                    .build());

    /** Money the chronicle has ever paid. */
    public static final Supplier<AttachmentType<Long>> EARNED =
            ATTACHMENTS.register(
                    "income_earned",
                    () ->
                            AttachmentType.builder(() -> 0L)
                                    .serialize(Codec.LONG)
                                    .copyOnDeath()
                                    .build());

    /** The fraction of one not yet paid, in money-ticks. */
    public static final Supplier<AttachmentType<Long>> CARRY =
            ATTACHMENTS.register(
                    "income_carry",
                    () ->
                            AttachmentType.builder(() -> 0L)
                                    .serialize(Codec.LONG)
                                    .copyOnDeath()
                                    .build());

    /** Where the keepsake item is registered. */
    private final DeferredRegister.Items items = DeferredRegister.createItems(Constants.Mod.MOD_ID);

    /** The pack's chronicle file: its stories and settings. */
    private final StoryRepository stories;

    /** What a chronicle earns. */
    private final IncomeRateService rate;

    /** What each story holds. */
    private final StoryStoresService stores;

    /** Keeps a client's requests from being answered too often. */
    private final RequestThrottle requests = new RequestThrottle(Constants.Income.REQUEST_TICKS);

    /**
     * Keeps purchases and collections, which each answer with the whole chronicle, apart in time.
     */
    private final RequestThrottle actions = new RequestThrottle(Constants.Income.ACTION_TICKS);

    /** Says when a story fills. */
    private final FullNoticesHandler notices;

    /** Pays what is due. */
    private final PayIncomeUseCase pay;

    /** The player's sounds, on a client. */
    private final ClientFeedbackService feedback;

    /** The players' money. */
    private final AccountsService accounts;

    /** Lists and sells stories. */
    private final ChronicleService service;

    /** The Keepsake. */
    private final DeferredHolder<Item, KeepsakeItem> keepsake;

    /** The Chronicle tab, only on a client. */
    private Optional<ChronicleTabHandler> client = Optional.empty();

    /** Income paid into and charged from {@code accounts}. */
    public IncomeSlice(
            AccountsService accounts,
            ClientFeedbackService feedback,
            ConfigSourcesService sources,
            WorldSettingsRepository world) {
        JsonChronicleRepository chronicle =
                new JsonChronicleRepository(
                        sources.file(Constants.Income.FILE, ChronicleModel::fromJson),
                        () -> System.nanoTime() / 1_000_000);
        this.stories = new ScaledStoryRepository(chronicle, world::generatorIncome);
        this.rate = new IncomeRateService(stories, chronicle);
        this.stores = new StoryStoresService(chronicle);
        this.notices = new FullNoticesHandler(stories, stores);
        this.pay = new PayIncomeUseCase(rate, stories, stores);
        this.accounts = accounts;
        this.feedback = feedback;
        this.service =
                new ChronicleService(
                        stories,
                        rate,
                        new BuyStoryUseCase(stories, stores, chronicle),
                        chronicle,
                        stores,
                        new CollectIncomeUseCase(stories, stores),
                        accounts);
        GrantStoryUseCase grant = new GrantStoryUseCase(stories, stores);
        this.keepsake =
                items.register(
                        "keepsake",
                        () -> new KeepsakeItem(new Item.Properties().stacksTo(16), stories, grant));
    }

    /** The statistics this feature offers to requirements: income, stories and earned. */
    public Map<String, StatGateway<ServerPlayer>> statistics() {
        return Map.of(
                "income", p -> BigInteger.valueOf(rate.perMinute(new PlayerChronicleRepository(p))),
                "stories", p -> BigInteger.valueOf(new PlayerChronicleRepository(p).totalOwned()),
                "earned", p -> BigInteger.valueOf(new PlayerChronicleRepository(p).earned()));
    }

    /** Returns "income". */
    @Override
    public String name() {
        return "income";
    }

    /** Adds the registrations, listeners and messages both sides need. */
    @Override
    public void registerClient(IEventBus modBus) {
        PackModelsHandler.register(
                modBus, keepsake, stack -> Optional.ofNullable(stack.get(KEEPSAKE_STORY.get())));
    }

    @Override
    public void registerCommon(IEventBus modBus) {
        COMPONENTS.register(modBus);
        items.register(modBus);
        ATTACHMENTS.register(modBus);
        modBus.addListener(RegisterPayloadHandlersEvent.class, this::registerMessages);
        modBus.addListener(
                BuildCreativeModeTabContentsEvent.class,
                event -> {
                    if (!event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) return;
                    for (StoryEntity g : stories.all()) {
                        ItemStack stack = new ItemStack(keepsake.get());
                        stack.set(KEEPSAKE_STORY.get(), g.id());
                        event.accept(stack);
                    }
                });
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, e -> onTick(e.getServer()));
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, this::onJoined);
        NeoForge.EVENT_BUS.addListener(PlayerContainerEvent.Open.class, this::onCodexOpened);
        NeoForge.EVENT_BUS.addListener(
                PlayerEvent.PlayerLoggedOutEvent.class,
                e -> {
                    notices.forget(e.getEntity().getUUID());
                    requests.forget(e.getEntity().getUUID());
                    actions.forget(e.getEntity().getUUID());
                });
    }

    /** Adds what only a physical client has. */
    @Override
    public void registerTabs(IEventBus modBus, HubTabsRegistry tabs) {
        ChronicleTabHandler chronicleClient = new ChronicleTabHandler(feedback);
        chronicleClient.register(tabs);
        client = Optional.of(chronicleClient);
    }

    /** Pays everyone when a payment is due. */
    private void onTick(MinecraftServer server) {
        int tick = server.getTickCount();
        if (tick % Constants.Income.TICKS_PER_PAYOUT != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            pay.execute(
                    new PayIncomeParams(
                            tick,
                            new PlayerChronicleRepository(player),
                            accounts.of(player),
                            gameTime(player)));
            notices.check(player);
            // keeps the tab's count of full stories right on every tab
            if (CodexSessionState.isOpenFor(player)) service.sendState(player);
        }
    }

    /** Sends the chronicle on joining, so that the first Codex opens with its tab. */
    private void onJoined(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            service.sendState(player);
        }
    }

    /** Tells an opening Codex about the chronicle, so that it knows whether to offer the tab. */
    private void onCodexOpened(PlayerContainerEvent.Open event) {
        if (event.getContainer() instanceof CodexSessionState
                && event.getEntity() instanceof ServerPlayer sp) {
            service.sendState(sp);
        }
    }

    /** The world's age, which stops with the server: what stores fill by. */
    public static long gameTime(ServerPlayer player) {
        return player.server.overworld().getGameTime();
    }

    /** Registers what the client and server say to each other. */
    private void registerMessages(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(
                ChronicleRequestPayload.TYPE,
                ChronicleRequestPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    // answering walks prices, so only an open Codex, not often
                                    if (ctx.player() instanceof ServerPlayer sp
                                            && CodexSessionState.isOpenFor(sp)
                                            && requests.allows(
                                                    sp.getUUID(), sp.server.getTickCount())) {
                                        service.sendState(sp);
                                    }
                                }));
        registrar.playToServer(
                ChronicleBuyPayload.TYPE,
                ChronicleBuyPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer sp
                                            && CodexSessionState.isOpenFor(sp)
                                            && actions.allows(
                                                    sp.getUUID(), sp.server.getTickCount())) {
                                        service.buy(sp, p.storyId(), p.amount());
                                    }
                                }));
        registrar.playToServer(
                ChronicleCollectPayload.TYPE,
                ChronicleCollectPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer sp
                                            && CodexSessionState.isOpenFor(sp)
                                            && actions.allows(
                                                    sp.getUUID(), sp.server.getTickCount())) {
                                        service.collect(sp, p.storyId());
                                    }
                                }));
        registrar.playToClient(
                ChronicleStatePayload.TYPE,
                ChronicleStatePayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
        registrar.playToClient(
                ChronicleFullPayload.TYPE,
                ChronicleFullPayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
    }
}
