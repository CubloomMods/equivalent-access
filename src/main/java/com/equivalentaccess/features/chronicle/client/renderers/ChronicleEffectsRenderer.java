package com.equivalentaccess.features.chronicle.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.chronicle.client.states.CollectionState;
import com.equivalentaccess.features.chronicle.client.states.PurchaseState;
import com.equivalentaccess.features.chronicle.domain.clocks.AnimationClock;
import com.equivalentaccess.features.chronicle.domain.states.PendingAskState;
import com.equivalentaccess.features.chronicle.game.dtos.ChronicleRowDto;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleStatePayload;
import com.equivalentaccess.features.codex.domain.calculators.MotionCalculator;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import java.util.Optional;
import net.minecraft.Util;

/** The animations of the Chronicle, each started once the server confirms what was asked. */
public final class ChronicleEffectsRenderer {
    /** Where sounds are played. */
    private final ClientFeedbackService feedback;

    /** A purchase asked for and not yet told. */
    private Optional<PurchaseState> asked = Optional.empty();

    /** The tick collecting was asked for. */
    private float collectingAt;

    /** The last purchase the server confirmed. */
    private Optional<PurchaseState> bought = Optional.empty();

    /** The tick it was confirmed. */
    private float boughtAt;

    /** What it added to the yield a minute. */
    private long gained;

    /** What waited and the balance when collecting was asked for. */
    private Optional<CollectionState> collecting = Optional.empty();

    /** The last collection the server confirmed. */
    private Optional<CollectionState> collected = Optional.empty();

    /** The tick it was confirmed. */
    private float collectedAt;

    /** Keeps a second click from buying again before the answer. */
    private final PendingAskState pending = new PendingAskState(Constants.Income.ANSWER_TICKS);

    /** Times the animations, across windows. */
    private final AnimationClock clock = new AnimationClock(Util::getMillis);

    /** Sounds play through {@code feedback}, as the player set them. */
    public ChronicleEffectsRenderer(ClientFeedbackService feedback) {
        this.feedback = feedback;
    }

    /** Remembers a purchase until the server tells its result. */
    public void asked(ChronicleRowDto row, Enums.BuyAmount amount) {
        pending.ask(row.id(), clock.ticks());
        asked = Optional.of(new PurchaseState(row.id(), amount, row.owned(), row.income()));
    }

    /** True while a purchase of this story has not been answered. */
    public boolean awaiting(String storyId) {
        return pending.awaits(storyId, clock.ticks());
    }

    /** Remembers a collection until the server tells its result. */
    public void collecting(CollectionState asked) {
        collectingAt = clock.ticks();
        collecting = Optional.of(asked);
    }

    /**
     * Starts what a fresh state confirms. Returns the story whose first one it was, so that its
     * page can be opened.
     */
    public Optional<String> confirm(ChronicleStatePayload state) {
        float now = clock.ticks();
        if (asked.filter(p -> pending.awaits(p.id(), now)).isEmpty()) asked = Optional.empty();
        if (now - collectingAt > Constants.Income.ANSWER_TICKS) collecting = Optional.empty();
        confirmCollection(state, now);
        if (asked.isEmpty()) return Optional.empty();
        PurchaseState wanted = asked.get();
        Optional<ChronicleRowDto> row =
                state.rows().stream()
                        .filter(r -> r.id().equals(wanted.id()) && r.owned() > wanted.owned())
                        .findFirst();
        if (row.isEmpty()) return Optional.empty();
        asked = Optional.empty();
        pending.clear();
        bought = Optional.of(wanted);
        boughtAt = now;
        gained = row.get().income() - wanted.income();
        feedback.play(Constants.Income.STAMP_SOUND);
        return wanted.owned() == 0 ? Optional.of(wanted.id()) : Optional.empty();
    }

    /** Starts the coins once less waits than when collecting was asked for. */
    private void confirmCollection(ChronicleStatePayload state, float now) {
        if (collecting.isEmpty()) return;
        CollectionState wanted = collecting.get();
        // what is left of the collected one, as the others fill on meanwhile
        long left =
                wanted.story()
                        .map(id ->
                                state.rows().stream()
                                        .filter(r -> r.id().equals(id))
                                        .mapToLong(ChronicleRowDto::stored)
                                        .sum())
                        .orElseGet(state::waiting);
        if (left >= wanted.amount()) return;
        collected = collecting;
        collecting = Optional.empty();
        collectedAt = now;
        feedback.play(Constants.Income.COLLECT_SOUND);
    }

    /** The balance to show: counting up while coins are still flying. */
    public long shownBalance(long balance, CodexThemeEntity theme) {
        float now = clock.ticks();
        return collected
                .map(c ->
                        MotionCalculator.between(
                                c.balance(),
                                balance,
                                MotionCalculator.progress(collectedAt, now, theme.coinTicks())))
                .orElse(balance);
    }

    /** Draws the coins on their way to the balance. */
    public void burst(ChronicleDrawRenderer draw) {
        float now = clock.ticks();
        if (collected.isEmpty()) return;
        float progress = MotionCalculator.progress(collectedAt, now, draw.theme().coinTicks());
        if (progress < 1 && feedback.flyingCoins()) draw.coins(collected.get(), progress);
    }

    /** Drops what was asked and never told. */
    public void forget() {
        // a purchase still unanswered keeps blocking a repeat, until its wait is over
        asked = Optional.empty();
        collecting = Optional.empty();
    }

    /** How far a story's first scene has inked in; 1 when there is nothing to show. */
    public float reveal(String storyId, CodexThemeEntity theme) {
        float now = clock.ticks();
        return bought.filter(p -> p.id().equals(storyId) && p.owned() == 0)
                .map(p -> MotionCalculator.progress(boughtAt, now, theme.inkTicks()))
                .orElse(1f);
    }

    /** Draws the seal coming down on a story that was just bought more of. */
    public void draw(ChronicleDrawRenderer draw, String storyId) {
        float now = clock.ticks();
        if (bought.isEmpty()) return;
        PurchaseState purchase = bought.get();
        if (!purchase.id().equals(storyId) || purchase.owned() == 0) return;
        float progress = MotionCalculator.progress(boughtAt, now, draw.theme().stampTicks());
        if (progress >= 1) return;
        draw.burst(Constants.Income.BUY_Y, progress);
        draw.note(
                ChronicleDrawRenderer.words("rate", CoinLabelsFormatter.component(gained)),
                Constants.Income.PAGE_RIGHT,
                80);
    }
}
