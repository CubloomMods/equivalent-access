package com.equivalentaccess.features.codex.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.CodexConstants;
import com.equivalentaccess.core.constants.Enums.CodexWay;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.account.Accounts;
import com.equivalentaccess.features.account.ClientAccount;
import com.equivalentaccess.features.codex.client.CodexWindow;
import com.equivalentaccess.features.codex.data.AccessModel;
import com.equivalentaccess.features.codex.data.JsonAccessRepository;
import com.equivalentaccess.features.codex.domain.AccessRepository;
import com.equivalentaccess.features.trade.usecases.BuyUseCase;
import com.equivalentaccess.features.trade.usecases.SellUseCase;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.shared.codex.ClientFeedback;
import com.equivalentaccess.shared.codex.CodexThemes;
import com.equivalentaccess.shared.codex.HubTabs;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.platform.GameThread;
import com.equivalentaccess.shared.platform.ModPaths;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Codex: its menu, the messages of trading, and on a client its key and window. */
public final class CodexSlice implements FeatureSlice {
    /** Where the Codex menu type is registered. */
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, ModConstants.MOD_ID);

    /** Where the Codex's item data types are registered. */
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, ModConstants.MOD_ID);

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
    static final Supplier<MenuType<CodexMenu>> MENU =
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
            DeferredRegister.createBlocks(ModConstants.MOD_ID);

    /** Where the table and tablet items are registered. */
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ModConstants.MOD_ID);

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

    /** Which ways of opening the pack allows. */
    private final AccessRepository access =
            new JsonAccessRepository(
                    new JsonFileSource<>(
                            ModPaths.config(CodexConstants.ACCESS_FILE),
                            CodexConstants.SAMPLE_ACCESS,
                            AccessModel::fromJson),
                    System::currentTimeMillis);

    /** Sells, buys and marks for a player. */
    private final CodexTrading trading;

    /** Sends item values to clients. */
    private final ValueSync values;

    /** What this client is told about the Codex. */
    private final ClientCodex client = new ClientCodex();

    /** Sounds and notices shared with other tabs. */
    private final ClientFeedback feedback;

    /** What this client is told about its account. */
    private final ClientAccount account;

    /** The colours of the window. */
    private final CodexThemes themes;

    /** A Codex that trades at {@code prices} with the players' {@code accounts}. */
    public CodexSlice(
            Accounts accounts,
            PriceList prices,
            ClientAccount account,
            CodexThemes themes,
            ClientFeedback feedback) {
        this.feedback = feedback;
        this.account = account;
        this.themes = themes;
        this.values = new ValueSync(prices);
        this.trading =
                new CodexTrading(accounts, prices, new SellUseCase(prices), new BuyUseCase(prices));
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
        values.register();
        COMPONENTS.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(BuildCreativeModeTabContentsEvent.class, this::showInCreative);
        NeoForge.EVENT_BUS.addListener(BlockDropsEvent.class, CodexSlice::keepLock);
        modBus.addListener(RegisterPayloadHandlersEvent.class, this::registerMessages);
    }

    /** Adds the key, the window and the theme. */
    @Override
    public void registerClient(IEventBus modBus, HubTabs tabs) {
        CodexWindow.register(modBus, tabs, themes, MENU, account, client, feedback);
    }

    /** Registers what the client and server say to each other. */
    private void registerMessages(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(
                OpenCodexPayload.TYPE,
                OpenCodexPayload.CODEC,
                (p, ctx) ->
                        GameThread.run(
                                ctx,
                                () ->
                                        open(
                                                ctx.player(),
                                                CodexWay.KEY,
                                                holder -> true,
                                                CodexConstants.NO_KEPT_SLOT)));
        registrar.playToServer(
                BuyPayload.TYPE,
                BuyPayload.CODEC,
                (p, ctx) ->
                        GameThread.run(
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
                ConfirmAnswerPayload.TYPE,
                ConfirmAnswerPayload.CODEC,
                (p, ctx) ->
                        GameThread.run(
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
                        GameThread.run(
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
                        GameThread.run(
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
                (p, ctx) -> GameThread.run(ctx, () -> client.setMarks(p)));
        registrar.playToClient(
                ValuesPayload.TYPE,
                ValuesPayload.CODEC,
                (p, ctx) -> GameThread.run(ctx, () -> client.setValues(p)));
        registrar.playToClient(
                CatalogPayload.TYPE,
                CatalogPayload.CODEC,
                (p, ctx) -> GameThread.run(ctx, () -> client.setCatalog(p.entries())));
        registrar.playToClient(
                SoldPayload.TYPE,
                SoldPayload.CODEC,
                (p, ctx) -> GameThread.run(ctx, () -> client.sale().add(p.total())));
        registrar.playToClient(
                NoticePayload.TYPE,
                NoticePayload.CODEC,
                (p, ctx) -> GameThread.run(ctx, () -> client.notify(p.message())));
        registrar.playToClient(
                ConfirmSalePayload.TYPE,
                ConfirmSalePayload.CODEC,
                (p, ctx) -> GameThread.run(ctx, () -> client.ask(p)));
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
                                        pos, CodexConstants.TABLE_EXTRA_REACH),
                CodexConstants.NO_KEPT_SLOT);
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
     * Opens the Codex if the pack leaves {@code way} on; {@code stillThere} says whether what the
     * player opened it with is still in reach, and {@code kept} which inventory slot to hold still.
     */
    private void open(Player player, CodexWay way, Predicate<Player> stillThere, int kept) {
        if (!(player instanceof ServerPlayer sp) || !sp.isAlive() || sp.isSpectator()) return;
        if (!access.get().allows(way)) {
            sp.displayClientMessage(
                    Component.translatable("message.equivalent_access.codex_off"), true);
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
