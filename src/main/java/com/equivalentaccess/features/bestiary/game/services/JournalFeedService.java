package com.equivalentaccess.features.bestiary.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.domain.entities.BestiaryRulesEntity;
import com.equivalentaccess.features.bestiary.domain.entities.JournalEntity;
import com.equivalentaccess.features.bestiary.domain.entities.SigilOfferEntity;
import com.equivalentaccess.features.bestiary.domain.queues.SurveyQueue;
import com.equivalentaccess.features.bestiary.domain.repositories.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.usecases.ReadJournalParams;
import com.equivalentaccess.features.bestiary.domain.usecases.ReadJournalUseCase;
import com.equivalentaccess.features.bestiary.game.handlers.ReferenceWriterHandler;
import com.equivalentaccess.features.bestiary.game.payloads.BestiaryStatePayload;
import com.equivalentaccess.features.bestiary.game.payloads.RowPayload;
import com.equivalentaccess.features.bestiary.game.repositories.PlayerKillBookRepository;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What goes to open journals: the whole of it when one is opened, then only the lines that change.
 * No player ever waits for drops to be learned: a line goes out without its price and follows when
 * the price is ready, one creature a tick.
 */
public final class JournalFeedService {
    /** The pack's rules. */
    private final BestiaryRepository repository;

    /** Settings, drops and prices of creatures. */
    private final SigilOffersService offers;

    /** Item values, watched for changes. */
    private final PriceListService prices;

    /** Writes the reference file when nothing else waits. */
    private final ReferenceWriterHandler reference;

    /** Puts together what one player may see. */
    private final ReadJournalUseCase read = new ReadJournalUseCase();

    // creatures a player is waiting to see the price of; at most one entry a creature
    /** Creatures a player waits to see the price of, one entry each. */
    private final SurveyQueue wanted = new SurveyQueue();

    /** The rules as last seen; a new object means they changed. */
    private Object rulesSent = BestiaryRulesEntity.DEFAULT;

    /** The item values as last seen. */
    private Object valuesSent = new Object();

    /** The sell percentages as last seen. */
    private Object percentagesSent = new Object();

    /** Whether the Bestiary was on at the last look. */
    private boolean enabled = true;

    /** Whether the world has the Bestiary on. */
    private final BooleanSupplier offered;

    /** Sends journals built from these. */
    public JournalFeedService(
            BestiaryRepository repository,
            SigilOffersService offers,
            PriceListService prices,
            ReferenceWriterHandler reference,
            BooleanSupplier offered) {
        this.offered = offered;
        this.repository = repository;
        this.offers = offers;
        this.prices = prices;
        this.reference = reference;
    }

    /** Sends everything the player may see. */
    public void whole(ServerPlayer player) {
        if (!offered.getAsBoolean()) return;
        JournalEntity journal = read(player, CreatureCatalogService.ids());
        PacketDistributor.sendToPlayer(player, BestiaryStatePayload.of(journal));
    }

    /** Sends one line, to a player who has the Codex open and knows the creature. */
    public void line(ServerPlayer player, String entityId) {
        if (!offered.getAsBoolean() || !CodexSessionState.isOpenFor(player)) return;
        read(player, List.of(entityId))
                .known()
                .forEach(row -> PacketDistributor.sendToPlayer(player, new RowPayload(row)));
    }

    /** What this player may see of these creatures. */
    private JournalEntity read(ServerPlayer player, List<String> creatures) {
        return read.execute(
                new ReadJournalParams(
                        creatures,
                        offers::settings,
                        new PlayerKillBookRepository(player),
                        this::offer,
                        repository.rules().unseenDrops(),
                        offers::sells));
    }

    /** A creature's offer, or one without a price while its drops are learned later. */
    private SigilOfferEntity offer(String entityId) {
        if (offers.learned(entityId)) return offers.offer(entityId);
        wanted.want(entityId);
        return offers.pending(entityId);
    }

    /** Learns one creature a tick, those a player waits for first, and watches for changes. */
    public void tick(MinecraftServer server) {
        // nobody is shown a price while the Bestiary is off
        if (!offered.getAsBoolean()) wanted.clear();
        wanted.next()
                .ifPresentOrElse(
                        id -> {
                            offers.offer(id);
                            server.getPlayerList().getPlayers().forEach(player -> line(player, id));
                        },
                        reference::tick);
        if (server.getTickCount() % Constants.Bestiary.CHANGE_CHECK_TICKS == 0) refresh(server);
    }

    /** Sends open journals again after the rules, a value or a percentage changed. */
    private void refresh(MinecraftServer server) {
        Object rules = repository.rules();
        Object values = prices.items();
        Object percentages = List.of(prices.settings(), offers.percent(), offered.getAsBoolean());
        if (rules == rulesSent && values == valuesSent && percentages.equals(percentagesSent)) {
            return;
        }
        boolean on = offered.getAsBoolean();
        // the file has prices only while on, so write it again
        if (on != enabled) reference.restart();
        enabled = on;
        rulesSent = rules;
        valuesSent = values;
        percentagesSent = percentages;
        server.getPlayerList().getPlayers().stream()
                .filter(CodexSessionState::isOpenFor)
                .forEach(this::whole);
    }

    /**
     * Learns the creature a player is looking at before the others. Only one the player has met can
     * jump the queue.
     */
    public void opened(ServerPlayer player, String entityId) {
        if (!CreatureCatalogService.has(entityId) || offers.learned(entityId)) return;
        if (new PlayerKillBookRepository(player).of(entityId).revealed()) wanted.first(entityId);
    }

    /** Drops what was still to be learned. */
    public void stop() {
        wanted.clear();
    }
}
