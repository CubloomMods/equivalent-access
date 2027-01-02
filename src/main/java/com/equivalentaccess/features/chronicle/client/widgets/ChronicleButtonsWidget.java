package com.equivalentaccess.features.chronicle.client.widgets;

import static com.equivalentaccess.core.constants.Constants.Income.PAGE_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_RIGHT;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.chronicle.client.calculators.BuyAmountCalculator;
import com.equivalentaccess.features.chronicle.client.formatters.SpokenFormatter;
import com.equivalentaccess.features.chronicle.client.renderers.IndexPageRenderer;
import com.equivalentaccess.features.chronicle.client.renderers.StoryPageRenderer;
import com.equivalentaccess.features.chronicle.client.screens.ChronicleScreen;
import com.equivalentaccess.features.chronicle.domain.calculators.ChronicleViewCalculator;
import com.equivalentaccess.features.chronicle.game.dtos.ChronicleRowDto;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleStatePayload;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The buttons of the Chronicle: one set for both pages, so that the keyboard keeps its place while
 * the page changes under it.
 */
public final class ChronicleButtonsWidget {
    /** One for each line of the index. */
    private final List<HitButtonWidget> lines = new ArrayList<>();

    /** Collects from every story. */
    private final HitButtonWidget collectAll;

    /** Returns to the index. */
    private final HitButtonWidget back;

    /** Turns to the story before. */
    private final HitButtonWidget previous;

    /** Turns to the story after. */
    private final HitButtonWidget next;

    /** Collects from the open story. */
    private final HitButtonWidget collect;

    /** Buys as many as the held keys ask. */
    private final HitButtonWidget buy;

    /** Adds them to the window, in the order Tab visits them; presses go to {@code panel}. */
    public ChronicleButtonsWidget(CodexHostScreen host, ChronicleScreen panel) {
        for (int i = 0; i < Constants.Income.ROWS_PER_PAGE; i++) {
            int line = i;
            lines.add(
                    add(
                            host,
                            Constants.Income.CARD_LEFT,
                            Constants.Income.FIRST_ROW_Y + i * Constants.Income.ROW_HEIGHT,
                            Constants.Income.CARD_WIDTH,
                            Constants.Income.ROW_HEIGHT,
                            () -> panel.line(line)));
        }
        collectAll = add(host, 30, 182, 120, 17, panel::collectAll);
        back = add(host, PAGE_LEFT - 1, 9, 42, 12, panel::back);
        int arrows = host.font().width("<  >");
        previous = add(host, PAGE_RIGHT - arrows - 2, 9, arrows / 2 + 2, 12, () -> panel.step(-1));
        next = add(host, PAGE_RIGHT - arrows / 2, 9, arrows / 2 + 2, 12, () -> panel.step(1));
        collect = add(host, PAGE_LEFT, 163, 68, 17, panel::collectOpen);
        buy =
                add(
                        host,
                        PAGE_LEFT,
                        Constants.Income.BUY_Y,
                        Constants.Income.BUY_WIDTH,
                        17,
                        panel::buyHeld);
    }

    /** One button at a place inside the window. */
    private static HitButtonWidget add(
            CodexHostScreen host, int x, int y, int width, int height, Runnable action) {
        return host.add(
                new HitButtonWidget(host.left() + x, host.top() + y, width, height, action));
    }

    /** Shows the buttons of the index, from the story in its first line. */
    public void index(ChronicleStatePayload state, int first, long balance) {
        List<ChronicleRowDto> rows = state.rows();
        for (int i = 0; i < lines.size(); i++) {
            int at = first + i;
            lines.get(i)
                    .offer(
                            at < rows.size(),
                            at < rows.size()
                                    ? spokenLine(rows.get(at), balance)
                                    : Component.empty());
        }
        collectAll.offer(
                IndexPageRenderer.collects(state),
                SpokenFormatter.words("collect_all", CoinLabelsFormatter.spoken(state.waiting())));
        Stream.of(back, previous, next, collect, buy)
                .forEach(b -> b.offer(false, Component.empty()));
    }

    /** Shows the buttons of a story's page. */
    public void story(ChronicleRowDto row, long balance) {
        lines.forEach(b -> b.offer(false, Component.empty()));
        collectAll.offer(false, Component.empty());
        back.offer(
                true,
                SpokenFormatter.words(
                        "back", row.name(), row.owned(), CoinLabelsFormatter.spoken(row.income())));
        previous.offer(true, SpokenFormatter.words("previous"));
        next.offer(true, SpokenFormatter.words("next"));
        collect.offer(
                row.capacity() > 0 || row.stored() > 0,
                SpokenFormatter.words("collect", CoinLabelsFormatter.spoken(row.stored())));
        // read out as what a press would buy with the keys now held
        Enums.BuyAmount held =
                BuyAmountCalculator.of(Screen.hasShiftDown(), Screen.hasControlDown());
        buy.offer(row.bulkCount() > 0, spokenSeal(row, held, balance));
    }

    /** Hides every button, while there is nothing to show. */
    public void none() {
        all().forEach(b -> b.offer(false, Component.empty()));
    }

    /** A story's line as the narrator reads it. */
    private static Component spokenLine(ChronicleRowDto row, long balance) {
        if (row.owned() > 0) {
            String key =
                    ChronicleViewCalculator.full(row.stored(), row.capacity())
                            ? "full_line"
                            : "line";
            return SpokenFormatter.words(key, row.name(), row.owned());
        }
        return balance >= row.cost()
                ? SpokenFormatter.words(
                        "unowned", row.name(), CoinLabelsFormatter.spoken(row.cost()))
                : SpokenFormatter.words(
                        "too_dear", row.name(), CoinLabelsFormatter.spoken(row.cost() - balance));
    }

    /** A purchase as the narrator reads it. */
    private static Component spokenSeal(ChronicleRowDto row, Enums.BuyAmount amount, long balance) {
        Component spoken =
                switch (amount) {
                    case ONE ->
                            SpokenFormatter.words("one", CoinLabelsFormatter.spoken(row.cost()));
                    case BULK ->
                            SpokenFormatter.words(
                                    "bulk",
                                    row.bulkCount(),
                                    CoinLabelsFormatter.spoken(row.tenCost()));
                    case ALL ->
                            SpokenFormatter.words(
                                    "all",
                                    row.allCount(),
                                    CoinLabelsFormatter.spoken(row.allCost()));
                };
        return StoryPageRenderer.affordable(row, amount, balance)
                ? spoken
                : SpokenFormatter.words("cannot", spoken);
    }

    /** The button of a line of the index. */
    public HitButtonWidget line(int index) {
        return lines.get(index);
    }

    /** The button that returns to the index. */
    public HitButtonWidget back() {
        return back;
    }

    /** The button that has the keyboard, if one of these does. */
    public Optional<HitButtonWidget> focused() {
        return all().filter(b -> b.visible && b.isFocused()).findFirst();
    }

    /** Every button. */
    private Stream<HitButtonWidget> all() {
        return Stream.concat(
                lines.stream(), Stream.of(collectAll, back, previous, next, collect, buy));
    }
}
