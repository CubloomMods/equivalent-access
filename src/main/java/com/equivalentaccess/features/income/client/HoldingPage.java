package com.equivalentaccess.features.income.client;

import static com.equivalentaccess.features.income.client.EstateDraw.LEFT;
import static com.equivalentaccess.features.income.client.EstateDraw.MIDDLE;
import static com.equivalentaccess.features.income.client.EstateDraw.RIGHT;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.income.domain.EstateView;
import com.equivalentaccess.features.income.integration.LedgerRow;
import com.equivalentaccess.features.income.integration.LedgerStatePayload;
import java.util.Optional;
import java.util.OptionalLong;
import net.minecraft.network.chat.Component;

/** One holding's page: its picture, its figures, what waits in it and the seals that buy it. */
final class HoldingPage {
    /** Draws the whole page. */
    static void render(EstateDraw draw, LedgerRow row, LedgerStatePayload state, long balance) {
        draw.text(EstateDraw.words("index"), LEFT, 11, draw.wax());
        draw.centred(Component.literal(row.name()), MIDDLE + 8, 11, draw.ink());
        draw.right(Component.literal("<  >"), RIGHT, 11, draw.ink());
        draw.rule(22);
        boolean owned = row.owned() > 0;
        draw.icon(
                row.icon(),
                owned ? MIDDLE - 24 : MIDDLE - 20,
                owned ? 28 : 27,
                owned ? 3 : 2.5f,
                owned);
        draw.rule(81);
        if (row.owned() > 0) {
            figures(draw, row);
            if (row.capacity() > 0 || row.stored() > 0) store(draw, row);
        } else {
            offer(draw, row, state, balance);
        }
        draw.rule(156);
        seals(draw, row, balance);
    }

    /** What the owned ones yield, what the next one is worth and the next bonus. */
    private static void figures(EstateDraw draw, LedgerRow row) {
        draw.text(EstateDraw.words("held", row.owned()), LEFT, 85, draw.ink());
        draw.right(EstateDraw.words("rate", EstateDraw.coins(row.income())), RIGHT, 85, draw.ink());
        line(draw, 95, "payback", EstateView.minutesFor(row.cost(), row.gain()));
        if (row.bonusAt() == 0) return;
        draw.text(
                EstateDraw.words("bonus", row.bonusAt(), row.bonusTimes()), LEFT, 105, draw.wax());
        draw.right(
                EstateDraw.words("progress", row.owned(), row.bonusAt()), RIGHT, 105, draw.muted());
    }

    /** What a holding not yet owned would bring. */
    private static void offer(
            EstateDraw draw, LedgerRow row, LedgerStatePayload state, long balance) {
        draw.centred(EstateDraw.words("not_yet"), MIDDLE, 72, draw.muted());
        draw.text(EstateDraw.words("each"), LEFT, 85, draw.muted());
        draw.right(EstateDraw.words("plus", EstateDraw.coins(row.gain())), RIGHT, 85, draw.ink());
        line(draw, 95, "pays_back", EstateView.minutesFor(row.cost(), row.gain()));
        long missing = row.cost() - balance - state.waiting();
        if (row.cost() > balance) {
            line(draw, 105, "can_buy", EstateView.minutesFor(missing, state.ratePerMinute()));
        }
    }

    /** A named wait, left out when it never ends. */
    private static void line(EstateDraw draw, int y, String key, OptionalLong minutes) {
        if (minutes.isEmpty()) return;
        draw.text(EstateDraw.words(key), LEFT, y, draw.muted());
        draw.right(EstateDraw.waitText(minutes.getAsLong()), RIGHT, y, draw.ink());
    }

    /** What waits here, how full that is and the button that collects it. */
    private static void store(EstateDraw draw, LedgerRow row) {
        draw.rule(116);
        boolean full = row.capacity() > 0 && row.stored() >= row.capacity();
        draw.text(EstateDraw.words("waiting"), LEFT, 120, full ? draw.wax() : draw.muted());
        draw.right(
                EstateDraw.words(
                        "of", EstateDraw.coins(row.stored()), EstateDraw.coins(row.capacity())),
                RIGHT,
                120,
                full ? draw.wax() : draw.ink());
        draw.bar(131, row.stored(), row.capacity());
        draw.button(EstateDraw.words("collect"), LEFT, 136, 68, row.stored() > 0);
        if (full) {
            draw.right(EstateDraw.words("full_now"), RIGHT, 141, draw.wax());
            return;
        }
        OptionalLong left = EstateView.minutesFor(row.capacity() - row.stored(), row.income());
        if (row.capacity() > 0 && left.isPresent()) {
            draw.right(
                    EstateDraw.words("full_in", EstateDraw.waitText(left.getAsLong())),
                    RIGHT,
                    141,
                    draw.muted());
        }
    }

    /** The three seals, a line each: one, ten and all the balance reaches. */
    private static void seals(EstateDraw draw, LedgerRow row, long balance) {
        for (Enums.BuyAmount amount : Enums.BuyAmount.values()) {
            boolean ready = affordable(row, amount, balance);
            Component label =
                    switch (amount) {
                        case ONE -> EstateDraw.words("one");
                        case TEN -> EstateDraw.words("ten");
                        case ALL ->
                                row.allCount() == 0
                                        ? EstateDraw.words("all_none")
                                        : EstateDraw.words("all", row.allCount());
                    };
            long price =
                    switch (amount) {
                        case ONE -> row.cost();
                        case TEN -> row.tenCost();
                        case ALL -> row.allCount() == 0 ? row.cost() : row.allCost();
                    };
            int y = sealY(amount);
            int colour = ready ? draw.ink() : draw.faint();
            draw.seal(LEFT, y, ready);
            draw.text(label, LEFT + 14, y + 1, colour);
            draw.right(EstateDraw.coins(price), RIGHT, y + 1, colour);
        }
    }

    /** The top of an amount's line. */
    private static int sealY(Enums.BuyAmount amount) {
        return switch (amount) {
            case ONE -> 161;
            case TEN -> 176;
            case ALL -> 191;
        };
    }

    /** Whether the balance covers that amount. */
    private static boolean affordable(LedgerRow row, Enums.BuyAmount amount, long balance) {
        return switch (amount) {
            case ONE -> balance >= row.cost();
            case TEN -> balance >= row.tenCost();
            case ALL -> row.allCount() > 0;
        };
    }

    /** The amount whose line is at this point, when it can be bought. */
    static Optional<Enums.BuyAmount> buyAt(LedgerRow row, double x, double y, long balance) {
        if (x < LEFT || x >= RIGHT) return Optional.empty();
        for (Enums.BuyAmount amount : Enums.BuyAmount.values()) {
            int top = sealY(amount) - 3;
            if (y >= top && y < top + 15 && affordable(row, amount, balance)) {
                return Optional.of(amount);
            }
        }
        return Optional.empty();
    }

    /** Whether a click is on the button that collects this holding. */
    static boolean onCollect(LedgerRow row, double x, double y) {
        return row.stored() > 0 && x >= LEFT && x < LEFT + 68 && y >= 136 && y < 153;
    }
}
