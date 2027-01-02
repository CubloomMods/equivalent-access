package com.equivalentaccess.features.surveyor;

import com.equivalentaccess.app.TabSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.features.surveyor.client.handlers.CompassClientHandler;
import com.equivalentaccess.features.surveyor.client.handlers.CompassTabHandler;
import com.equivalentaccess.features.surveyor.data.models.CompassCatalogModel;
import com.equivalentaccess.features.surveyor.data.repositories.JsonCompassRepository;
import com.equivalentaccess.features.surveyor.domain.repositories.CompassRepository;
import com.equivalentaccess.features.surveyor.domain.states.RunningSearchState;
import com.equivalentaccess.features.surveyor.game.handlers.CompassKeepingHandler;
import com.equivalentaccess.features.surveyor.game.items.CompassItem;
import com.equivalentaccess.features.surveyor.game.payloads.CompassActionPayload;
import com.equivalentaccess.features.surveyor.game.payloads.CompassRequestPayload;
import com.equivalentaccess.features.surveyor.game.payloads.CompassStatePayload;
import com.equivalentaccess.features.surveyor.game.registries.CompassDataRegistry;
import com.equivalentaccess.features.surveyor.game.registries.CompassItemsRegistry;
import com.equivalentaccess.features.surveyor.game.services.CompassDeskService;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import com.equivalentaccess.shared.throttles.RequestThrottle;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Compasses to places: the item, what players own and the rules that keep it on them. */
public final class SurveyorSlice implements TabSlice {
    /** Where the compass item is registered. */
    private final DeferredRegister.Items items = DeferredRegister.createItems(Constants.Mod.MOD_ID);

    /** The searches compasses are running. */
    private final RunningSearchState searches = new RunningSearchState();

    /** The compass of every place. */
    private final DeferredItem<CompassItem> compass;

    /** What the client does with the list, only there. */
    private Optional<Consumer<CompassStatePayload>> client = Optional.empty();

    /** The places the pack sells compasses for. */
    private final CompassRepository catalog;

    /** The players' money. */
    private final AccountsService accounts;

    /** Keeps the list from being asked for too often. */
    private final RequestThrottle requests = new RequestThrottle(Constants.Compass.REQUEST_TICKS);

    /** Keeps purchases, takes and returns apart in time. */
    private final RequestThrottle actions = new RequestThrottle(Constants.Compass.ACTION_TICKS);

    /** Answers about compasses, made once the item is registered. */
    private CompassDeskService desk;

    /** What items are worth. */
    private final PriceListService prices;

    /** Compasses paid from {@code accounts}. */
    public SurveyorSlice(
            AccountsService accounts, PriceListService prices, ConfigSourcesService sources) {
        this.catalog =
                new JsonCompassRepository(
                        sources.file(Constants.Compass.FILE, CompassCatalogModel::fromJson),
                        () -> System.nanoTime() / 1_000_000);
        this.prices = prices;
        this.accounts = accounts;
        compass =
                items.register(
                        "compass",
                        () ->
                                new CompassItem(
                                        new Item.Properties().stacksTo(1), catalog, searches));
    }

    /** Returns "surveyor". */
    @Override
    public String name() {
        return "surveyor";
    }

    /** Adds the registrations and listeners both sides need. */
    @Override
    public void registerCommon(IEventBus modBus) {
        CompassItemsRegistry.COMPONENTS.register(modBus);
        CompassDataRegistry.ATTACHMENTS.register(modBus);
        items.register(modBus);
        CompassKeepingHandler keeping = new CompassKeepingHandler();
        NeoForge.EVENT_BUS.addListener(keeping::onJoin);
        NeoForge.EVENT_BUS.addListener(keeping::onClose);
        NeoForge.EVENT_BUS.addListener(keeping::onEntityUseAt);
        NeoForge.EVENT_BUS.addListener(keeping::onBlockUse);
        modBus.addListener(RegisterPayloadHandlersEvent.class, this::registerMessages);
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, this::onJoined);
        NeoForge.EVENT_BUS.addListener(PlayerContainerEvent.Open.class, this::onCodexOpened);
        NeoForge.EVENT_BUS.addListener(
                PlayerEvent.PlayerLoggedOutEvent.class,
                event -> {
                    requests.forget(event.getEntity().getUUID());
                    actions.forget(event.getEntity().getUUID());
                    searches.forget(event.getEntity().getUUID());
                });
    }

    /** The service, made on first use. */
    private CompassDeskService desk() {
        if (desk == null) desk = new CompassDeskService(catalog, accounts, prices, compass.get());
        return desk;
    }

    /** Sends the compasses on joining, so that the first Codex opens with its tab. */
    private void onJoined(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            desk().sendState(player);
        }
    }

    /** Tells an opening Codex about the places, so that it knows whether to offer the tab. */
    private void onCodexOpened(PlayerContainerEvent.Open event) {
        if (event.getContainer() instanceof CodexSessionState
                && event.getEntity() instanceof ServerPlayer player) {
            desk().sendState(player);
        }
    }

    /** Registers what the client and server say to each other. */
    private void registerMessages(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(
                CompassRequestPayload.TYPE,
                CompassRequestPayload.CODEC,
                (payload, context) ->
                        GameThreadHandler.run(
                                context,
                                () -> {
                                    if (context.player() instanceof ServerPlayer player
                                            && CodexSessionState.isOpenFor(player)
                                            && requests.allows(
                                                    player.getUUID(),
                                                    player.server.getTickCount())) {
                                        desk().sendState(player);
                                    }
                                }));
        registrar.playToServer(
                CompassActionPayload.TYPE,
                CompassActionPayload.CODEC,
                (payload, context) ->
                        GameThreadHandler.run(
                                context,
                                () -> {
                                    if (context.player() instanceof ServerPlayer player
                                            && CodexSessionState.isOpenFor(player)
                                            && actions.allows(
                                                    player.getUUID(),
                                                    player.server.getTickCount())) {
                                        desk().act(player, payload.place(), payload.action());
                                    }
                                }));
        registrar.playToClient(
                CompassStatePayload.TYPE,
                CompassStatePayload.CODEC,
                (payload, context) ->
                        GameThreadHandler.run(
                                context, () -> client.ifPresent(c -> c.accept(payload))));
    }

    /** Draws the compass with its needle. */
    @Override
    public void registerClient(IEventBus modBus) {
        CompassClientHandler.register(modBus, compass);
    }

    /** Adds the Compasses tab, on a client. */
    @Override
    public void registerTabs(IEventBus modBus, HubTabsRegistry tabs) {
        CompassTabHandler page = new CompassTabHandler();
        page.register(tabs);
        client = Optional.of(page::handle);
    }
}
