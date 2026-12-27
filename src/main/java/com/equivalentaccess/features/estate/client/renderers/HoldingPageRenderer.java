package com.equivalentaccess.features.estate.client.renderers;

import static com.equivalentaccess.core.constants.Constants.Income.PAGE_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_MIDDLE;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_RIGHT;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.estate.domain.calculators.EstateViewCalculator;
import com.equivalentaccess.features.estate.game.dtos.EstateRowDto;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import net.minecraft.network.chat.Component;

/** One holding's page: its picture, its figures, what waits in it and the seals that buy it. */
public final class HoldingPageRenderer {
    /** Draws the whole page. */
    public static void render(
            EstateDrawRenderer draw, EstateRowDto row, long balance, float reveal) {
        draw.text(EstateDrawRenderer.words("index"), PAGE_LEFT, 11, draw.wax());
        draw.centred(Component.literal(row.name()), PAGE_MIDDLE + 8, 11, draw.ink());
        draw.right(Component.literal("<  >"), PAGE_RIGHT, 11, draw.ink());
        draw.rule(22);
        draw.scene(row, PAGE_LEFT, 27, reveal);
        draw.text(
                row.tier() > 0
                        ? EstateDrawRenderer.words(
                                "tier_held", EstateViewCalculator.roman(row.tier()), row.owned())
                        : EstateDrawRenderer.words("held", row.owned()),
                PAGE_LEFT,
                27,
                draw.muted());
        if (row.capMinutes() > 0) {
            draw.right(
                    EstateDrawRenderer.words(
                            "holds", EstateDrawRenderer.waitText(row.capMinutes())),
                    PAGE_RIGHT,
                    27,
                    draw.muted());
        }
        draw.rule(81);
        figures(draw, row);
        if (row.capacity() > 0 || row.stored() > 0) store(draw, row);
        draw.rule(156);
        seals(draw, row, balance);
    }

    /** What the owned ones yield, what the next one is worth and the next tier. */
    private static void figures(EstateDrawRenderer draw, EstateRowDto row) {
        draw.text(EstateDrawRenderer.words("yields_now"), PAGE_LEFT, 85, draw.muted());
        draw.right(
                EstateDrawRenderer.words("rate", EstateDrawRenderer.coins(row.income())),
                PAGE_RIGHT,
                85,
                draw.ink());
        if (row.bulkCount() > 0) {
            line(draw, 95, "payback", EstateViewCalculator.minutesFor(row.cost(), row.gain()));
        }
        if (row.nextAt() == 0) return;
        draw.text(
                EstateDrawRenderer.words(
                        "next_tier", EstateViewCalculator.roman(row.tier() + 1), row.nextAt()),
                PAGE_LEFT,
                105,
                draw.wax());
        draw.right(
                EstateDrawRenderer.words("progress", row.owned(), row.nextAt()),
                PAGE_RIGHT,
                105,
                draw.muted());
        draw.bar(113, row.owned(), row.nextAt());
    }

    /** A named wait, left out when it never ends. */
    private static void line(EstateDrawRenderer draw, int y, String key, OptionalLong minutes) {
        if (minutes.isEmpty()) return;
        draw.text(EstateDrawRenderer.words(key), PAGE_LEFT, y, draw.muted());
        draw.right(EstateDrawRenderer.waitText(minutes.getAsLong()), PAGE_RIGHT, y, draw.ink());
    }

    /** What waits here, how full that is and the button that collects it. */
    private static void store(EstateDrawRenderer draw, EstateRowDto row) {
        draw.rule(116);
        boolean full = EstateViewCalculator.full(row.stored(), row.capacity());
        draw.text(
                EstateDrawRenderer.words("waiting"),
                PAGE_LEFT,
                120,
                full ? draw.wax() : draw.muted());
        draw.right(
                EstateDrawRenderer.coins(row.stored()),
                PAGE_RIGHT,
                120,
                full ? draw.wax() : draw.ink());
        draw.bar(131, row.stored(), row.capacity());
        draw.button(EstateDrawRenderer.words("collect"), PAGE_LEFT, 136, 68, row.stored() > 0);
        if (full) {
            draw.right(EstateDrawRenderer.words("full_now"), PAGE_RIGHT, 141, draw.wax());
            return;
        }
        OptionalLong left =
                EstateViewCalculator.minutesFor(row.capacity() - row.stored(), row.income());
        if (row.capacity() > 0 && left.isPresent()) {
            draw.right(
                    EstateDrawRenderer.words(
                            "full_in", EstateDrawRenderer.waitText(left.getAsLong())),
                    PAGE_RIGHT,
                    141,
                    draw.muted());
        }
    }

    /** Lists what the next tier changes while the mouse is over its line. */
    public static void hover(EstateDrawRenderer draw, EstateRowDto row, int mouseX, int mouseY) {
        if (row.nextAt() == 0 || !draw.over(mouseX, mouseY, 103, 117)) return;
        List<Component> lines = new ArrayList<>();
        lines.add(EstateDrawRenderer.words("tier", EstateViewCalculator.roman(row.tier() + 1)));
        if (row.nextPercent() > 0) {
            lines.add(EstateDrawRenderer.words("tier_yield", row.nextPercent()));
        }
        if (row.nextCapMinutes() != row.capMinutes()) {
            lines.add(
                    EstateDrawRenderer.words(
                            "tier_holds",
                            EstateDrawRenderer.waitText(row.nextCapMinutes()),
                            EstateDrawRenderer.waitText(row.capMinutes())));
        }
        if (row.nextPace() != 0) {
            lines.add(EstateDrawRenderer.words(row.nextPace() < 0 ? "slower" : "faster"));
        }
        draw.tooltip(lines, mouseX, mouseY);
    }

    /** The three seals, a line each, or that no more can be owned. */
    private static void seals(EstateDrawRenderer draw, EstateRowDto row, long balance) {
        if (row.bulkCount() == 0) {
            draw.centred(
                    EstateDrawRenderer.words("max"),
                    PAGE_MIDDLE,
                    sealY(Enums.BuyAmount.BULK) + 1,
                    draw.wax());
            return;
        }
        for (Enums.BuyAmount amount : Enums.BuyAmount.values()) {
            boolean ready = affordable(row, amount, balance);
            Component label =
                    switch (amount) {
                        case ONE -> EstateDrawRenderer.words("one");
                        // the usual ten is written as a word
                        case BULK ->
                                row.bulkCount() == Constants.Income.DEFAULT_BULK
                                        ? EstateDrawRenderer.words("ten")
                                        : EstateDrawRenderer.words("bulk", row.bulkCount());
                        case ALL ->
                                row.allCount() == 0
                                        ? EstateDrawRenderer.words("all_none")
                                        : EstateDrawRenderer.words("all", row.allCount());
                    };
            long price =
                    switch (amount) {
                        case ONE -> row.cost();
                        case BULK -> row.tenCost();
                        case ALL -> row.allCount() == 0 ? row.cost() : row.allCost();
                    };
            int y = sealY(amount);
            int colour = ready ? draw.ink() : draw.faint();
            draw.seal(PAGE_LEFT, y, ready);
            draw.text(label, PAGE_LEFT + 14, y + 1, colour);
            draw.right(EstateDrawRenderer.coins(price), PAGE_RIGHT, y + 1, colour);
        }
    }

    /** The top of an amount's line. */
    public static int sealY(Enums.BuyAmount amount) {
        return switch (amount) {
            case ONE -> 161;
            case BULK -> 176;
            case ALL -> 191;
        };
    }

    /** Whether the balance covers that amount. */
    public static boolean affordable(EstateRowDto row, Enums.BuyAmount amount, long balance) {
        if (row.bulkCount() == 0) return false;
        return switch (amount) {
            case ONE -> balance >= row.cost();
            case BULK -> balance >= row.tenCost();
            case ALL -> row.allCount() > 0;
        };
    }
}
