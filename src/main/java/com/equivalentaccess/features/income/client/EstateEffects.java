package com.equivalentaccess.features.income.client;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.domain.Motion;
import com.equivalentaccess.features.income.integration.EstateRow;
import com.equivalentaccess.features.income.integration.EstateStatePayload;
import com.equivalentaccess.shared.codex.ClientFeedback;
import java.util.Optional;

/** The animations of the Estate, each started once the server confirms what was asked. */
final class EstateEffects {
    /** Where sounds are played. */
    private final ClientFeedback feedback;

    /** A purchase asked for and not yet told. */
    private Optional<Purchase> asked = Optional.empty();

    /** The last purchase the server confirmed. */
    private Optional<Purchase> bought = Optional.empty();

    /** The tick it was confirmed. */
    private int boughtAt;

    /** What it added to the yield a minute. */
    private long gained;

    /** Sounds play through {@code feedback}, as the player set them. */
    EstateEffects(ClientFeedback feedback) {
        this.feedback = feedback;
    }

    /** Remembers a purchase until the server tells its result. */
    void asked(EstateRow row, Enums.BuyAmount amount) {
        asked = Optional.of(new Purchase(row.id(), amount, row.owned(), row.income()));
    }

    /**
     * Starts what a fresh state confirms. Returns the holding whose first one it was, so that its
     * page can be opened.
     */
    Optional<String> confirm(EstateStatePayload state, int now) {
        if (asked.isEmpty()) return Optional.empty();
        Purchase wanted = asked.get();
        Optional<EstateRow> row =
                state.rows().stream()
                        .filter(r -> r.id().equals(wanted.id()) && r.owned() > wanted.owned())
                        .findFirst();
        if (row.isEmpty()) return Optional.empty();
        asked = Optional.empty();
        bought = Optional.of(wanted);
        boughtAt = now;
        gained = row.get().income() - wanted.income();
        feedback.play(IncomeConstants.STAMP_SOUND);
        return wanted.owned() == 0 ? Optional.of(wanted.id()) : Optional.empty();
    }

    /** Drops what was asked and never told. */
    void forget() {
        asked = Optional.empty();
    }

    /** How far a holding's first scene has inked in; 1 when there is nothing to show. */
    float reveal(String holdingId, float now) {
        return bought.filter(p -> p.id().equals(holdingId) && p.owned() == 0)
                .map(p -> Motion.progress(boughtAt, now, IncomeConstants.REVEAL_TICKS))
                .orElse(1f);
    }

    /** Draws the seal coming down on a holding that was just bought more of. */
    void draw(EstateDraw draw, String holdingId, float now) {
        if (bought.isEmpty()) return;
        Purchase purchase = bought.get();
        if (!purchase.id().equals(holdingId) || purchase.owned() == 0) return;
        float progress = Motion.progress(boughtAt, now, IncomeConstants.STAMP_TICKS);
        if (progress >= 1) return;
        draw.stamp(HoldingPage.sealY(purchase.amount()), progress);
        draw.right(
                EstateDraw.words("rate", EstateDraw.coins(gained)),
                EstateDraw.RIGHT,
                69,
                draw.wax());
    }
}
