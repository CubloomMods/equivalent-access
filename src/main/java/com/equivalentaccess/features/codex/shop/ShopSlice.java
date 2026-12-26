package com.equivalentaccess.features.codex.shop;

import com.equivalentaccess.app.TabSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.domain.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.codex.shop.client.handlers.ShopTabHandler;
import com.equivalentaccess.features.codex.shop.data.models.ShopModel;
import com.equivalentaccess.features.codex.shop.data.parsers.ItemStackParser;
import com.equivalentaccess.features.codex.shop.data.repositories.JsonShopRepository;
import com.equivalentaccess.features.codex.shop.domain.repositories.ShopRepository;
import com.equivalentaccess.features.codex.shop.domain.usecases.BuyShopEntryUseCase;
import com.equivalentaccess.features.codex.shop.domain.usecases.CheckShopUseCase;
import com.equivalentaccess.features.codex.shop.domain.usecases.DescribeShopUseCase;
import com.equivalentaccess.features.codex.shop.game.commands.ShopCommand;
import com.equivalentaccess.features.codex.shop.game.payloads.ShopBuyPayload;
import com.equivalentaccess.features.codex.shop.game.payloads.ShopRequestPayload;
import com.equivalentaccess.features.codex.shop.game.payloads.ShopStatePayload;
import com.equivalentaccess.features.codex.shop.game.services.ShopService;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import com.equivalentaccess.features.economy.condition.game.services.PlayerStatsService;
import com.equivalentaccess.shared.config.datasources.JsonDirectoryDataSource;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
import com.equivalentaccess.shared.platform.codecs.CountCodec;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Data-driven shops. Every file in {@code config/equivalent_access/shops/} becomes a Codex tab that
 * sells item stacks for coins, with unlock conditions and purchase limits.
 */
public final class ShopSlice implements TabSlice {
    /** Where the saved purchase counts are registered. */
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.Mod.MOD_ID);

    /** "shop/entry" to times bought, kept only for entries that have a limit. */
    public static final Supplier<AttachmentType<Map<String, Integer>>> PURCHASES =
            ATTACHMENTS.register(
                    "shop_purchases",
                    () ->
                            AttachmentType.<Map<String, Integer>>builder(
                                            () -> new HashMap<String, Integer>())
                                    .serialize(CountCodec.INSTANCE)
                                    .copyOnDeath()
                                    .build());

    /** The pack's shops. */
    private final ShopRepository shops =
            new JsonShopRepository(
                    new JsonDirectoryDataSource<>(
                            ModPathCalculator.config("shops"), ShopModel::fromJson),
                    () -> System.nanoTime() / 1_000_000);

    /** Parses the stacks entries name. */
    private final ItemStackParser stacks = new ItemStackParser();

    /** Shows shops and sells from them. */
    private final ShopService service;

    /** The shop tabs, only on a client. */
    private Optional<ShopTabHandler> client = Optional.empty();

    /** Shops whose conditions use {@code stats} and whose prices are paid from {@code accounts}. */
    public ShopSlice(PlayerStatsService stats, AccountsService accounts) {
        this.service =
                new ShopService(
                        new DescribeShopUseCase(shops),
                        new BuyShopEntryUseCase(shops),
                        stats,
                        accounts,
                        stacks);
    }

    /** Returns "shop". */
    @Override
    public String name() {
        return "shop";
    }

    /** Adds the registrations, listeners and messages both sides need. */
    @Override
    public void registerCommon(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        modBus.addListener(
                RegisterPayloadHandlersEvent.class,
                event -> {
                    var registrar = event.registrar("1");
                    registrar.playToServer(
                            ShopRequestPayload.TYPE,
                            ShopRequestPayload.CODEC,
                            (p, ctx) ->
                                    GameThreadHandler.run(
                                            ctx,
                                            () -> {
                                                if (ctx.player() instanceof ServerPlayer sp) {
                                                    service.sendState(sp, p.shopId());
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
                                                    service.buy(sp, p.shopId(), p.entryId());
                                                }
                                            }));
                    registrar.playToClient(
                            ShopStatePayload.TYPE,
                            ShopStatePayload.CODEC,
                            (p, ctx) ->
                                    GameThreadHandler.run(
                                            ctx, () -> client.ifPresent(c -> c.handle(p))));
                });
        ShopCommand command = new ShopCommand(shops, new CheckShopUseCase(shops), stacks);
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class, e -> command.register(e.getDispatcher()));
    }

    /** Adds what only a physical client has. */
    @Override
    public void registerTabs(IEventBus modBus, HubTabsRegistry tabs) {
        ShopTabHandler shopClient = new ShopTabHandler(shops, tabs);
        shopClient.register();
        client = Optional.of(shopClient);
    }
}
