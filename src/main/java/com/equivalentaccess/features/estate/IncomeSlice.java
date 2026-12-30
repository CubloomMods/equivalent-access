package com.equivalentaccess.features.estate;

import com.equivalentaccess.app.TabSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.economy.domain.gateways.StatGateway;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.features.estate.client.handlers.EstateTabHandler;
import com.equivalentaccess.features.estate.data.codecs.StoredIncomeCodec;
import com.equivalentaccess.features.estate.data.models.EstateModel;
import com.equivalentaccess.features.estate.data.repositories.JsonEstateRepository;
import com.equivalentaccess.features.estate.data.repositories.ScaledHoldingRepository;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.services.HoldingStoresService;
import com.equivalentaccess.features.estate.domain.services.IncomeRateService;
import com.equivalentaccess.features.estate.domain.usecases.BuyHoldingUseCase;
import com.equivalentaccess.features.estate.domain.usecases.CollectIncomeUseCase;
import com.equivalentaccess.features.estate.domain.usecases.GrantHoldingUseCase;
import com.equivalentaccess.features.estate.domain.usecases.PayIncomeParams;
import com.equivalentaccess.features.estate.domain.usecases.PayIncomeUseCase;
import com.equivalentaccess.features.estate.game.handlers.FullNoticesHandler;
import com.equivalentaccess.features.estate.game.items.HoldingDeedItem;
import com.equivalentaccess.features.estate.game.payloads.EstateBuyPayload;
import com.equivalentaccess.features.estate.game.payloads.EstateCollectPayload;
import com.equivalentaccess.features.estate.game.payloads.EstateFullPayload;
import com.equivalentaccess.features.estate.game.payloads.EstateRequestPayload;
import com.equivalentaccess.features.estate.game.payloads.EstateStatePayload;
import com.equivalentaccess.features.estate.game.repositories.PlayerEstateRepository;
import com.equivalentaccess.features.estate.game.services.EstateService;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.equivalentaccess.shared.platform.codecs.CountCodec;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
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
 * The estate: a passive base income plus virtual holdings bought with coins, both set in {@code
 * estate/holdings.json}. Nothing exists in the world. Deeds give a holding for free.
 */
public final class IncomeSlice implements TabSlice {
    /** Where the deed's item data types are registered. */
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, Constants.Mod.MOD_ID);

    /** Where the saved estate is registered. */
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.Mod.MOD_ID);

    /** Which holding a deed gives. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            DEED_HOLDING =
                    COMPONENTS.registerComponentType(
                            "holding",
                            b ->
                                    b.persistent(Codec.STRING)
                                            .networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** Holdings owned, by id. */
    public static final Supplier<AttachmentType<Map<String, Integer>>> OWNED =
            ATTACHMENTS.register(
                    "holdings_owned",
                    () ->
                            AttachmentType.<Map<String, Integer>>builder(
                                            () -> new HashMap<String, Integer>())
                                    .serialize(CountCodec.INSTANCE)
                                    .copyOnDeath()
                                    .build());

    /** What each holding holds until it is collected. */
    public static final Supplier<AttachmentType<Map<String, StoredIncomeEntity>>> STORED =
            ATTACHMENTS.register(
                    "income_stored",
                    () ->
                            AttachmentType.<Map<String, StoredIncomeEntity>>builder(
                                            () -> new HashMap<String, StoredIncomeEntity>())
                                    .serialize(StoredIncomeCodec.INSTANCE)
                                    .copyOnDeath()
                                    .build());

    /** Money the estate has ever paid. */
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

    /** Where the deed item is registered. */
    private final DeferredRegister.Items items = DeferredRegister.createItems(Constants.Mod.MOD_ID);

    /** The pack's estate file: its holdings and settings. */
    private final HoldingRepository holdings;

    /** What an estate earns. */
    private final IncomeRateService rate;

    /** What each holding holds. */
    private final HoldingStoresService stores;

    /** Keeps a client's requests from being answered too often. */
    private final RequestThrottle requests = new RequestThrottle(Constants.Income.REQUEST_TICKS);

    /** Keeps purchases and collections, which each answer with the whole estate, apart in time. */
    private final RequestThrottle actions = new RequestThrottle(Constants.Income.ACTION_TICKS);

    /** Says when a holding fills. */
    private final FullNoticesHandler notices;

    /** Pays what is due. */
    private final PayIncomeUseCase pay;

    /** The player's sounds, on a client. */
    private final ClientFeedbackService feedback;

    /** The players' money. */
    private final AccountsService accounts;

    /** Lists and sells holdings. */
    private final EstateService service;

    /** The Holding Deed. */
    private final DeferredHolder<Item, HoldingDeedItem> deed;

    /** The Estate tab, only on a client. */
    private Optional<EstateTabHandler> client = Optional.empty();

    /** Income paid into and charged from {@code accounts}. */
    public IncomeSlice(
            AccountsService accounts,
            ClientFeedbackService feedback,
            ConfigSourcesService sources,
            WorldSettingsRepository world) {
        JsonEstateRepository estate =
                new JsonEstateRepository(
                        sources.file(Constants.Income.FILE, EstateModel::fromJson),
                        () -> System.nanoTime() / 1_000_000);
        this.holdings = new ScaledHoldingRepository(estate, world::generatorIncome);
        this.rate = new IncomeRateService(holdings, estate);
        this.stores = new HoldingStoresService(estate);
        this.notices = new FullNoticesHandler(holdings, stores);
        this.pay = new PayIncomeUseCase(rate, holdings, stores);
        this.accounts = accounts;
        this.feedback = feedback;
        this.service =
                new EstateService(
                        holdings,
                        rate,
                        new BuyHoldingUseCase(holdings, stores, estate),
                        estate,
                        stores,
                        new CollectIncomeUseCase(holdings, stores),
                        accounts);
        GrantHoldingUseCase grant = new GrantHoldingUseCase(holdings, stores);
        this.deed =
                items.register(
                        "holding_deed",
                        () ->
                                new HoldingDeedItem(
                                        new Item.Properties().stacksTo(16), holdings, grant));
    }

    /** The statistics this feature offers to requirements: income, holdings and earned. */
    public Map<String, StatGateway<ServerPlayer>> statistics() {
        return Map.of(
                "income", p -> BigInteger.valueOf(rate.perMinute(new PlayerEstateRepository(p))),
                "holdings", p -> BigInteger.valueOf(new PlayerEstateRepository(p).totalOwned()),
                "earned", p -> BigInteger.valueOf(new PlayerEstateRepository(p).earned()));
    }

    /** Returns "income". */
    @Override
    public String name() {
        return "income";
    }

    /** Adds the registrations, listeners and messages both sides need. */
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
                    for (HoldingEntity g : holdings.all()) {
                        ItemStack stack = new ItemStack(deed.get());
                        stack.set(DEED_HOLDING.get(), g.id());
                        event.accept(stack);
                    }
                });
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, e -> onTick(e.getServer()));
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
        EstateTabHandler estateClient = new EstateTabHandler(feedback);
        estateClient.register(tabs);
        client = Optional.of(estateClient);
    }

    /** Pays everyone when a payment is due. */
    private void onTick(MinecraftServer server) {
        int tick = server.getTickCount();
        if (tick % Constants.Income.TICKS_PER_PAYOUT != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            pay.execute(
                    new PayIncomeParams(
                            tick,
                            new PlayerEstateRepository(player),
                            accounts.of(player),
                            gameTime(player)));
            notices.check(player);
            // keeps the tab's count of full holdings right on every tab
            if (CodexSessionState.isOpenFor(player)) service.sendState(player);
        }
    }

    /** Tells an opening Codex about the estate, so that it knows whether to offer the tab. */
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
                EstateRequestPayload.TYPE,
                EstateRequestPayload.CODEC,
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
                EstateBuyPayload.TYPE,
                EstateBuyPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer sp
                                            && CodexSessionState.isOpenFor(sp)
                                            && actions.allows(
                                                    sp.getUUID(), sp.server.getTickCount())) {
                                        service.buy(sp, p.holdingId(), p.amount());
                                    }
                                }));
        registrar.playToServer(
                EstateCollectPayload.TYPE,
                EstateCollectPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer sp
                                            && CodexSessionState.isOpenFor(sp)
                                            && actions.allows(
                                                    sp.getUUID(), sp.server.getTickCount())) {
                                        service.collect(sp, p.holdingId());
                                    }
                                }));
        registrar.playToClient(
                EstateStatePayload.TYPE,
                EstateStatePayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
        registrar.playToClient(
                EstateFullPayload.TYPE,
                EstateFullPayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
    }
}
