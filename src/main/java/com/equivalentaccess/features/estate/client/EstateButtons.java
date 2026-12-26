package com.equivalentaccess.features.estate.client;

import static com.equivalentaccess.core.constants.Constants.Income.PAGE_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_RIGHT;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.estate.domain.EstateView;
import com.equivalentaccess.features.estate.integration.EstateRow;
import com.equivalentaccess.features.estate.integration.EstateStatePayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;

/**
 * The buttons of the Estate: one set for both pages, so that the keyboard keeps its place while the
 * page changes under it.
 */
final class EstateButtons {
    /** One for each line of the index. */
    private final List<HitButton> lines = new ArrayList<>();

    /** Collects from every holding. */
    private final HitButton collectAll;

    /** Returns to the index. */
    private final HitButton back;

    /** Turns to the holding before. */
    private final HitButton previous;

    /** Turns to the holding after. */
    private final HitButton next;

    /** Collects from the open holding. */
    private final HitButton collect;

    /** One for each amount to buy. */
    private final List<HitButton> seals = new ArrayList<>();

    /** Adds them to the window, in the order Tab visits them; presses go to {@code panel}. */
    EstateButtons(CodexHostScreen host, EstatePanel panel) {
        for (int i = 0; i < Constants.Income.ROWS_PER_PAGE; i++) {
            int line = i;
            lines.add(
                    add(
                            host,
                            PAGE_LEFT,
                            Constants.Income.FIRST_ROW_Y + i * Constants.Income.ROW_HEIGHT - 2,
                            PAGE_RIGHT - PAGE_LEFT,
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
                            HoldingPage.sealY(amount) - 3,
                            PAGE_RIGHT - PAGE_LEFT,
                            15,
                            () -> panel.buy(amount)));
        }
    }

    /** One button at a place inside the window. */
    private static HitButton add(
            CodexHostScreen host, int x, int y, int width, int height, Runnable action) {
        return host.add(new HitButton(host.left() + x, host.top() + y, width, height, action));
    }

    /** Shows the buttons of the index, from the holding in its first line. */
    void index(EstateStatePayload state, int first, long balance) {
        List<EstateRow> rows = state.rows();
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
                IndexPage.collects(state),
                Spoken.words("collect_all", Spoken.coins(state.waiting())));
        Stream.concat(Stream.of(back, previous, next, collect), seals.stream())
                .forEach(b -> b.offer(false, Component.empty()));
    }

    /** Shows the buttons of a holding's page. */
    void holding(EstateRow row, long balance, int bulk) {
        lines.forEach(b -> b.offer(false, Component.empty()));
        collectAll.offer(false, Component.empty());
        back.offer(true, Spoken.words("back", row.name(), row.owned(), Spoken.coins(row.income())));
        previous.offer(true, Spoken.words("previous"));
        next.offer(true, Spoken.words("next"));
        collect.offer(
                row.capacity() > 0 || row.stored() > 0,
                Spoken.words("collect", Spoken.coins(row.stored())));
        for (Enums.BuyAmount amount : Enums.BuyAmount.values()) {
            seals.get(sealIndex(amount)).offer(true, spokenSeal(row, amount, balance, bulk));
        }
    }

    /** Hides every button, while there is nothing to show. */
    void none() {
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
    private static Component spokenLine(EstateRow row, long balance) {
        if (row.owned() > 0) {
            String key = EstateView.full(row.stored(), row.capacity()) ? "full_line" : "line";
            return Spoken.words(key, row.name(), row.owned());
        }
        return balance >= row.cost()
                ? Spoken.words("unowned", row.name(), Spoken.coins(row.cost()))
                : Spoken.words("too_dear", row.name(), Spoken.coins(row.cost() - balance));
    }

    /** A seal as the narrator reads it. */
    private static Component spokenSeal(
            EstateRow row, Enums.BuyAmount amount, long balance, int bulk) {
        Component spoken =
                switch (amount) {
                    case ONE -> Spoken.words("one", Spoken.coins(row.cost()));
                    case BULK -> Spoken.words("bulk", bulk, Spoken.coins(row.tenCost()));
                    case ALL -> Spoken.words("all", row.allCount(), Spoken.coins(row.allCost()));
                };
        return HoldingPage.affordable(row, amount, balance)
                ? spoken
                : Spoken.words("cannot", spoken);
    }

    /** The button of a line of the index. */
    HitButton line(int index) {
        return lines.get(index);
    }

    /** The button that returns to the index. */
    HitButton back() {
        return back;
    }

    /** The button that has the keyboard, if one of these does. */
    Optional<HitButton> focused() {
        return all().filter(b -> b.visible && b.isFocused()).findFirst();
    }

    /** Every button. */
    private Stream<HitButton> all() {
        return Stream.of(
                        lines.stream(),
                        Stream.of(collectAll, back, previous, next, collect),
                        seals.stream())
                .flatMap(s -> s);
    }
}
