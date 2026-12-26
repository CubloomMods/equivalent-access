package com.equivalentaccess.features.shop.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.account.Accounts;
import com.equivalentaccess.features.condition.integration.PlayerStats;
import com.equivalentaccess.features.shop.client.ShopClient;
import com.equivalentaccess.features.shop.data.ItemStacks;
import com.equivalentaccess.features.shop.data.JsonShopRepository;
import com.equivalentaccess.features.shop.data.ShopModel;
import com.equivalentaccess.features.shop.domain.ShopRepository;
import com.equivalentaccess.features.shop.usecases.BuyShopEntryUseCase;
import com.equivalentaccess.features.shop.usecases.CheckShopUseCase;
import com.equivalentaccess.features.shop.usecases.DescribeShopUseCase;
import com.equivalentaccess.shared.codex.CodexSession;
import com.equivalentaccess.shared.codex.HubTabs;
import com.equivalentaccess.shared.config.JsonDirectorySource;
import com.equivalentaccess.shared.platform.CountCodec;
import com.equivalentaccess.shared.platform.GameThread;
import com.equivalentaccess.shared.platform.ModPaths;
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
public final class ShopSlice implements FeatureSlice {
    /** Where the saved purchase counts are registered. */
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ModConstants.MOD_ID);

    /** "shop/entry" to times bought, kept only for entries that have a limit. */
    static final Supplier<AttachmentType<Map<String, Integer>>> PURCHASES =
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
                    new JsonDirectorySource<>(ModPaths.config("shops"), ShopModel::fromJson),
                    () -> System.nanoTime() / 1_000_000);

    /** Parses the stacks entries name. */
    private final ItemStacks stacks = new ItemStacks();

    /** Shows shops and sells from them. */
    private final ShopService service;

    /** The shop tabs, only on a client. */
    private Optional<ShopClient> client = Optional.empty();

    /** Shops whose conditions use {@code stats} and whose prices are paid from {@code accounts}. */
    public ShopSlice(PlayerStats stats, Accounts accounts) {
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
                                    GameThread.run(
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
                                    GameThread.run(
                                            ctx,
                                            () -> {
                                                if (ctx.player() instanceof ServerPlayer sp
                                                        && CodexSession.isOpenFor(sp)) {
                                                    service.buy(sp, p.shopId(), p.entryId());
                                                }
                                            }));
                    registrar.playToClient(
                            ShopStatePayload.TYPE,
                            ShopStatePayload.CODEC,
                            (p, ctx) ->
                                    GameThread.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
                });
        ShopCommand command = new ShopCommand(shops, new CheckShopUseCase(shops), stacks);
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class, e -> command.register(e.getDispatcher()));
    }

    /** Adds what only a physical client has. */
    @Override
    public void registerClient(IEventBus modBus, HubTabs tabs) {
        ShopClient shopClient = new ShopClient(shops, tabs);
        shopClient.register();
        client = Optional.of(shopClient);
    }
}
