package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.EquivalentAccess;
import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.features.income.client.LedgerClient;
import com.equivalentaccess.features.income.data.GeneratorCatalog;
import com.equivalentaccess.features.income.domain.Generator;
import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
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
 * Slice: the estate. A passive base income (income.json) plus virtual generators bought with EMC in
 * the Ledger screen (generators.json). Nothing exists in the world. Deeds give a generator for free
 * (quest rewards).
 */
public final class IncomeSlice implements FeatureSlice {
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, EquivalentAccess.MOD_ID);
    private static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(EquivalentAccess.MOD_ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EquivalentAccess.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>>
            DEED_GENERATOR =
                    COMPONENTS.registerComponentType(
                            "generator",
                            b ->
                                    b.persistent(Codec.STRING)
                                            .networkSynchronized(ByteBufCodecs.STRING_UTF8));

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

    public static final Supplier<AttachmentType<Long>> EARNED =
            ATTACHMENTS.register(
                    "income_earned",
                    () ->
                            AttachmentType.builder(() -> 0L)
                                    .serialize(Codec.LONG)
                                    .copyOnDeath()
                                    .build());

    /**
     * Fraction of an EMC not yet paid (in EMC-ticks), so per-second payouts of a per-minute rate
     * lose nothing.
     */
    public static final Supplier<AttachmentType<Long>> CARRY =
            ATTACHMENTS.register(
                    "income_carry",
                    () ->
                            AttachmentType.builder(() -> 0L)
                                    .serialize(Codec.LONG)
                                    .copyOnDeath()
                                    .build());

    public static final DeferredHolder<Item, GeneratorDeedItem> DEED =
            ITEMS.register(
                    "generator_deed",
                    () -> new GeneratorDeedItem(new Item.Properties().stacksTo(16)));

    @Override
    public String name() {
        return "income";
    }

    @Override
    public void registerCommon(IEventBus modBus) {
        COMPONENTS.register(modBus);
        ITEMS.register(modBus);
        ATTACHMENTS.register(modBus);

        modBus.addListener(
                RegisterPayloadHandlersEvent.class,
                event -> {
                    var registrar = event.registrar("1");
                    registrar.playToServer(
                            LedgerPayloads.Request.TYPE,
                            LedgerPayloads.Request.CODEC,
                            (p, ctx) ->
                                    ctx.enqueueWork(() -> {
                                        if (ctx.player() instanceof ServerPlayer sp)
                                            LedgerService.sendState(sp);
                                    }));
                    registrar.playToServer(
                            LedgerPayloads.Buy.TYPE,
                            LedgerPayloads.Buy.CODEC,
                            (p, ctx) ->
                                    ctx.enqueueWork(() -> {
                                        if (ctx.player() instanceof ServerPlayer sp)
                                            LedgerService.buy(sp, p.generatorId());
                                    }));
                    registrar.playToClient(
                            LedgerPayloads.State.TYPE,
                            LedgerPayloads.State.CODEC,
                            (p, ctx) -> ctx.enqueueWork(() -> LedgerClient.handle(p)));
                });

        modBus.addListener(
                BuildCreativeModeTabContentsEvent.class,
                event -> {
                    if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
                        for (Generator g : GeneratorCatalog.all()) {
                            ItemStack stack = new ItemStack(DEED.get());
                            stack.set(DEED_GENERATOR.get(), g.id());
                            event.accept(stack);
                        }
                    }
                });
        NeoForge.EVENT_BUS.addListener(
                ServerTickEvent.Post.class, e -> IncomeService.onServerTick(e.getServer()));
    }

    @Override
    public void registerClient(IEventBus modBus) {
        new LedgerClient().register();
    }
}
