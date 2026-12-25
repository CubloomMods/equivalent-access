package com.equivalentaccess.features.codex.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.account.Accounts;
import com.equivalentaccess.features.account.ClientAccount;
import com.equivalentaccess.features.codex.client.CodexWindow;
import com.equivalentaccess.features.trade.usecases.BuyUseCase;
import com.equivalentaccess.features.trade.usecases.SellUseCase;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.shared.codex.CodexThemes;
import com.equivalentaccess.shared.codex.HubTabs;
import com.equivalentaccess.shared.platform.GameThread;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Codex: its menu, the messages of trading, and on a client its key and window. */
public final class CodexSlice implements FeatureSlice {
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, ModConstants.MOD_ID);

    static final Supplier<MenuType<CodexMenu>> MENU =
            MENUS.register(
                    "codex",
                    () ->
                            IMenuTypeExtension.create((id, inventory, data) ->
                                    new CodexMenu(id, inventory, Optional.empty())));

    private final CodexTrading trading;
    private final ClientCodex client = new ClientCodex();
    private final ClientAccount account;
    private final CodexThemes themes;

    /** A Codex that trades at {@code prices} with the players' {@code accounts}. */
    public CodexSlice(
            Accounts accounts, PriceList prices, ClientAccount account, CodexThemes themes) {
        this.account = account;
        this.themes = themes;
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
        modBus.addListener(RegisterPayloadHandlersEvent.class, this::registerMessages);
    }

    /** Adds the key, the window and the theme. */
    @Override
    public void registerClient(IEventBus modBus, HubTabs tabs) {
        CodexWindow.register(modBus, tabs, themes, MENU, account, client);
    }

    private void registerMessages(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(
                OpenCodexPayload.TYPE,
                OpenCodexPayload.CODEC,
                (p, ctx) -> GameThread.run(ctx, () -> open(ctx.player())));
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
                ToggleMarkPayload.TYPE,
                ToggleMarkPayload.CODEC,
                (p, ctx) ->
                        GameThread.run(
                                ctx,
                                () ->
                                        inMenu(
                                                ctx.player(),
                                                p.containerId(),
                                                (player, menu) ->
                                                        trading.toggle(
                                                                player, p.itemId(), p.lock()))));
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

    private void open(Player player) {
        if (!(player instanceof ServerPlayer sp) || !sp.isAlive() || sp.isSpectator()) return;
        sp.openMenu(
                new SimpleMenuProvider(
                        (id, inventory, p) -> new CodexMenu(id, inventory, Optional.of(trading)),
                        Component.translatable("container.equivalent_access.codex")));
        trading.sendValues(sp);
        trading.sendMarks(sp);
        trading.sendCatalog(sp);
    }
}
