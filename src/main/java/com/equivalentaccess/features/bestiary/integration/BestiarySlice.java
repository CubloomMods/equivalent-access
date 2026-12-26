package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.account.Accounts;
import com.equivalentaccess.features.bestiary.client.BestiaryClient;
import com.equivalentaccess.features.bestiary.data.JsonBestiaryRepository;
import com.equivalentaccess.features.bestiary.data.ReferenceFile;
import com.equivalentaccess.features.bestiary.domain.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.domain.SigilPrice;
import com.equivalentaccess.features.bestiary.usecases.BuySigilParams;
import com.equivalentaccess.features.bestiary.usecases.BuySigilUseCase;
import com.equivalentaccess.features.bestiary.usecases.ReadJournalParams;
import com.equivalentaccess.features.bestiary.usecases.ReadJournalUseCase;
import com.equivalentaccess.features.summon.domain.LootRule;
import com.equivalentaccess.features.summon.domain.SummonRules;
import com.equivalentaccess.features.summon.integration.Sigils;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.shared.codex.CodexSession;
import com.equivalentaccess.shared.codex.HubTabs;
import com.equivalentaccess.shared.platform.GameThread;
import com.equivalentaccess.shared.platform.ModPaths;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The Bestiary: what the pack says about each creature. */
public final class BestiarySlice implements FeatureSlice {
    private final BestiaryRepository repository =
            new JsonBestiaryRepository(ModPaths.config(""), () -> System.nanoTime() / 1_000_000);
    private final ReadJournalUseCase read = new ReadJournalUseCase();
    private final BuySigilUseCase buy = new BuySigilUseCase();
    private final Accounts accounts;
    private final SigilOffers offers;
    private Optional<BestiaryClient> client = Optional.empty();

    /** Prices from {@code prices}, paid from {@code accounts}. */
    public BestiarySlice(Accounts accounts, PriceList prices) {
        this.accounts = accounts;
        this.offers = new SigilOffers(repository, prices);
    }

    /** Returns "bestiary". */
    @Override
    public String name() {
        return "bestiary";
    }

    /** Adds the saved data, the messages and the reference file, and counts kills. */
    @Override
    public void registerCommon(IEventBus modBus) {
        BestiaryData.ATTACHMENTS.register(modBus);
        BestiaryItems.ITEMS.register(modBus);
        modBus.addListener(
                BuildCreativeModeTabContentsEvent.class,
                event -> {
                    if (!event.getTabKey().equals(CreativeModeTabs.INGREDIENTS)) return;
                    event.accept(BestiaryItems.WARDENS_HEART.get());
                    event.accept(BestiaryItems.ELDER_GUARDIAN_EYE.get());
                });
        TrophyDrop trophy = new TrophyDrop(id -> offers.settings(id).trophy());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, LivingDropsEvent.class, trophy::onDrops);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, LivingDeathEvent.class, KillCounter::onDeath);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, LivingDropsEvent.class, KillCounter::onDrops);
        modBus.addListener(RegisterPayloadHandlersEvent.class, this::registerMessages);
        BestiaryCommand command = new BestiaryCommand(repository, offers);
        NeoForge.EVENT_BUS.addListener(
                RegisterCommandsEvent.class, e -> command.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, e -> writeReference());
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, e -> offers.reload());
        NeoForge.EVENT_BUS.addListener(
                OnDatapackSyncEvent.class,
                e -> {
                    if (e.getPlayer() == null) {
                        offers.reload();
                        writeReference();
                    }
                });
    }

    /** Adds the Bestiary tab, unless the pack turns the page off. */
    @Override
    public void registerClient(IEventBus modBus, HubTabs tabs) {
        if (!repository.rules().enabled()) return;
        BestiaryClient bestiary = new BestiaryClient();
        bestiary.register(tabs);
        client = Optional.of(bestiary);
    }

    private void registerMessages(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(
                BestiaryRequestPayload.TYPE,
                BestiaryRequestPayload.CODEC,
                (p, ctx) ->
                        GameThread.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer player
                                            && CodexSession.isOpenFor(player)) {
                                        sendState(player);
                                    }
                                }));
        registrar.playToServer(
                BestiaryBuyPayload.TYPE,
                BestiaryBuyPayload.CODEC,
                (p, ctx) ->
                        GameThread.run(
                                ctx,
                                () -> {
                                    if (ctx.player() instanceof ServerPlayer player
                                            && CodexSession.isOpenFor(player)) {
                                        buySigils(player, p.entityId(), p.count());
                                    }
                                }));
        registrar.playToClient(
                BestiaryStatePayload.TYPE,
                BestiaryStatePayload.CODEC,
                (p, ctx) -> GameThread.run(ctx, () -> client.ifPresent(c -> c.handle(p))));
    }

    private void sendState(ServerPlayer player) {
        if (!repository.rules().enabled()) return;
        PacketDistributor.sendToPlayer(
                player,
                BestiaryStatePayload.of(
                        read.execute(
                                new ReadJournalParams(
                                        CreatureCatalog.ids(),
                                        offers::settings,
                                        new PlayerKillBook(player),
                                        offers::offer))));
    }

    /** Writes what every creature's settings currently are. */
    private void writeReference() {
        Map<String, CreatureSettings> creatures = new HashMap<>();
        Map<String, Long> prices = new HashMap<>();
        for (String id : CreatureCatalog.ids()) {
            creatures.put(id, offers.settings(id));
            prices.put(id, offers.offer(id).price());
        }
        Path file =
                ModPaths.config(BestiaryConstants.CREATURE_FOLDER)
                        .resolve(BestiaryConstants.REFERENCE_FILE);
        try {
            ReferenceFile.write(file, creatures, prices);
        } catch (IOException ex) {
            ModConstants.LOG.error("Could not write {}", file, ex);
        }
    }

    /** What sigils may do, by these settings. */
    public SummonRules summonRules() {
        return new SummonRules() {
            /** Whether the creature has a sigil. */
            @Override
            public boolean allows(String entityId) {
                return offers.settings(entityId).sigil();
            }

            /** The creature's loot settings, and the drops its price counted. */
            @Override
            public LootRule loot(String entityId) {
                CreatureSettings settings = offers.settings(entityId);
                Optional<Set<String>> priced =
                        offers.survey(entityId)
                                .map(survey -> SigilPrice.expected(settings, survey).keySet());
                return new LootRule(settings.loot(), settings.keep(), priced);
            }
        };
    }

    private void buySigils(ServerPlayer player, String entityId, int count) {
        ResourceLocation target = ResourceLocation.tryParse(entityId);
        if (!repository.rules().enabled()
                || target == null
                || !CreatureCatalog.ids().contains(entityId)) {
            return;
        }
        Optional<Failure> failure =
                buy.execute(
                        new BuySigilParams(
                                offers.settings(entityId),
                                new PlayerKillBook(player).of(entityId),
                                offers.offer(entityId).price(),
                                count,
                                accounts.of(player),
                                many ->
                                        ItemHandlerHelper.giveItemToPlayer(
                                                player, Sigils.of(target, many))));
        if (failure.isEmpty()) sendState(player);
    }
}
