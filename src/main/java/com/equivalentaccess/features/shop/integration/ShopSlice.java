package com.equivalentaccess.features.shop.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.shop.client.ShopClient;
import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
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
 * Slice: data-driven shops. Every file in config/equivalent_access/shops/ becomes a tab of the
 * Codex, selling any item stack (including data components, e.g. spell tomes) for EMC, with
 * optional unlock conditions and purchase limits.
 */
public final class ShopSlice implements FeatureSlice {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ModConstants.MOD_ID);

    /** "shop/entry" -> times bought, kept only for entries that have a purchase limit. */
    public static final Supplier<AttachmentType<Map<String, Integer>>> PURCHASES =
            ATTACHMENTS.register(
                    "shop_purchases",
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

    @Override
    public String name() {
        return "shop";
    }

    @Override
    public void registerCommon(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        modBus.addListener(
                RegisterPayloadHandlersEvent.class,
                event -> {
                    var registrar = event.registrar("1");
                    registrar.playToServer(
                            ShopPayloads.Request.TYPE,
                            ShopPayloads.Request.CODEC,
                            (p, ctx) ->
                                    ctx.enqueueWork(() -> {
                                        if (ctx.player() instanceof ServerPlayer sp)
                                            ShopService.sendState(sp, p.shopId());
                                    }));
                    registrar.playToServer(
                            ShopPayloads.Buy.TYPE,
                            ShopPayloads.Buy.CODEC,
                            (p, ctx) ->
                                    ctx.enqueueWork(() -> {
                                        if (ctx.player() instanceof ServerPlayer sp)
                                            ShopService.buy(sp, p.shopId(), p.entryId());
                                    }));
                    registrar.playToClient(
                            ShopPayloads.State.TYPE,
                            ShopPayloads.State.CODEC,
                            (p, ctx) -> ctx.enqueueWork(() -> ShopClient.handle(p)));
                });
        ShopCommand command = new ShopCommand();
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class, e -> command.register(e.getDispatcher()));
    }

    @Override
    public void registerClient(IEventBus modBus) {
        ShopClient.register();
    }
}
