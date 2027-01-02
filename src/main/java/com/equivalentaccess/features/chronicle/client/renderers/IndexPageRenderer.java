package com.equivalentaccess.features.chronicle.client.renderers;

import static com.equivalentaccess.core.constants.Constants.Income.CARD_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.CARD_WIDTH;
import static com.equivalentaccess.core.constants.Constants.Income.NAME_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_RIGHT;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.domain.calculators.ChronicleViewCalculator;
import com.equivalentaccess.features.chronicle.domain.entities.ShareEntity;
import com.equivalentaccess.features.chronicle.game.dtos.ChronicleRowDto;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleStatePayload;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;

/** The contents of the Chronicle: every story, and what waits in them all. */
public final class IndexPageRenderer {
    /** The first story shown. */
    private int first;

    /** The story in the first line. */
    public int first() {
        return first;
    }

    /** Draws the income, the stories and the button that collects everything. */
    public void render(ChronicleDrawRenderer draw, ChronicleStatePayload state, long balance) {
        draw.text(ChronicleDrawRenderer.words("title"), PAGE_LEFT, 11, draw.ink());
        draw.balance(balance, PAGE_RIGHT, 11);
        draw.rule(22);
        draw.text(
                ChronicleDrawRenderer.words(
                        "rate", CoinLabelsFormatter.component(state.ratePerMinute())),
                PAGE_LEFT,
                26,
                draw.muted());
        List<ChronicleRowDto> rows = state.rows();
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
        draw.text(ChronicleDrawRenderer.words("waiting_for_you"), PAGE_LEFT, 169, draw.muted());
        draw.right(CoinLabelsFormatter.component(state.waiting()), PAGE_RIGHT, 169, draw.ink());
        draw.button(ChronicleDrawRenderer.words("collect_all"), 30, 182, 120, state.waiting() > 0);
    }

    /** One story's card: what it is, how many are held and how full its store is. */
    private static void row(ChronicleDrawRenderer draw, ChronicleRowDto row, int y) {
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
            draw.text(ChronicleDrawRenderer.words("buy_first"), NAME_LEFT, y + 13, draw.muted());
            return;
        }
        draw.count(row.owned(), PAGE_LEFT + 17, y + 13);
        if (row.capacity() > 0) {
            draw.store(NAME_LEFT, y + 13, PAGE_RIGHT - NAME_LEFT, row.stored(), row.capacity());
        }
    }

    /** A mark beside the rows when there are more than fit. */
    private void scrollbar(ChronicleDrawRenderer draw, int rows) {
        int hidden = rows - Constants.Income.ROWS_PER_PAGE;
        if (hidden <= 0) return;
        int height = Constants.Income.ROWS_PER_PAGE * Constants.Income.ROW_HEIGHT;
        int thumb = Math.max(8, height * Constants.Income.ROWS_PER_PAGE / rows);
        int y = Constants.Income.FIRST_ROW_Y + (height - thumb) * first / hidden;
        draw.fill(CARD_LEFT + CARD_WIDTH + 1, y, 1, thumb, draw.muted());
    }

    /** Whether anything in this chronicle is collected rather than paid straight out. */
    public static boolean collects(ChronicleStatePayload state) {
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

    /** The story whose line is at this point. */
    Optional<ChronicleRowDto> rowAt(double x, double y, List<ChronicleRowDto> rows) {
        if (x < CARD_LEFT || x >= CARD_LEFT + CARD_WIDTH || y < Constants.Income.FIRST_ROW_Y)
            return Optional.empty();
        int line = (int) (y - Constants.Income.FIRST_ROW_Y) / Constants.Income.ROW_HEIGHT;
        if (line >= Constants.Income.ROWS_PER_PAGE || first + line >= rows.size()) {
            return Optional.empty();
        }
        return Optional.of(rows.get(first + line));
    }

    /** Tells what an unowned story under the mouse would yield, and what buying it takes. */
    public void hover(
            ChronicleDrawRenderer draw,
            List<ChronicleRowDto> rows,
            long balance,
            int listed,
            int mouseX,
            int mouseY) {
        if (totals(draw, rows, listed, mouseX, mouseY)) return;
        Optional<ChronicleRowDto> row =
                draw.pointed(mouseX, mouseY)
                        .flatMap(at -> rowAt(at.x(), at.y(), rows))
                        .filter(r -> r.owned() == 0);
        if (row.isEmpty()) return;
        ChronicleRowDto story = row.get();
        draw.tooltip(
                List.of(
                        Component.literal(story.name()),
                        ChronicleDrawRenderer.words(
                                "yields", CoinLabelsFormatter.component(story.gain())),
                        balance >= story.cost()
                                ? ChronicleDrawRenderer.words(
                                        "click_buy", CoinLabelsFormatter.component(story.cost()))
                                : ChronicleDrawRenderer.words(
                                        "need",
                                        CoinLabelsFormatter.component(story.cost() - balance))),
                mouseX,
                mouseY);
    }

    /** Lists what each story adds while the mouse is over the button that collects them all. */
    private static boolean totals(
            ChronicleDrawRenderer draw,
            List<ChronicleRowDto> rows,
            int listed,
            int mouseX,
            int mouseY) {
        boolean over =
                draw.pointed(mouseX, mouseY).filter(p -> onCollectAll(p.x(), p.y())).isPresent();
        if (!over) return false;
        List<Component> lines =
                ChronicleViewCalculator.shares(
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
                ? ChronicleDrawRenderer.words("others", coins)
                : ChronicleDrawRenderer.words("share", share.name(), coins);
    }
}
