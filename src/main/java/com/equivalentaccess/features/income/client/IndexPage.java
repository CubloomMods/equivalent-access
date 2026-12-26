package com.equivalentaccess.features.income.client;

import static com.equivalentaccess.core.constants.Constants.Income.PAGE_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_RIGHT;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.income.domain.EstateView;
import com.equivalentaccess.features.income.domain.Share;
import com.equivalentaccess.features.income.integration.EstateRow;
import com.equivalentaccess.features.income.integration.EstateStatePayload;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;

/** The contents of the Estate: every holding, and what waits in them all. */
final class IndexPage {
    /** The first holding shown. */
    private int first;

    /** The holding in the first line. */
    int first() {
        return first;
    }

    /** Draws the income, the holdings and the button that collects everything. */
    void render(EstateDraw draw, EstateStatePayload state, long balance) {
        draw.text(EstateDraw.words("title"), PAGE_LEFT, 11, draw.ink());
        draw.right(EstateDraw.coins(balance), PAGE_RIGHT, 11, draw.ink());
        draw.rule(22);
        draw.text(
                EstateDraw.words("rate", EstateDraw.coins(state.ratePerMinute())),
                PAGE_LEFT,
                27,
                draw.muted());
        List<EstateRow> rows = state.rows();
        scroll(0, rows.size());
        for (int i = 0; i < Constants.Income.ROWS_PER_PAGE && first + i < rows.size(); i++) {
            row(
                    draw,
                    rows.get(first + i),
                    Constants.Income.FIRST_ROW_Y + i * Constants.Income.ROW_HEIGHT);
        }
        scrollbar(draw, rows.size());
        draw.rule(162);
        if (!collects(state)) return;
        draw.text(EstateDraw.words("waiting_for_you"), PAGE_LEFT, 169, draw.muted());
        draw.right(EstateDraw.coins(state.waiting()), PAGE_RIGHT, 169, draw.ink());
        draw.button(EstateDraw.words("collect_all"), 30, 182, 120, state.waiting() > 0);
    }

    /** One holding's line. */
    private static void row(EstateDraw draw, EstateRow row, int y) {
        boolean owned = row.owned() > 0;
        draw.icon(row.icon(), PAGE_LEFT, y, 1, owned);
        Component count =
                owned ? Component.literal("x" + row.owned()) : EstateDraw.coins(row.cost());
        boolean full = EstateView.full(row.stored(), row.capacity());
        draw.right(count, PAGE_RIGHT, y + 4, owned ? draw.ink() : draw.faint());
        if (full) draw.right(EstateDraw.words("full"), PAGE_RIGHT - 34, y + 4, draw.wax());
        int room = PAGE_RIGHT - (PAGE_LEFT + 20) - draw.width(count) - (full ? 34 : 4);
        draw.text(
                Component.literal(draw.cut(row.name(), room)),
                PAGE_LEFT + 20,
                y + 4,
                owned ? draw.ink() : draw.faint());
    }

    /** A mark beside the rows when there are more than fit. */
    private void scrollbar(EstateDraw draw, int rows) {
        int hidden = rows - Constants.Income.ROWS_PER_PAGE;
        if (hidden <= 0) return;
        int height = Constants.Income.ROWS_PER_PAGE * Constants.Income.ROW_HEIGHT;
        int thumb = Math.max(8, height * Constants.Income.ROWS_PER_PAGE / rows);
        int y = Constants.Income.FIRST_ROW_Y + (height - thumb) * first / hidden;
        draw.fill(PAGE_RIGHT + 2, y, 2, thumb, draw.muted());
    }

    /** Whether anything in this estate is collected rather than paid straight out. */
    static boolean collects(EstateStatePayload state) {
        return state.waiting() > 0 || state.rows().stream().anyMatch(r -> r.capacity() > 0);
    }

    /** Moves the list, staying within it. */
    void scroll(int by, int rows) {
        first = Math.max(0, Math.min(first + by, rows - Constants.Income.ROWS_PER_PAGE));
    }

    /** Whether a click is on the button that collects everything. */
    static boolean onCollectAll(double x, double y) {
        return x >= 30 && x < 150 && y >= 182 && y < 199;
    }

    /** The holding whose line is at this point. */
    Optional<EstateRow> rowAt(double x, double y, List<EstateRow> rows) {
        if (x < PAGE_LEFT || x >= PAGE_RIGHT || y < Constants.Income.FIRST_ROW_Y)
            return Optional.empty();
        int line = (int) (y - Constants.Income.FIRST_ROW_Y) / Constants.Income.ROW_HEIGHT;
        if (line >= Constants.Income.ROWS_PER_PAGE || first + line >= rows.size()) {
            return Optional.empty();
        }
        return Optional.of(rows.get(first + line));
    }

    /** Tells what an unowned holding under the mouse would yield, and what buying it takes. */
    void hover(
            EstateDraw draw,
            List<EstateRow> rows,
            long balance,
            int listed,
            int mouseX,
            int mouseY) {
        if (totals(draw, rows, listed, mouseX, mouseY)) return;
        Optional<EstateRow> row =
                draw.pointed(mouseX, mouseY)
                        .flatMap(at -> rowAt(at.x(), at.y(), rows))
                        .filter(r -> r.owned() == 0);
        if (row.isEmpty()) return;
        EstateRow holding = row.get();
        draw.tooltip(
                List.of(
                        Component.literal(holding.name()),
                        EstateDraw.words("yields", EstateDraw.coins(holding.gain())),
                        balance >= holding.cost()
                                ? EstateDraw.words("click_buy", EstateDraw.coins(holding.cost()))
                                : EstateDraw.words(
                                        "need", EstateDraw.coins(holding.cost() - balance))),
                mouseX,
                mouseY);
    }

    /** Lists what each holding adds while the mouse is over the button that collects them all. */
    private static boolean totals(
            EstateDraw draw, List<EstateRow> rows, int listed, int mouseX, int mouseY) {
        boolean over =
                draw.pointed(mouseX, mouseY).filter(p -> onCollectAll(p.x(), p.y())).isPresent();
        if (!over) return false;
        List<Component> lines =
                EstateView.shares(
                                rows.stream().map(r -> new Share(r.name(), r.stored())).toList(),
                                listed)
                        .stream()
                        .map(IndexPage::line)
                        .toList();
        if (!lines.isEmpty()) draw.tooltip(lines, mouseX, mouseY);
        return true;
    }

    /** One line of that list. */
    private static Component line(Share share) {
        Component coins = EstateDraw.coins(share.copper());
        return share.name().isEmpty()
                ? EstateDraw.words("others", coins)
                : EstateDraw.words("share", share.name(), coins);
    }
}
