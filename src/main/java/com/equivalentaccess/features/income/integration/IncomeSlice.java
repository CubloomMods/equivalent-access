package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.account.Accounts;
import com.equivalentaccess.features.condition.domain.StatSource;
import com.equivalentaccess.features.income.client.LedgerClient;
import com.equivalentaccess.features.income.data.GeneratorsModel;
import com.equivalentaccess.features.income.data.IncomeSettingsModel;
import com.equivalentaccess.features.income.data.JsonGeneratorRepository;
import com.equivalentaccess.features.income.data.JsonIncomeSettingsRepository;
import com.equivalentaccess.features.income.data.StoredIncomeCodec;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.Holdings;
import com.equivalentaccess.features.income.domain.IncomeRate;
import com.equivalentaccess.features.income.domain.IncomeSettingsRepository;
import com.equivalentaccess.features.income.domain.StoredIncome;
import com.equivalentaccess.features.income.usecases.BuyGeneratorUseCase;
import com.equivalentaccess.features.income.usecases.CollectIncomeUseCase;
import com.equivalentaccess.features.income.usecases.GrantGeneratorUseCase;
import com.equivalentaccess.features.income.usecases.PayIncomeParams;
import com.equivalentaccess.features.income.usecases.PayIncomeUseCase;
import com.equivalentaccess.shared.codex.CodexSession;
import com.equivalentaccess.shared.codex.HubTabs;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.platform.CountCodec;
import com.equivalentaccess.shared.platform.GameThread;
import com.equivalentaccess.shared.platform.ModPaths;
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
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The estate: a passive base income ({@code income.json}) plus virtual generators bought with coins
 * ({@code generators.json}). Nothing exists in the world. Deeds give a generator for free.
 */
public final class IncomeSlice implements FeatureSlice {
    /** Where the deed's item data types are registered. */
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, ModConstants.MOD_ID);

    /** Where the saved estate is registered. */
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ModConstants.MOD_ID);

    /** Which generator a deed gives. */
    static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> DEED_GENERATOR =
            COMPONENTS.registerComponentType(
                    "generator",
                    b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** Generators owned, by id. */
    static final Supplier<AttachmentType<Map<String, Integer>>> OWNED =
            ATTACHMENTS.register(
                    "generators_owned",
                    () ->
                            AttachmentType.<Map<String, Integer>>builder(
                                            () -> new HashMap<String, Integer>())
                                    .serialize(CountCodec.INSTANCE)
                                    .copyOnDeath()
                                    .build());

    /** What each generator holds until it is collected. */
    static final Supplier<AttachmentType<Map<String, StoredIncome>>> STORED =
            ATTACHMENTS.register(
                    "income_stored",
                    () ->
                            AttachmentType.<Map<String, StoredIncome>>builder(
                                            () -> new HashMap<String, StoredIncome>())
                                    .serialize(StoredIncomeCodec.INSTANCE)
                                    .copyOnDeath()
                                    .build());

    /** Copper the estate has ever paid. */
    static final Supplier<AttachmentType<Long>> EARNED =
            ATTACHMENTS.register(
                    "income_earned",
                    () ->
                            AttachmentType.builder(() -> 0L)
                                    .serialize(Codec.LONG)
                                    .copyOnDeath()
                                    .build());

    /** The fraction of a copper not yet paid, in copper-ticks. */
    static final Supplier<AttachmentType<Long>> CARRY =
            ATTACHMENTS.register(
                    "income_carry",
                    () ->
                            AttachmentType.builder(() -> 0L)
                                    .serialize(Codec.LONG)
                                    .copyOnDeath()
                                    .build());

    /** Where the deed item is registered. */
    private final DeferredRegister.Items items = DeferredRegister.createItems(ModConstants.MOD_ID);

    /** The pack's generators. */
    private final GeneratorRepository generators =
            new JsonGeneratorRepository(
                    new JsonFileSource<>(
                            ModPaths.config("generators.json"),
                            IncomeConstants.GENERATORS_SAMPLE,
                            GeneratorsModel::fromJson),
                    () -> System.nanoTime() / 1_000_000);

    /** The pack's income settings. */
    private final IncomeSettingsRepository settings =
            new JsonIncomeSettingsRepository(
                    new JsonFileSource<>(
                            ModPaths.config("income.json"),
                            IncomeConstants.INCOME_SAMPLE,
                            IncomeSettingsModel::fromJson),
                    () -> System.nanoTime() / 1_000_000);

    /** What an estate earns. */
    private final IncomeRate rate = new IncomeRate(generators, settings);

    /** What each generator holds. */
    private final Holdings holdings = new Holdings(settings);

    /** Pays what is due. */
    private final PayIncomeUseCase pay = new PayIncomeUseCase(settings, rate, generators, holdings);

    /** The players' money. */
    private final Accounts accounts;

    /** Lists and sells generators. */
    private final LedgerService ledger;

    /** The Generator Deed. */
    private final DeferredHolder<Item, GeneratorDeedItem> deed;

    /** The Estate tab, only on a client. */
    private Optional<LedgerClient> client = Optional.empty();

    /** Income paid into and charged from {@code accounts}. */
    public IncomeSlice(Accounts accounts) {
        this.accounts = accounts;
        this.ledger =
                new LedgerService(
                        generators,
                        rate,
                        new BuyGeneratorUseCase(generators, holdings),
                        holdings,
                        new CollectIncomeUseCase(generators, holdings),
                        accounts);
        GrantGeneratorUseCase grant = new GrantGeneratorUseCase(generators, holdings);
        this.deed =
                items.register(
                        "generator_deed",
                        () ->
                                new GeneratorDeedItem(
                                        new Item.Properties().stacksTo(16), generators, grant));
    }

    /** The statistics this feature offers to requirements: income, generators and earned. */
    public Map<String, StatSource<ServerPlayer>> statistics() {
        return Map.of(
                "income", p -> BigInteger.valueOf(rate.perMinute(new PlayerEstate(p))),
                "generators", p -> BigInteger.valueOf(new PlayerEstate(p).totalOwned()),
                "earned", p -> BigInteger.valueOf(new PlayerEstate(p).earned()));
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
                    for (Generator g : generators.all()) {
                        ItemStack stack = new ItemStack(deed.get());
                        stack.set(DEED_GENERATOR.get(), g.id());
                        event.accept(stack);
                    }
                });
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, e -> onTick(e.getServer()));
        NeoForge.EVENT_BUS.addListener(PlayerContainerEvent.Open.class, this::onCodexOpened);
    }

    /** Adds what only a physical client has. */
    @Override
    public void registerClient(IEventBus modBus, HubTabs tabs) {
        LedgerClient ledgerClient = new LedgerClient();
        ledgerClient.register(tabs);
        client = Optional.of(ledgerClient);
    }

    /** Pays everyone when a payment is due. */
    private void onTick(MinecraftServer server) {
        int tick = server.getTickCount();
        if (!settings.get().isDue(tick)) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            pay.execute(
                    new PayIncomeParams(
                            tick, new PlayerEstate(player), accounts.of(player), gameTime(player)));
        }
    }

    /** Tells an opening Codex about the estate, so that it knows whether to offer the tab. */
    private void onCodexOpened(PlayerContainerEvent.Open event) {
        if (event.getContainer() instanceof CodexSession
                && event.getEntity() instanceof ServerPlayer sp) {
            ledger.sendState(sp);
        }
    }

    /** The world's age, which stops with the server: what stores fill by. */
    static long gameTime(ServerPlayer player) {
        return player.server.overworld().getGameTime();
    }

    /** Registers what the client and server say to each other. */
    private void registerMessages(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(
                LedgerRequestPayload.TYPE,
                LedgerRequestPayload.CODEC,
                (p, ctx) ->
                        GameThread.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer sp)
                                        ledger.sendState(sp);
                                }));
        registrar.playToServer(
                LedgerBuyPayload.TYPE,
                LedgerBuyPayload.CODEC,
                (p, ctx) ->
                        GameThread.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer sp
                                            && CodexSession.isOpenFor(sp)) {
                                        ledger.buy(sp, p.generatorId(), p.amount());
                                    }
                                }));
        registrar.playToServer(
                LedgerCollectPayload.TYPE,
                LedgerCollectPayload.CODEC,
                (p, ctx) ->
                        GameThread.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer sp
                                            && CodexSession.isOpenFor(sp)) {
                                        ledger.collect(sp, p.generatorId());
                                    }
                                }));
        registrar.playToClient(
                LedgerStatePayload.TYPE,
                LedgerStatePayload.CODEC,
                (p, ctx) -> GameThread.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
    }
}
