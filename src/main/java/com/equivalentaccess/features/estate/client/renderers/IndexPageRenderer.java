package com.equivalentaccess.features.estate.client.renderers;

import static com.equivalentaccess.core.constants.Constants.Income.CARD_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.CARD_WIDTH;
import static com.equivalentaccess.core.constants.Constants.Income.NAME_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_RIGHT;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.estate.domain.calculators.EstateViewCalculator;
import com.equivalentaccess.features.estate.domain.entities.ShareEntity;
import com.equivalentaccess.features.estate.game.dtos.EstateRowDto;
import com.equivalentaccess.features.estate.game.payloads.EstateStatePayload;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;

/** The contents of the Estate: every holding, and what waits in them all. */
public final class IndexPageRenderer {
    /** The first holding shown. */
    private int first;

    /** The holding in the first line. */
    public int first() {
        return first;
    }

    /** Draws the income, the holdings and the button that collects everything. */
    public void render(EstateDrawRenderer draw, EstateStatePayload state, long balance) {
        draw.text(EstateDrawRenderer.words("title"), PAGE_LEFT, 11, draw.ink());
        draw.balance(balance, PAGE_RIGHT, 11);
        draw.rule(22);
        draw.text(
                EstateDrawRenderer.words(
                        "rate", CoinLabelsFormatter.component(state.ratePerMinute())),
                PAGE_LEFT,
                26,
                draw.muted());
        List<EstateRowDto> rows = state.rows();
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
        draw.text(EstateDrawRenderer.words("waiting_for_you"), PAGE_LEFT, 169, draw.muted());
        draw.right(CoinLabelsFormatter.component(state.waiting()), PAGE_RIGHT, 169, draw.ink());
        draw.button(EstateDrawRenderer.words("collect_all"), 30, 182, 120, state.waiting() > 0);
    }

    /** One holding's card: what it is, how many are held and how full its store is. */
    private static void row(EstateDrawRenderer draw, EstateRowDto row, int y) {
        boolean owned = row.owned() > 0;
        draw.card(CARD_LEFT, y, CARD_WIDTH, Constants.Income.ROW_HEIGHT - 2, !owned);
        draw.slot(PAGE_LEFT - 1, y + 2, 19);
        draw.icon(row.icon(), PAGE_LEFT, y + 3, 1, owned);
        Component value = CoinLabelsFormatter.component(owned ? row.income() : row.cost());
        draw.right(value, PAGE_RIGHT, owned ? y + 3 : y + 8, owned ? draw.ink() : draw.muted());
        int room = PAGE_RIGHT - NAME_LEFT - draw.width(value) - 4;
        draw.text(
                Component.literal(draw.cut(row.name(), room)),
                NAME_LEFT,
                y + 3,
                owned ? draw.ink() : draw.muted());
        if (!owned) {
            draw.text(EstateDrawRenderer.words("buy_first"), NAME_LEFT, y + 13, draw.muted());
            return;
        }
        draw.count(row.owned(), PAGE_LEFT + 17, y + 13);
        if (row.capacity() > 0) {
            draw.store(NAME_LEFT, y + 13, PAGE_RIGHT - NAME_LEFT, row.stored(), row.capacity());
        }
    }

    /** A mark beside the rows when there are more than fit. */
    private void scrollbar(EstateDrawRenderer draw, int rows) {
        int hidden = rows - Constants.Income.ROWS_PER_PAGE;
        if (hidden <= 0) return;
        int height = Constants.Income.ROWS_PER_PAGE * Constants.Income.ROW_HEIGHT;
        int thumb = Math.max(8, height * Constants.Income.ROWS_PER_PAGE / rows);
        int y = Constants.Income.FIRST_ROW_Y + (height - thumb) * first / hidden;
        draw.fill(CARD_LEFT + CARD_WIDTH + 1, y, 1, thumb, draw.muted());
    }

    /** Whether anything in this estate is collected rather than paid straight out. */
    public static boolean collects(EstateStatePayload state) {
        return state.waiting() > 0 || state.rows().stream().anyMatch(r -> r.capacity() > 0);
    }

    /** Moves the list, staying within it. */
    public void scroll(int by, int rows) {
        first = Math.max(0, Math.min(first + by, rows - Constants.Income.ROWS_PER_PAGE));
    }

    /** Whether a click is on the button that collects everything. */
    static boolean onCollectAll(double x, double y) {
        return x >= 30 && x < 150 && y >= 182 && y < 199;
    }

    /** The holding whose line is at this point. */
    Optional<EstateRowDto> rowAt(double x, double y, List<EstateRowDto> rows) {
        if (x < CARD_LEFT || x >= CARD_LEFT + CARD_WIDTH || y < Constants.Income.FIRST_ROW_Y)
            return Optional.empty();
        int line = (int) (y - Constants.Income.FIRST_ROW_Y) / Constants.Income.ROW_HEIGHT;
        if (line >= Constants.Income.ROWS_PER_PAGE || first + line >= rows.size()) {
            return Optional.empty();
        }
        return Optional.of(rows.get(first + line));
    }

    /** Tells what an unowned holding under the mouse would yield, and what buying it takes. */
    public void hover(
            EstateDrawRenderer draw,
            List<EstateRowDto> rows,
            long balance,
            int listed,
            int mouseX,
            int mouseY) {
        if (totals(draw, rows, listed, mouseX, mouseY)) return;
        Optional<EstateRowDto> row =
                draw.pointed(mouseX, mouseY)
                        .flatMap(at -> rowAt(at.x(), at.y(), rows))
                        .filter(r -> r.owned() == 0);
        if (row.isEmpty()) return;
        EstateRowDto holding = row.get();
        draw.tooltip(
                List.of(
                        Component.literal(holding.name()),
                        EstateDrawRenderer.words(
                                "yields", CoinLabelsFormatter.component(holding.gain())),
                        balance >= holding.cost()
                                ? EstateDrawRenderer.words(
                                        "click_buy", CoinLabelsFormatter.component(holding.cost()))
                                : EstateDrawRenderer.words(
                                        "need",
                                        CoinLabelsFormatter.component(holding.cost() - balance))),
                mouseX,
                mouseY);
    }

    /** Lists what each holding adds while the mouse is over the button that collects them all. */
    private static boolean totals(
            EstateDrawRenderer draw, List<EstateRowDto> rows, int listed, int mouseX, int mouseY) {
        boolean over =
                draw.pointed(mouseX, mouseY).filter(p -> onCollectAll(p.x(), p.y())).isPresent();
        if (!over) return false;
        List<Component> lines =
                EstateViewCalculator.shares(
                                rows.stream()
                                        .map(r -> new ShareEntity(r.name(), r.stored()))
                                        .toList(),
                                listed)
                        .stream()
                        .map(IndexPageRenderer::line)
                        .toList();
        if (!lines.isEmpty()) draw.tooltip(lines, mouseX, mouseY);
        return true;
    }

    /** One line of that list. */
    private static Component line(ShareEntity share) {
        Component coins = CoinLabelsFormatter.component(share.amount());
        return share.name().isEmpty()
                ? EstateDrawRenderer.words("others", coins)
                : EstateDrawRenderer.words("share", share.name(), coins);
    }
}
