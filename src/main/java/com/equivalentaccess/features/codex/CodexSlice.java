package com.equivalentaccess.features.codex;

import com.equivalentaccess.app.TabSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums.CodexWay;
import com.equivalentaccess.features.codex.client.handlers.BuiltInStylesHandler;
import com.equivalentaccess.features.codex.client.handlers.CodexWindowHandler;
import com.equivalentaccess.features.codex.client.handlers.ShopTabHandler;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.data.models.ShopModel;
import com.equivalentaccess.features.codex.data.parsers.ItemStackParser;
import com.equivalentaccess.features.codex.data.repositories.JsonShopRepository;
import com.equivalentaccess.features.codex.domain.entities.AccessSettingsEntity;
import com.equivalentaccess.features.codex.domain.entities.ShopEntity;
import com.equivalentaccess.features.codex.domain.formatters.ShopProblemFormatter;
import com.equivalentaccess.features.codex.domain.repositories.ShopRepository;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.codex.domain.usecases.BuyShopEntryUseCase;
import com.equivalentaccess.features.codex.domain.usecases.BuyUseCase;
import com.equivalentaccess.features.codex.domain.usecases.CheckShopParams;
import com.equivalentaccess.features.codex.domain.usecases.CheckShopUseCase;
import com.equivalentaccess.features.codex.domain.usecases.DescribeShopUseCase;
import com.equivalentaccess.features.codex.domain.usecases.SellUseCase;
import com.equivalentaccess.features.codex.game.blocks.CodexTableBlock;
import com.equivalentaccess.features.codex.game.gateways.GameShopInspectorGateway;
import com.equivalentaccess.features.codex.game.handlers.ValueSyncHandler;
import com.equivalentaccess.features.codex.game.items.CodexTabletItem;
import com.equivalentaccess.features.codex.game.menus.CodexMenu;
import com.equivalentaccess.features.codex.game.payloads.BuyPayload;
import com.equivalentaccess.features.codex.game.payloads.CatalogPayload;
import com.equivalentaccess.features.codex.game.payloads.ConfirmAnswerPayload;
import com.equivalentaccess.features.codex.game.payloads.ConfirmSalePayload;
import com.equivalentaccess.features.codex.game.payloads.GridClickPayload;
import com.equivalentaccess.features.codex.game.payloads.MarksPayload;
import com.equivalentaccess.features.codex.game.payloads.NoticePayload;
import com.equivalentaccess.features.codex.game.payloads.OpenCodexPayload;
import com.equivalentaccess.features.codex.game.payloads.ShopBuyPayload;
import com.equivalentaccess.features.codex.game.payloads.ShopRequestPayload;
import com.equivalentaccess.features.codex.game.payloads.ShopStatePayload;
import com.equivalentaccess.features.codex.game.payloads.SoldPayload;
import com.equivalentaccess.features.codex.game.payloads.ToggleFavouritePayload;
import com.equivalentaccess.features.codex.game.payloads.ToggleLockPayload;
import com.equivalentaccess.features.codex.game.payloads.ValuesPayload;
import com.equivalentaccess.features.codex.game.recipes.CodexShapedRecipe;
import com.equivalentaccess.features.codex.game.registries.ShopDataRegistry;
import com.equivalentaccess.features.codex.game.services.CodexThemesService;
import com.equivalentaccess.features.codex.game.services.CodexTradingService;
import com.equivalentaccess.features.codex.game.services.ShopService;
import com.equivalentaccess.features.codex.game.states.ClientCodexState;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import com.equivalentaccess.features.economy.domain.states.ClientAccountState;
import com.equivalentaccess.features.economy.domain.states.MoneyState;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.features.economy.game.services.PlayerStatsService;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import com.equivalentaccess.shared.settings.repositories.WorldSettingsRepository;
import com.equivalentaccess.shared.throttles.RequestThrottle;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Codex: its menu, the messages of trading, the shops and on a client its key and window. Every
 * file in {@code config/equivalent_access/shops/} becomes a tab that sells item stacks for coins.
 */
public final class CodexSlice implements TabSlice {
    /** Where the Codex menu type is registered. */
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Constants.Mod.MOD_ID);

    /** Where the Codex's item data types are registered. */
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, Constants.Mod.MOD_ID);

    /**
     * On an item that does not stack: this very one is not to be sold. Items that stack are locked
     * by id in the player's account instead.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> LOCKED =
            COMPONENTS.registerComponentType(
                    "locked",
                    b ->
                            b.persistent(Unit.CODEC)
                                    .networkSynchronized(StreamCodec.unit(Unit.INSTANCE)));

    /** The type of the Codex menu. */
    public static final Supplier<MenuType<CodexMenu>> MENU =
            MENUS.register(
                    "codex",
                    () ->
                            IMenuTypeExtension.create((id, inventory, data) ->
                                    new CodexMenu(
                                            id,
                                            inventory,
                                            Optional.empty(),
                                            player -> true,
                                            data.readVarInt())));

    /** Where the table block is registered. */
    private static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(Constants.Mod.MOD_ID);

    /** Where the table and tablet items are registered. */
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Constants.Mod.MOD_ID);

    /** The Codex Table. */
    private final DeferredBlock<CodexTableBlock> table =
            BLOCKS.register(
                    "codex_table",
                    () ->
                            new CodexTableBlock(
                                    BlockBehaviour.Properties.of()
                                            .mapColor(MapColor.WOOD)
                                            .strength(2.5f)
                                            .sound(SoundType.WOOD)
                                            .ignitedByLava()
                                            .noOcclusion(),
                                    this::openAtTable));

    /** The table as an item. */
    private final DeferredItem<BlockItem> tableItem = ITEMS.registerSimpleBlockItem(table);

    /** The Codex Tablet. */
    private final DeferredItem<CodexTabletItem> tablet =
            ITEMS.register(
                    "codex_tablet",
                    () ->
                            new CodexTabletItem(
                                    new Item.Properties().stacksTo(1), this::openWithTablet));

    /** Which ways of opening the world's settings allow. */
    private final Supplier<AccessSettingsEntity> access;

    /** Sells, buys and marks for a player. */
    private final CodexTradingService trading;

    /** Sends item values to clients. */
    private final ValueSyncHandler values;

    /** What this client is told about the Codex. */
    private final ClientCodexState client = new ClientCodexState();

    /** Sounds and notices shared with other tabs. */
    private final ClientFeedbackService feedback;

    /** What this client is told about its account. */
    private final ClientAccountState account;

    /** The colours of the window. */
    private final CodexThemesService themes;

    /** The pack's shops. */
    private final ShopRepository shops;

    /** Parses the stacks entries name. */
    private final ItemStackParser stacks = new ItemStackParser();

    /** Shows shops and sells from them. */
    private final ShopService shopService;

    /** Keeps a client's shop requests from being answered too often. */
    private final RequestThrottle shopRequests = new RequestThrottle(Constants.Shop.REQUEST_TICKS);

    /** The shop tabs, only on a client. */
    private Optional<ShopTabHandler> shopClient = Optional.empty();

    /** A Codex that trades at {@code prices} with the players' {@code accounts}. */
    public CodexSlice(
            AccountsService accounts,
            PriceListService prices,
            ClientAccountState account,
            CodexThemesService themes,
            ClientFeedbackService feedback,
            PlayerStatsService stats,
            ConfigSourcesService sources,
            WorldSettingsRepository world) {
        this.access =
                () ->
                        new AccessSettingsEntity(
                                world.codexTable(), world.codexTablet(), world.codexKey());
        this.shops =
                new JsonShopRepository(
                        sources.directory("shops", (file, json) -> ShopModel.fromJson(json)),
                        () -> System.nanoTime() / 1_000_000);
        this.feedback = feedback;
        this.account = account;
        this.themes = themes;
        this.values = new ValueSyncHandler(prices);
        this.trading =
                new CodexTradingService(
                        accounts, prices, new SellUseCase(prices), new BuyUseCase(prices));
        this.shopService =
                new ShopService(
                        new DescribeShopUseCase(shops),
                        new BuyShopEntryUseCase(shops),
                        stats,
                        accounts,
                        stacks);
    }

    /** Returns "codex". */
    @Override
    public String name() {
        return "codex";
    }

    /** Registers the menu and the messages. */
    @Override
    public void registerCommon(IEventBus modBus) {
        MENUS.register(modBus);
        DeferredRegister<RecipeSerializer<?>> recipes =
                DeferredRegister.create(Registries.RECIPE_SERIALIZER, Constants.Mod.MOD_ID);
        recipes.register("codex_shaped", () -> new CodexShapedRecipe.Serializer(access));
        recipes.register(modBus);
        values.register();
        COMPONENTS.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        // before the economy's vouchers and scroll, though its slice registers first
        modBus.addListener(
                EventPriority.HIGH, BuildCreativeModeTabContentsEvent.class, this::showInCreative);
        NeoForge.EVENT_BUS.addListener(BlockDropsEvent.class, CodexSlice::keepLock);
        modBus.addListener(RegisterPayloadHandlersEvent.class, this::registerMessages);
        NeoForge.EVENT_BUS.addListener(
                PlayerEvent.PlayerLoggedOutEvent.class,
                e -> shopRequests.forget(e.getEntity().getUUID()));
        ShopDataRegistry.ATTACHMENTS.register(modBus);
    }

    /** Shop entries that do not resolve, commands that do not parse and bad data paths. */
    @Override
    public List<String> problems(CommandSourceStack source) {
        CheckShopUseCase check = new CheckShopUseCase(shops);
        GameShopInspectorGateway inspector = new GameShopInspectorGateway(source, stacks);
        List<String> problems = new ArrayList<>();
        for (ShopEntity shop : shops.all()) {
            check.execute(new CheckShopParams(shop.id(), inspector))
                    .ifPresent(found ->
                            found.problems()
                                    .forEach(line ->
                                            problems.add(
                                                    ShopProblemFormatter.line(shop.id(), line))));
        }
        return problems;
    }

    /** Adds the key, the window and the theme. */
    @Override
    public void registerTabs(IEventBus modBus, HubTabsRegistry tabs) {
        CodexWindowHandler.register(modBus, tabs, themes, MENU, account, client, feedback);
        modBus.addListener(AddPackFindersEvent.class, BuiltInStylesHandler::add);
        ShopTabHandler handler = new ShopTabHandler(shops, tabs);
        handler.register();
        shopClient = Optional.of(handler);
    }

    /** Registers what the client and server say to each other. */
    private void registerMessages(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("5");
        registrar.playToServer(
                OpenCodexPayload.TYPE,
                OpenCodexPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () ->
                                        open(
                                                ctx.player(),
                                                CodexWay.KEY,
                                                holder -> true,
                                                Constants.Codex.NO_KEPT_SLOT)));
        registrar.playToServer(
                BuyPayload.TYPE,
                BuyPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () ->
                                        inMenu(
                                                ctx.player(),
                                                p.containerId(),
                                                (player, menu) ->
                                                        trading.buy(
                                                                player,
                                                                menu,
                                                                p.itemId(),
                                                                p.wholeStack()))));
        registrar.playToServer(
                GridClickPayload.TYPE,
                GridClickPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () ->
                                        inMenu(
                                                ctx.player(),
                                                p.containerId(),
                                                (player, menu) ->
                                                        trading.gridClick(
                                                                player,
                                                                menu,
                                                                p.itemId(),
                                                                p.one(),
                                                                p.wholeStack()))));
        registrar.playToServer(
                ConfirmAnswerPayload.TYPE,
                ConfirmAnswerPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () ->
                                        inMenu(
                                                ctx.player(),
                                                p.containerId(),
                                                (player, menu) ->
                                                        trading.answer(
                                                                player,
                                                                menu,
                                                                p.question(),
                                                                p.sell()))));
        registrar.playToServer(
                ToggleFavouritePayload.TYPE,
                ToggleFavouritePayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () ->
                                        inMenu(
                                                ctx.player(),
                                                p.containerId(),
                                                (player, menu) ->
                                                        trading.toggleFavourite(
                                                                player, p.itemId()))));
        registrar.playToServer(
                ToggleLockPayload.TYPE,
                ToggleLockPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () ->
                                        inMenu(
                                                ctx.player(),
                                                p.containerId(),
                                                (player, menu) ->
                                                        trading.toggleLock(
                                                                player, menu, p.slot()))));
        registrar.playToClient(
                MarksPayload.TYPE,
                MarksPayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.setMarks(p)));
        registrar.playToClient(
                ValuesPayload.TYPE,
                ValuesPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    MoneyState.replace(p.money());
                                    client.setValues(p);
                                }));
        registrar.playToClient(
                CatalogPayload.TYPE,
                CatalogPayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.setCatalog(p.entries())));
        registrar.playToClient(
                SoldPayload.TYPE,
                SoldPayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.sale().add(p.total())));
        registrar.playToClient(
                NoticePayload.TYPE,
                NoticePayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.notify(p.message())));
        registrar.playToClient(
                ConfirmSalePayload.TYPE,
                ConfirmSalePayload.CODEC,
                (p, ctx) -> GameThreadHandler.run(ctx, () -> client.ask(p)));
        registrar.playToServer(
                ShopRequestPayload.TYPE,
                ShopRequestPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    // answering checks every entry, so only an open Codex, not
                                    // often
                                    if (ctx.player() instanceof ServerPlayer sp
                                            && CodexSessionState.isOpenFor(sp)
                                            && shopRequests.allows(
                                                    sp.getUUID(), sp.server.getTickCount())) {
                                        shopService.sendState(sp, p.shopId());
                                    }
                                }));
        registrar.playToServer(
                ShopBuyPayload.TYPE,
                ShopBuyPayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer sp
                                            && CodexSessionState.isOpenFor(sp)) {
                                        shopService.buy(sp, p.shopId(), p.entryId());
                                    }
                                }));
        registrar.playToClient(
                ShopStatePayload.TYPE,
                ShopStatePayload.CODEC,
                (p, ctx) ->
                        GameThreadHandler.run(ctx, () -> shopClient.ifPresent(c -> c.handle(p))));
    }

    /** Runs {@code work} only while the player has that very Codex menu open. */
    private static void inMenu(
            Player player, int containerId, BiConsumer<ServerPlayer, CodexMenu> work) {
        if (player instanceof ServerPlayer sp
                && sp.containerMenu instanceof CodexMenu menu
                && menu.containerId == containerId
                && menu.stillValid(sp)) {
            work.accept(sp, menu);
        }
    }

    /**
     * A placed block remembers the lock of its item, but the game's loot tables do not copy it back
     * onto the drop, so a locked shulker box would come back unlocked.
     */
    private static void keepLock(BlockDropsEvent event) {
        BlockEntity placed = event.getBlockEntity();
        if (placed == null || !placed.components().has(LOCKED.get())) return;
        Item own = event.getState().getBlock().asItem();
        event.getDrops().stream()
                .map(ItemEntity::getItem)
                .filter(drop -> drop.is(own))
                .forEach(drop -> drop.set(LOCKED.get(), Unit.INSTANCE));
    }

    /** Puts the table and tablet in the creative tabs. */
    private void showInCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) event.accept(tableItem);
        if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) event.accept(tablet);
    }

    /** Opens by the table at {@code pos}, for as long as the player could still use that table. */
    private void openAtTable(Player player, BlockPos pos) {
        Level level = player.level();
        open(
                player,
                CodexWay.TABLE,
                holder ->
                        holder.level() == level
                                && level.getBlockState(pos).is(table.get())
                                && holder.canInteractWithBlock(
                                        pos, Constants.Codex.TABLE_EXTRA_REACH),
                Constants.Codex.NO_KEPT_SLOT);
    }

    /**
     * Opens by the tablet in {@code hand}, which stays in its slot for as long as the menu is up.
     */
    private void openWithTablet(Player player, InteractionHand hand) {
        int slot =
                hand == InteractionHand.MAIN_HAND
                        ? player.getInventory().selected
                        : Inventory.SLOT_OFFHAND;
        open(
                player,
                CodexWay.TABLET,
                holder -> holder.getInventory().getItem(slot).is(tablet.get()),
                slot);
    }

    /**
     * Opens the Codex if the world leaves {@code way} on; {@code stillThere} says whether what the
     * player opened it with is still in reach, and {@code kept} which inventory slot to hold still.
     */
    private void open(Player player, CodexWay way, Predicate<Player> stillThere, int kept) {
        if (!(player instanceof ServerPlayer sp) || !sp.isAlive() || sp.isSpectator()) return;
        if (!access.get().allows(way)) {
            // the key is silent, so that only using the table or the tablet tells of it
            if (way != CodexWay.KEY) {
                sp.displayClientMessage(
                        Component.translatable("message.equivalent_access.codex_off"), true);
            }
            return;
        }
        sp.openMenu(
                new SimpleMenuProvider(
                        (id, inventory, p) ->
                                new CodexMenu(
                                        id,
                                        inventory,
                                        Optional.of(trading),
                                        holder ->
                                                access.get().allows(way) && stillThere.test(holder),
                                        kept),
                        Component.translatable("container.equivalent_access.codex")),
                data -> data.writeVarInt(kept));
        trading.sendMarks(sp);
        trading.sendCatalog(sp);
    }
}
