package com.equivalentaccess.features.economy;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.data.datasources.ReportFileDataSource;
import com.equivalentaccess.features.economy.data.datasources.ValuesFileDataSource;
import com.equivalentaccess.features.economy.data.models.DefaultValuesModel;
import com.equivalentaccess.features.economy.data.models.EconomyModel;
import com.equivalentaccess.features.economy.data.models.KnowledgeSetsModel;
import com.equivalentaccess.features.economy.data.models.ValuesModel;
import com.equivalentaccess.features.economy.data.models.VoucherTiersModel;
import com.equivalentaccess.features.economy.data.repositories.FileValueReportRepository;
import com.equivalentaccess.features.economy.data.repositories.JsonEconomyRepository;
import com.equivalentaccess.features.economy.data.repositories.JsonKnowledgeSetRepository;
import com.equivalentaccess.features.economy.data.repositories.JsonOverrideRepository;
import com.equivalentaccess.features.economy.domain.calculators.SteepTablesCalculator;
import com.equivalentaccess.features.economy.domain.calculators.ValueTyposCalculator;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.ShippedValuesEntity;
import com.equivalentaccess.features.economy.domain.repositories.KnowledgeSetRepository;
import com.equivalentaccess.features.economy.domain.services.ItemValuesService;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import com.equivalentaccess.features.economy.domain.states.ClientAccountState;
import com.equivalentaccess.features.economy.domain.usecases.LearnKnowledgeSetParams;
import com.equivalentaccess.features.economy.domain.usecases.LearnKnowledgeSetUseCase;
import com.equivalentaccess.features.economy.domain.usecases.PayUseCase;
import com.equivalentaccess.features.economy.domain.usecases.ReportValuesUseCase;
import com.equivalentaccess.features.economy.domain.usecases.SetHeldValueUseCase;
import com.equivalentaccess.features.economy.game.commands.BalanceCommand;
import com.equivalentaccess.features.economy.game.commands.HeldValueCommand;
import com.equivalentaccess.features.economy.game.commands.KnowledgeCommand;
import com.equivalentaccess.features.economy.game.commands.PayCommand;
import com.equivalentaccess.features.economy.game.commands.ValueCommand;
import com.equivalentaccess.features.economy.game.gateways.PlayerLearnerGateway;
import com.equivalentaccess.features.economy.game.gateways.RegistryGameItemsGateway;
import com.equivalentaccess.features.economy.game.items.CoinVoucherItem;
import com.equivalentaccess.features.economy.game.items.KnowledgeScrollItem;
import com.equivalentaccess.features.economy.game.mappers.StackDataMapper;
import com.equivalentaccess.features.economy.game.payloads.BalancePayload;
import com.equivalentaccess.features.economy.game.registries.AccountDataRegistry;
import com.equivalentaccess.features.economy.game.registries.KnowledgeItemsRegistry;
import com.equivalentaccess.features.economy.game.registries.VoucherItemsRegistry;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.features.economy.game.services.KnowledgeTeacherService;
import com.equivalentaccess.shared.config.datasources.JsonResourceDataSource;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import com.equivalentaccess.shared.platform.handlers.PackModelsHandler;
import com.equivalentaccess.shared.settings.repositories.WorldSettingsRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * The economy: item values and the percentages they are traded at, every player's account, coin
 * vouchers, Knowledge Scrolls and the learn command.
 */
public final class EconomySlice implements FeatureSlice, KnowledgeTeacherService {
    /** The game's items and recipes. */
    private final RegistryGameItemsGateway game = new RegistryGameItemsGateway();

    /** The values the mod ships. */
    private final ShippedValuesEntity shipped = shipped();

    /** The pack's changes to values. */
    private final JsonOverrideRepository overrides;

    /** What everything costs and pays. */
    private final PriceListService prices;

    /** The value commands. */
    private final ValueCommand command;

    /** The commands that price the item in hand. */
    private final HeldValueCommand held;

    /** Loads the shipped values; the mod cannot run without them. */
    private static ShippedValuesEntity shipped() {
        try {
            return new JsonResourceDataSource<>(
                            Constants.Value.DEFAULT_VALUES, DefaultValuesModel::fromJson)
                    .read();
        } catch (ConfigException ex) {
            // the file is part of the jar, so this is a broken build and not something to survive
            throw new IllegalStateException(ex);
        }
    }

    /** The shipped voucher tiers; the mod cannot register its items without them. */
    private static List<Map.Entry<String, Long>> voucherTiers() {
        try {
            return new JsonResourceDataSource<>(
                            Constants.Value.VOUCHERS, VoucherTiersModel::fromJson)
                    .read()
                    .tiers();
        } catch (ConfigException ex) {
            // the file is part of the jar, so this is a broken build and not something to survive
            throw new IllegalStateException(ex);
        }
    }

    /** Prices that sell at the default percentage, whatever the world says. */
    private final PriceListService standardPrices;

    /** Every player's account, handed to the features that charge or pay. */
    private final AccountsService accounts = new AccountsService();

    /** What this client was last told about its own account. */
    private final ClientAccountState client = new ClientAccountState();

    /** The pack's knowledge sets. */
    private final KnowledgeSetRepository sets;

    /** Teaches a set. */
    private final LearnKnowledgeSetUseCase learn;

    /** The Knowledge Scroll. */
    private final DeferredHolder<Item, KnowledgeScrollItem> scroll;

    /** The voucher item of each tier, in order. */
    private final Map<String, DeferredHolder<Item, CoinVoucherItem>> vouchers =
            new LinkedHashMap<>();

    /** Builds the economy and registers its items. */
    public EconomySlice(ConfigSourcesService sources, WorldSettingsRepository world) {
        this.overrides =
                new JsonOverrideRepository(
                        sources.fileAndFolder(
                                Constants.Value.VALUES_NAME,
                                Constants.Value.VALUES_SECTION,
                                Constants.Value.NO_VALUES,
                                ValuesModel::fromJson),
                        new ValuesFileDataSource(
                                ModPathCalculator.config(Constants.Value.VALUES_FILE),
                                ModPathCalculator.config(Constants.Value.VALUES_NAME)),
                        () -> System.nanoTime() / 1_000_000);
        ItemValuesService values = new ItemValuesService(shipped, overrides, game);
        JsonEconomyRepository economy =
                new JsonEconomyRepository(
                        sources.file(Constants.Value.ECONOMY_FILE, EconomyModel::fromJson),
                        () -> System.nanoTime() / 1_000_000,
                        world::sellPercent);
        this.prices = new PriceListService(values, economy);
        this.standardPrices =
                new PriceListService(
                        values,
                        () ->
                                new EconomySettingsEntity(
                                        Constants.Value.DEFAULT_SELL_PERCENT,
                                        economy.get().money()));
        this.command =
                new ValueCommand(
                        overrides,
                        prices,
                        new ReportValuesUseCase(
                                prices,
                                new FileValueReportRepository(
                                        new ReportFileDataSource(
                                                ModPathCalculator.config(
                                                        Constants.Value.REPORTS_FOLDER)))));
        this.held = new HeldValueCommand(new SetHeldValueUseCase(overrides, game), prices);
        this.sets =
                new JsonKnowledgeSetRepository(
                        sources.file(Constants.Knowledge.FILE, KnowledgeSetsModel::fromJson),
                        () -> System.nanoTime() / 1_000_000);
        this.learn = new LearnKnowledgeSetUseCase(sets);
        this.scroll =
                KnowledgeItemsRegistry.ITEMS.register(
                        "knowledge_scroll",
                        () ->
                                new KnowledgeScrollItem(
                                        new Item.Properties()
                                                .stacksTo(16)
                                                .component(
                                                        KnowledgeItemsRegistry.SET.get(),
                                                        Constants.Knowledge.DEFAULT_SET),
                                        learn,
                                        accounts,
                                        prices));
        for (Map.Entry<String, Long> entry : voucherTiers()) {
            String tier = entry.getKey();
            long amount = entry.getValue();
            vouchers.put(
                    tier,
                    VoucherItemsRegistry.ITEMS.register(
                            "coin_voucher_" + tier,
                            () ->
                                    new CoinVoucherItem(
                                            new Item.Properties()
                                                    .stacksTo(16)
                                                    .component(
                                                            VoucherItemsRegistry.COINS.get(),
                                                            amount),
                                            tier,
                                            accounts)));
        }
    }

    /** The items and tags the values name that the game does not have. */
    @Override
    public List<String> problems(CommandSourceStack source) {
        List<String> problems =
                new ArrayList<>(
                        ValueTyposCalculator.problems(
                                overrides.get(),
                                id -> {
                                    ResourceLocation key = ResourceLocation.tryParse(id);
                                    return key != null
                                            && key.toString().equals(id)
                                            && BuiltInRegistries.ITEM.containsKey(key);
                                },
                                ModList.get()::isLoaded,
                                tag -> !game.tagged(tag).isEmpty(),
                                component ->
                                        StackDataMapper.type(component)
                                                .filter(type -> !type.isTransient())
                                                .isPresent()));
        problems.addAll(SteepTablesCalculator.problems(overrides.get().rules()));
        return problems;
    }

    /** What items cost and pay. */
    public PriceListService prices() {
        return prices;
    }

    /** Prices at the default sale percentage, for what the world's must not move. */
    public PriceListService standardPrices() {
        return standardPrices;
    }

    /** The accounts on the server. */
    public AccountsService accounts() {
        return accounts;
    }

    /** What this client knows of its own account. */
    public ClientAccountState client() {
        return client;
    }

    /** Teaches a set to a player; empty when there is no such set. */
    @Override
    public Optional<Integer> learn(ServerPlayer player, String setId) {
        return learn.execute(
                new LearnKnowledgeSetParams(
                        setId, new PlayerLearnerGateway(accounts, prices, player)));
    }

    /** Returns "economy". */
    @Override
    public String name() {
        return "economy";
    }

    /** Adds the values, the accounts, the vouchers and the scrolls. */
    @Override
    public void registerClient(IEventBus modBus) {
        PackModelsHandler.register(
                modBus,
                scroll,
                stack ->
                        Optional.of(
                                stack.getOrDefault(
                                        KnowledgeItemsRegistry.SET.get(),
                                        Constants.Knowledge.DEFAULT_SET)));
    }

    @Override
    public void registerCommon(IEventBus modBus) {
        registerValues();
        registerAccounts(modBus);
        registerVouchers(modBus);
        registerKnowledge(modBus);
    }

    /** Reads recipes and files once a server runs. */
    private void registerValues() {
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, e -> game.reloaded());
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class,
                e -> {
                    command.register(e.getDispatcher(), e.getBuildContext());
                    held.register(e.getDispatcher());
                });
        NeoForge.EVENT_BUS.addListener(
                ServerAboutToStartEvent.class, e -> game.serving(Optional.of(e.getServer())));
        NeoForge.EVENT_BUS.addListener(
                ServerStoppedEvent.class, e -> game.serving(Optional.empty()));
    }

    /** The saved data, the messages and the sync when a player joins. */
    private void registerAccounts(IEventBus modBus) {
        AccountDataRegistry.ATTACHMENTS.register(modBus);
        modBus.addListener(
                RegisterPayloadHandlersEvent.class,
                event -> {
                    var registrar = event.registrar("1");
                    registrar.playToClient(
                            BalancePayload.TYPE,
                            BalancePayload.CODEC,
                            (p, ctx) ->
                                    GameThreadHandler.run(
                                            ctx, () -> client.setBalance(p.balance())));
                });
        NeoForge.EVENT_BUS.addListener(
                PlayerEvent.PlayerLoggedInEvent.class,
                event -> {
                    if (!(event.getEntity() instanceof ServerPlayer player)) return;
                    long balance = accounts.of(player).balance();
                    PacketDistributor.sendToPlayer(player, new BalancePayload(balance));
                });
    }

    /** The voucher items. */
    private void registerVouchers(IEventBus modBus) {
        VoucherItemsRegistry.COMPONENTS.register(modBus);
        VoucherItemsRegistry.ITEMS.register(modBus);
        modBus.addListener(
                BuildCreativeModeTabContentsEvent.class,
                event -> {
                    if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
                        vouchers.values().forEach(v -> event.accept(new ItemStack(v.get())));
                    }
                });
    }

    /** The scroll, and the command that teaches a set. */
    private void registerKnowledge(IEventBus modBus) {
        KnowledgeItemsRegistry.COMPONENTS.register(modBus);
        KnowledgeItemsRegistry.ITEMS.register(modBus);
        modBus.addListener(
                BuildCreativeModeTabContentsEvent.class,
                event -> {
                    if (!event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) return;
                    ItemStack stack = new ItemStack(scroll.get());
                    stack.set(KnowledgeItemsRegistry.SET.get(), Constants.Knowledge.DEFAULT_SET);
                    event.accept(stack);
                });
        BalanceCommand balance = new BalanceCommand(accounts);
        PayCommand pay = new PayCommand(new PayUseCase(), accounts);
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class,
                e -> {
                    balance.register(e.getDispatcher());
                    pay.register(e.getDispatcher());
                });
        KnowledgeCommand command = new KnowledgeCommand(sets, learn, accounts, prices);
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class, e -> command.register(e.getDispatcher()));
    }
}
