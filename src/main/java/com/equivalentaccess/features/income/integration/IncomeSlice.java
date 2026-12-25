package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.condition.domain.StatSource;
import com.equivalentaccess.features.income.client.LedgerClient;
import com.equivalentaccess.features.income.data.GeneratorsModel;
import com.equivalentaccess.features.income.data.IncomeSettingsModel;
import com.equivalentaccess.features.income.data.JsonGeneratorRepository;
import com.equivalentaccess.features.income.data.JsonIncomeSettingsRepository;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.IncomeRate;
import com.equivalentaccess.features.income.domain.IncomeSettingsRepository;
import com.equivalentaccess.features.income.usecases.BuyGeneratorUseCase;
import com.equivalentaccess.features.income.usecases.GrantGeneratorUseCase;
import com.equivalentaccess.features.income.usecases.PayIncomeParams;
import com.equivalentaccess.features.income.usecases.PayIncomeUseCase;
import com.equivalentaccess.shared.codex.HubTabs;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.equivalentaccess.shared.platform.GameThread;
import com.equivalentaccess.shared.platform.ModPaths;
import com.equivalentaccess.shared.platform.ProjectE;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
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
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The estate: a passive base income ({@code income.json}) plus virtual generators bought with EMC
 * ({@code generators.json}). Nothing exists in the world. Deeds give a generator for free.
 */
public final class IncomeSlice implements FeatureSlice {
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, ModConstants.MOD_ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ModConstants.MOD_ID);

    /** Which generator a deed gives. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            DEED_GENERATOR =
                    COMPONENTS.registerComponentType(
                            "generator",
                            b ->
                                    b.persistent(Codec.STRING)
                                            .networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** Generators owned, by id. */
    public static final Supplier<AttachmentType<Map<String, Integer>>> OWNED =
            ATTACHMENTS.register(
                    "generators_owned",
                    () ->
                            AttachmentType.<Map<String, Integer>>builder(
                                            () -> new HashMap<String, Integer>())
                                    .serialize(
                                            Codec.unboundedMap(Codec.STRING, Codec.INT)
                                                    .xmap(
                                                            m ->
                                                                    (Map<String, Integer>)
                                                                            new HashMap<>(m),
                                                            m -> m))
                                    .copyOnDeath()
                                    .build());

    /** EMC the estate has ever paid. */
    public static final Supplier<AttachmentType<Long>> EARNED =
            ATTACHMENTS.register(
                    "income_earned",
                    () ->
                            AttachmentType.builder(() -> 0L)
                                    .serialize(Codec.LONG)
                                    .copyOnDeath()
                                    .build());

    /** The fraction of an EMC not yet paid, in EMC-ticks. */
    public static final Supplier<AttachmentType<Long>> CARRY =
            ATTACHMENTS.register(
                    "income_carry",
                    () ->
                            AttachmentType.builder(() -> 0L)
                                    .serialize(Codec.LONG)
                                    .copyOnDeath()
                                    .build());

    private final DeferredRegister.Items items = DeferredRegister.createItems(ModConstants.MOD_ID);
    private final GeneratorRepository generators =
            new JsonGeneratorRepository(
                    new ReloadingConfig<>(
                            new JsonFileSource<>(
                                    ModPaths.config("generators.json"),
                                    IncomeConstants.GENERATORS_SAMPLE,
                                    GeneratorsModel::fromJson),
                            GeneratorsModel::toEntity,
                            List.of(),
                            System::currentTimeMillis));
    private final IncomeSettingsRepository settings =
            new JsonIncomeSettingsRepository(
                    new ReloadingConfig<>(
                            new JsonFileSource<>(
                                    ModPaths.config("income.json"),
                                    IncomeConstants.INCOME_SAMPLE,
                                    IncomeSettingsModel::fromJson),
                            IncomeSettingsModel::toEntity,
                            IncomeSettingsModel.fromJson(new JsonObject()).toEntity(),
                            System::currentTimeMillis));
    private final IncomeRate rate = new IncomeRate(generators, settings);
    private final PayIncomeUseCase pay = new PayIncomeUseCase(settings, rate);
    private final ProjectE projectE;
    private final LedgerService ledger;
    private final DeferredHolder<Item, GeneratorDeedItem> deed;
    private Optional<LedgerClient> client = Optional.empty();

    /** Income paid and charged through ProjectE. */
    public IncomeSlice(ProjectE projectE) {
        this.projectE = projectE;
        this.ledger =
                new LedgerService(generators, rate, new BuyGeneratorUseCase(generators), projectE);
        GrantGeneratorUseCase grant = new GrantGeneratorUseCase(generators);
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
    }

    /** Adds what only a physical client has. */
    @Override
    public void registerClient(IEventBus modBus, HubTabs tabs) {
        LedgerClient ledgerClient = new LedgerClient();
        ledgerClient.register(tabs);
        client = Optional.of(ledgerClient);
    }

    private void onTick(MinecraftServer server) {
        int tick = server.getTickCount();
        if (!pay.isDue(tick)) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            pay.execute(
                    new PayIncomeParams(tick, new PlayerEstate(player), projectE.wallet(player)));
        }
    }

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
                                    if (ctx.player() instanceof ServerPlayer sp) {
                                        ledger.buy(sp, p.generatorId());
                                    }
                                }));
        registrar.playToClient(
                LedgerStatePayload.TYPE,
                LedgerStatePayload.CODEC,
                (p, ctx) -> GameThread.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
    }
}
