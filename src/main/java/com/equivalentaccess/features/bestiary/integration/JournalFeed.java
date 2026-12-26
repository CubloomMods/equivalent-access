package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.domain.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.BestiaryRules;
import com.equivalentaccess.features.bestiary.domain.Journal;
import com.equivalentaccess.features.bestiary.domain.SigilOffer;
import com.equivalentaccess.features.bestiary.domain.SurveyQueue;
import com.equivalentaccess.features.bestiary.usecases.ReadJournalParams;
import com.equivalentaccess.features.bestiary.usecases.ReadJournalUseCase;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.economy.value.domain.services.PriceListService;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What goes to open journals: the whole of it when one is opened, then only the lines that change.
 * No player ever waits for drops to be learned: a line goes out without its price and follows when
 * the price is ready, one creature a tick.
 */
final class JournalFeed {
    /** The pack's rules. */
    private final BestiaryRepository repository;

    /** Settings, drops and prices of creatures. */
    private final SigilOffers offers;

    /** Item values, watched for changes. */
    private final PriceListService prices;

    /** Writes the reference file when nothing else waits. */
    private final ReferenceWriter reference;

    /** Puts together what one player may see. */
    private final ReadJournalUseCase read = new ReadJournalUseCase();

    // creatures a player is waiting to see the price of; at most one entry a creature
    /** Creatures a player waits to see the price of, one entry each. */
    private final SurveyQueue wanted = new SurveyQueue();

    /** The rules as last seen; a new object means they changed. */
    private Object rulesSent = BestiaryRules.DEFAULT;

    /** The item values as last seen. */
    private Object valuesSent = new Object();

    /** The sell percentages as last seen. */
    private Object percentagesSent = new Object();

    /** Whether the Bestiary was on at the last look. */
    private boolean enabled = true;

    /** Sends journals built from these. */
    JournalFeed(
            BestiaryRepository repository,
            SigilOffers offers,
            PriceListService prices,
            ReferenceWriter reference) {
        this.repository = repository;
        this.offers = offers;
        this.prices = prices;
        this.reference = reference;
    }

    /** Sends everything the player may see. */
    void whole(ServerPlayer player) {
        if (!repository.rules().enabled()) return;
        Journal journal = read(player, CreatureCatalog.ids());
        PacketDistributor.sendToPlayer(player, BestiaryStatePayload.of(journal));
    }

    /** Sends one line, to a player who has the Codex open and knows the creature. */
    void line(ServerPlayer player, String entityId) {
        if (!repository.rules().enabled() || !CodexSessionState.isOpenFor(player)) return;
        read(player, List.of(entityId))
                .known()
                .forEach(row -> PacketDistributor.sendToPlayer(player, new RowPayload(row)));
    }

    /** What this player may see of these creatures. */
    private Journal read(ServerPlayer player, List<String> creatures) {
        return read.execute(
                new ReadJournalParams(
                        creatures,
                        offers::settings,
                        new PlayerKillBook(player),
                        this::offer,
                        repository.rules().unseenDrops(),
                        offers::sells));
    }

    /** A creature's offer, or one without a price while its drops are learned later. */
    private SigilOffer offer(String entityId) {
        if (offers.learned(entityId)) return offers.offer(entityId);
        wanted.want(entityId);
        return offers.pending(entityId);
    }

    /** Learns one creature a tick, those a player waits for first, and watches for changes. */
    void tick(MinecraftServer server) {
        // nobody is shown a price while the Bestiary is off
        if (!repository.rules().enabled()) wanted.clear();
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
        Object values = prices.values();
        Object percentages = prices.settings();
        if (rules == rulesSent && values == valuesSent && percentages.equals(percentagesSent)) {
            return;
        }
        boolean on = repository.rules().enabled();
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
    void opened(ServerPlayer player, String entityId) {
        if (!CreatureCatalog.has(entityId) || offers.learned(entityId)) return;
        if (new PlayerKillBook(player).of(entityId).revealed()) wanted.first(entityId);
    }

    /** Drops what was still to be learned. */
    void stop() {
        wanted.clear();
    }
}
