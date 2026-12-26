package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.bestiary.client.BestiaryClient;
import com.equivalentaccess.features.bestiary.data.JsonBestiaryRepository;
import com.equivalentaccess.features.bestiary.data.ReferenceFile;
import com.equivalentaccess.features.bestiary.domain.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.usecases.ReadJournalParams;
import com.equivalentaccess.features.bestiary.usecases.ReadJournalUseCase;
import com.equivalentaccess.features.summon.domain.LootRule;
import com.equivalentaccess.features.summon.domain.SummonRules;
import com.equivalentaccess.shared.codex.CodexSession;
import com.equivalentaccess.shared.codex.HubTabs;
import com.equivalentaccess.shared.platform.GameThread;
import com.equivalentaccess.shared.platform.ModPaths;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The Bestiary: what the pack says about each creature. */
public final class BestiarySlice implements FeatureSlice {
    private final BestiaryRepository repository =
            new JsonBestiaryRepository(ModPaths.config(""), () -> System.nanoTime() / 1_000_000);
    private final ReadJournalUseCase read = new ReadJournalUseCase();
    private Optional<BestiaryClient> client = Optional.empty();

    /** Returns "bestiary". */
    @Override
    public String name() {
        return "bestiary";
    }

    /** Adds the saved data, the messages and the reference file, and counts kills. */
    @Override
    public void registerCommon(IEventBus modBus) {
        BestiaryData.ATTACHMENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, LivingDeathEvent.class, KillCounter::onDeath);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, LivingDropsEvent.class, KillCounter::onDrops);
        modBus.addListener(RegisterPayloadHandlersEvent.class, this::registerMessages);
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, e -> writeReference());
        NeoForge.EVENT_BUS.addListener(
                OnDatapackSyncEvent.class,
                e -> {
                    if (e.getPlayer() == null) writeReference();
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
                                        this::settings,
                                        new PlayerKillBook(player)))));
    }

    /** Writes what every creature's settings currently are. */
    private void writeReference() {
        Map<String, CreatureSettings> creatures = new HashMap<>();
        for (String id : CreatureCatalog.ids()) creatures.put(id, settings(id));
        Path file =
                ModPaths.config(BestiaryConstants.CREATURE_FOLDER)
                        .resolve(BestiaryConstants.REFERENCE_FILE);
        try {
            ReferenceFile.write(file, creatures);
        } catch (IOException ex) {
            ModConstants.LOG.error("Could not write {}", file, ex);
        }
    }

    /** The settings of one creature, by the current rules. */
    CreatureSettings settings(String entityId) {
        boolean tagged =
                BuiltInRegistries.ENTITY_TYPE
                        .getOptional(ResourceLocation.tryParse(entityId))
                        .map(type -> type.is(Tags.EntityTypes.BOSSES))
                        .orElse(false);
        return repository.rules().resolve(entityId, tagged, repository.override(entityId));
    }

    /** What sigils may do, by these settings. */
    public SummonRules summonRules() {
        return new SummonRules() {
            /** Whether the creature has a sigil. */
            @Override
            public boolean allows(String entityId) {
                return settings(entityId).sigil();
            }

            /** The creature's loot settings. */
            @Override
            public LootRule loot(String entityId) {
                CreatureSettings settings = settings(entityId);
                return new LootRule(settings.loot(), settings.keep());
            }
        };
    }
}
