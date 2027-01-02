package com.equivalentaccess.features.chronicle.client.renderers;

import static com.equivalentaccess.core.constants.Constants.Income.BUY_WIDTH;
import static com.equivalentaccess.core.constants.Constants.Income.BUY_Y;
import static com.equivalentaccess.core.constants.Constants.Income.HELP_X;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_MIDDLE;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_RIGHT;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.chronicle.client.calculators.BuyAmountCalculator;
import com.equivalentaccess.features.chronicle.domain.calculators.ChronicleViewCalculator;
import com.equivalentaccess.features.chronicle.game.dtos.ChronicleRowDto;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** One story's page: its picture, its figures, what waits in it and the seals that buy it. */
public final class StoryPageRenderer {
    /** Draws the whole page. */
    public static void render(
            ChronicleDrawRenderer draw,
            ChronicleRowDto row,
            long balance,
            float reveal,
            long ticks) {
        draw.text(ChronicleDrawRenderer.words("index"), PAGE_LEFT, 11, draw.wax());
        draw.centred(Component.literal(row.name()), PAGE_MIDDLE + 8, 11, draw.ink());
        draw.right(Component.literal("<  >"), PAGE_RIGHT, 11, draw.ink());
        draw.rule(24);
        draw.scene(row, PAGE_LEFT, 40, reveal, ticks);
        draw.text(
                row.tier() > 0
                        ? ChronicleDrawRenderer.words(
                                "tier_held", ChronicleViewCalculator.roman(row.tier()), row.owned())
                        : ChronicleDrawRenderer.words("held", row.owned()),
                PAGE_LEFT,
                30,
                draw.muted());
        if (row.capMinutes() > 0) {
            draw.right(
                    ChronicleDrawRenderer.words(
                            "holds", ChronicleDrawRenderer.waitText(row.capMinutes())),
                    PAGE_RIGHT,
                    30,
                    draw.muted());
        }
        draw.rule(96);
        figures(draw, row);
        if (row.capacity() > 0 || row.stored() > 0) store(draw, row);
        draw.rule(182);
        buyRow(draw, row, balance);
    }

    /** What the owned ones yield, what the next one is worth and the next tier. */
    private static void figures(ChronicleDrawRenderer draw, ChronicleRowDto row) {
        draw.text(ChronicleDrawRenderer.words("yields_now"), PAGE_LEFT, 103, draw.muted());
        draw.right(
                ChronicleDrawRenderer.words("rate", CoinLabelsFormatter.component(row.income())),
                PAGE_RIGHT,
                103,
                draw.ink());
        if (row.bulkCount() > 0) {
            line(draw, 115, "payback", ChronicleViewCalculator.minutesFor(row.cost(), row.gain()));
        }
        if (row.nextAt() == 0) return;
        draw.text(
                ChronicleDrawRenderer.words(
                        "next_tier", ChronicleViewCalculator.roman(row.tier() + 1), row.nextAt()),
                PAGE_LEFT,
                127,
                draw.wax());
        draw.right(
                ChronicleDrawRenderer.words("progress", row.owned(), row.nextAt()),
                PAGE_RIGHT,
                127,
                draw.muted());
        draw.bar(137, row.owned(), row.nextAt());
    }

    /** A named wait, left out when it never ends. */
    private static void line(ChronicleDrawRenderer draw, int y, String key, OptionalLong minutes) {
        if (minutes.isEmpty()) return;
        draw.text(ChronicleDrawRenderer.words(key), PAGE_LEFT, y, draw.muted());
        draw.right(ChronicleDrawRenderer.waitText(minutes.getAsLong()), PAGE_RIGHT, y, draw.ink());
    }

    /** What waits here, how full that is and the button that collects it. */
    private static void store(ChronicleDrawRenderer draw, ChronicleRowDto row) {
        boolean full = ChronicleViewCalculator.full(row.stored(), row.capacity());
        draw.text(
                ChronicleDrawRenderer.words("waiting"),
                PAGE_LEFT,
                146,
                full ? draw.wax() : draw.muted());
        draw.right(
                CoinLabelsFormatter.component(row.stored()),
                PAGE_RIGHT,
                146,
                full ? draw.wax() : draw.ink());
        draw.bar(156, row.stored(), row.capacity());
        draw.button(ChronicleDrawRenderer.words("collect"), PAGE_LEFT, 163, 68, row.stored() > 0);
        if (full) {
            draw.right(ChronicleDrawRenderer.words("full_now"), PAGE_RIGHT, 168, draw.wax());
            return;
        }
        OptionalLong left =
                ChronicleViewCalculator.minutesFor(row.capacity() - row.stored(), row.income());
        if (row.capacity() > 0 && left.isPresent()) {
            draw.right(
                    ChronicleDrawRenderer.words(
                            "full_in", ChronicleDrawRenderer.waitText(left.getAsLong())),
                    PAGE_RIGHT,
                    168,
                    draw.muted());
        }
    }

    /** Lists what the next tier changes while the mouse is over its line. */
    public static void hover(
            ChronicleDrawRenderer draw, ChronicleRowDto row, int mouseX, int mouseY) {
        if (row.nextAt() == 0 || !draw.over(mouseX, mouseY, 125, 143)) return;
        List<Component> lines = new ArrayList<>();
        lines.add(
                ChronicleDrawRenderer.words("tier", ChronicleViewCalculator.roman(row.tier() + 1)));
        if (row.nextPercent() > 0) {
            lines.add(ChronicleDrawRenderer.words("tier_yield", row.nextPercent()));
        }
        if (row.nextCapMinutes() != row.capMinutes()) {
            lines.add(
                    ChronicleDrawRenderer.words(
                            "tier_holds",
                            ChronicleDrawRenderer.waitText(row.nextCapMinutes()),
                            ChronicleDrawRenderer.waitText(row.capMinutes())));
        }
        if (row.nextPace() != 0) {
            lines.add(ChronicleDrawRenderer.words(row.nextPace() < 0 ? "slower" : "faster"));
        }
        draw.tooltip(lines, mouseX, mouseY);
    }

    /**
     * The Buy button, for as many as the held keys ask, and the mark that explains them; or that no
     * more can be owned.
     */
    private static void buyRow(ChronicleDrawRenderer draw, ChronicleRowDto row, long balance) {
        if (row.bulkCount() == 0) {
            draw.centred(ChronicleDrawRenderer.words("max"), PAGE_MIDDLE, BUY_Y + 5, draw.wax());
            return;
        }
        Enums.BuyAmount amount =
                BuyAmountCalculator.of(Screen.hasShiftDown(), Screen.hasControlDown());
        int count =
                switch (amount) {
                    case ONE -> 1;
                    case BULK -> row.bulkCount();
                    case ALL -> row.allCount();
                };
        long price =
                switch (amount) {
                    case ONE -> row.cost();
                    case BULK -> row.tenCost();
                    case ALL -> row.allCount() == 0 ? row.cost() : row.allCost();
                };
        Component label =
                // with nothing to buy all of, the button stays a plain greyed Buy
                count <= 1
                        ? ChronicleDrawRenderer.words("buy")
                        : ChronicleDrawRenderer.words("buy_many", count);
        draw.buy(
                label,
                CoinLabelsFormatter.component(price),
                PAGE_LEFT,
                BUY_Y,
                BUY_WIDTH,
                affordable(row, amount, balance));
        draw.text(Component.literal("?"), HELP_X, BUY_Y + 5, draw.muted());
    }

    /** Says what each way of pressing Buy does, while the mouse is over the question mark. */
    public static void help(
            ChronicleDrawRenderer draw, ChronicleRowDto row, int mouseX, int mouseY) {
        if (row.bulkCount() == 0
                || draw.pointed(mouseX, mouseY)
                        .filter(at -> at.x() >= HELP_X - 2 && at.y() >= BUY_Y)
                        .filter(at -> at.x() < PAGE_RIGHT && at.y() < BUY_Y + 17)
                        .isEmpty()) {
            return;
        }
        draw.tooltip(
                List.of(
                        ChronicleDrawRenderer.words("help_title"),
                        ChronicleDrawRenderer.words("help_one"),
                        ChronicleDrawRenderer.words("help_bulk", row.bulkCount()),
                        ChronicleDrawRenderer.words("help_all")),
                mouseX,
                mouseY);
    }

    /** Whether the balance covers that amount. */
    public static boolean affordable(ChronicleRowDto row, Enums.BuyAmount amount, long balance) {
        if (row.bulkCount() == 0) return false;
        return switch (amount) {
            case ONE -> balance >= row.cost();
            case BULK -> balance >= row.tenCost();
            case ALL -> row.allCount() > 0;
        };
    }
}
