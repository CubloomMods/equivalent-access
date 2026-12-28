package com.equivalentaccess.features.estate.client.widgets;

import static com.equivalentaccess.core.constants.Constants.Income.PAGE_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_RIGHT;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.estate.client.formatters.SpokenFormatter;
import com.equivalentaccess.features.estate.client.renderers.HoldingPageRenderer;
import com.equivalentaccess.features.estate.client.renderers.IndexPageRenderer;
import com.equivalentaccess.features.estate.client.screens.EstateScreen;
import com.equivalentaccess.features.estate.domain.calculators.EstateViewCalculator;
import com.equivalentaccess.features.estate.game.dtos.EstateRowDto;
import com.equivalentaccess.features.estate.game.payloads.EstateStatePayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;

/**
 * The buttons of the Estate: one set for both pages, so that the keyboard keeps its place while the
 * page changes under it.
 */
public final class EstateButtonsWidget {
    /** One for each line of the index. */
    private final List<HitButtonWidget> lines = new ArrayList<>();

    /** Collects from every holding. */
    private final HitButtonWidget collectAll;

    /** Returns to the index. */
    private final HitButtonWidget back;

    /** Turns to the holding before. */
    private final HitButtonWidget previous;

    /** Turns to the holding after. */
    private final HitButtonWidget next;

    /** Collects from the open holding. */
    private final HitButtonWidget collect;

    /** One for each amount to buy. */
    private final List<HitButtonWidget> seals = new ArrayList<>();

    /** Adds them to the window, in the order Tab visits them; presses go to {@code panel}. */
    public EstateButtonsWidget(CodexHostScreen host, EstateScreen panel) {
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
        collect = add(host, PAGE_LEFT, 136, 68, 17, panel::collectOpen);
        for (Enums.BuyAmount amount : Enums.BuyAmount.values()) {
            seals.add(
                    add(
                            host,
                            PAGE_LEFT,
                            HoldingPageRenderer.sealY(amount) - 3,
                            PAGE_RIGHT - PAGE_LEFT,
                            15,
                            () -> panel.buy(amount)));
        }
    }

    /** One button at a place inside the window. */
    private static HitButtonWidget add(
            CodexHostScreen host, int x, int y, int width, int height, Runnable action) {
        return host.add(
                new HitButtonWidget(host.left() + x, host.top() + y, width, height, action));
    }

    /** Shows the buttons of the index, from the holding in its first line. */
    public void index(EstateStatePayload state, int first, long balance) {
        List<EstateRowDto> rows = state.rows();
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
                SpokenFormatter.words("collect_all", SpokenFormatter.coins(state.waiting())));
        Stream.concat(Stream.of(back, previous, next, collect), seals.stream())
                .forEach(b -> b.offer(false, Component.empty()));
    }

    /** Shows the buttons of a holding's page. */
    public void holding(EstateRowDto row, long balance) {
        lines.forEach(b -> b.offer(false, Component.empty()));
        collectAll.offer(false, Component.empty());
        back.offer(
                true,
                SpokenFormatter.words(
                        "back", row.name(), row.owned(), SpokenFormatter.coins(row.income())));
        previous.offer(true, SpokenFormatter.words("previous"));
        next.offer(true, SpokenFormatter.words("next"));
        collect.offer(
                row.capacity() > 0 || row.stored() > 0,
                SpokenFormatter.words("collect", SpokenFormatter.coins(row.stored())));
        for (Enums.BuyAmount amount : Enums.BuyAmount.values()) {
            seals.get(sealIndex(amount))
                    .offer(row.bulkCount() > 0, spokenSeal(row, amount, balance));
        }
    }

    /** Hides every button, while there is nothing to show. */
    public void none() {
        all().forEach(b -> b.offer(false, Component.empty()));
    }

    /** Which button of the seals is for an amount. */
    private static int sealIndex(Enums.BuyAmount amount) {
        return switch (amount) {
            case ONE -> 0;
            case BULK -> 1;
            case ALL -> 2;
        };
    }

    /** A holding's line as the narrator reads it. */
    private static Component spokenLine(EstateRowDto row, long balance) {
        if (row.owned() > 0) {
            String key =
                    EstateViewCalculator.full(row.stored(), row.capacity()) ? "full_line" : "line";
            return SpokenFormatter.words(key, row.name(), row.owned());
        }
        return balance >= row.cost()
                ? SpokenFormatter.words("unowned", row.name(), SpokenFormatter.coins(row.cost()))
                : SpokenFormatter.words(
                        "too_dear", row.name(), SpokenFormatter.coins(row.cost() - balance));
    }

    /** A seal as the narrator reads it. */
    private static Component spokenSeal(EstateRowDto row, Enums.BuyAmount amount, long balance) {
        Component spoken =
                switch (amount) {
                    case ONE -> SpokenFormatter.words("one", SpokenFormatter.coins(row.cost()));
                    case BULK ->
                            SpokenFormatter.words(
                                    "bulk", row.bulkCount(), SpokenFormatter.coins(row.tenCost()));
                    case ALL ->
                            SpokenFormatter.words(
                                    "all", row.allCount(), SpokenFormatter.coins(row.allCost()));
                };
        return HoldingPageRenderer.affordable(row, amount, balance)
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
        return Stream.of(
                        lines.stream(),
                        Stream.of(collectAll, back, previous, next, collect),
                        seals.stream())
                .flatMap(s -> s);
    }
}
