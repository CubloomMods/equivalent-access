package com.equivalentaccess.features.bestiary.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.client.formatters.CreatureNameFormatter;
import com.equivalentaccess.features.bestiary.client.renderers.HeadIconRenderer;
import com.equivalentaccess.features.bestiary.client.renderers.JournalTextRenderer;
import com.equivalentaccess.features.bestiary.client.states.JournalBookState;
import com.equivalentaccess.features.bestiary.domain.calculators.JournalViewCalculator;
import com.equivalentaccess.features.bestiary.domain.calculators.RowBarCalculator;
import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.features.bestiary.domain.entities.RowBarEntity;
import com.equivalentaccess.features.codex.client.renderers.CardRenderer;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.client.widgets.SearchBoxWidget;
import com.equivalentaccess.features.codex.domain.calculators.ScrollbarCalculator;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * The first page of the journal: search, filters and one line for each creature. Creatures the
 * player has not met show as dashes at the end and cannot be searched for.
 */
final class ContentsScreen {
    /** The start of every text key of the page. */
    private static final String KEY = "screen.equivalent_access.bestiary.";

    /** Where the page's content begins, in pixels from the window's left. */
    private static final int LEFT = 14;

    /** Where the page's content ends. */
    private static final int RIGHT = 166;

    /** The top of the search box, in pixels from the window's top. */
    private static final int SEARCH_TOP = 28;

    /** The top of the filter buttons. */
    private static final int FILTER_TOP = 46;

    /** The top of the first creature line. */
    private static final int ROW_TOP = 62;

    /** The height of one creature line, the gap under its card included. */
    private static final int ROW_HEIGHT = 26;

    /** How wide and high a creature's head is drawn. */
    private static final int HEAD = 16;

    /** Where a creature's name starts, past its head. */
    private static final int NAME = 23;

    /** The right edge of a line's card. */
    private static final int CARD_RIGHT = 164;

    /** The height the scrollbar runs over. */
    private static final int TRACK = Constants.Bestiary.ROWS * ROW_HEIGHT;

    /** The journal listed. */
    private final JournalBookState book;

    /** The heads drawn beside the names. */
    private final HeadIconRenderer heads = new HeadIconRenderer();

    /** What is typed in the search box, kept while a creature page is open. */
    private String query = "";

    /** Which creatures the list shows. */
    private Enums.JournalFilter filter = Enums.JournalFilter.ALL;

    /** The index of the top line shown. */
    private int firstRow;

    /** The journal, filter and search the sorted list was made from. */
    private String sortedFor = "";

    /** The lines that match, in order. */
    private List<JournalRowEntity> sorted = List.of();

    /** Whether the scrollbar's thumb is held. */
    private boolean dragging;

    /** The search box, once the page was set up. */
    private Optional<SearchBoxWidget> search = Optional.empty();

    /** Lists this journal. */
    ContentsScreen(JournalBookState book) {
        this.book = book;
    }

    /** Adds the search box to the window, keeping what was typed. */
    void init(CodexHostScreen host) {
        SearchBoxWidget box =
                host.add(
                        new SearchBoxWidget(
                                host.font(),
                                host.left() + LEFT + 4,
                                host.top() + SEARCH_TOP + 3,
                                RIGHT - LEFT - 8,
                                10,
                                Component.translatable(KEY + "search"),
                                host.theme().ink(),
                                host.theme().inkMuted()));
        box.setValue(query);
        box.setResponder(text -> {
            query = text;
            firstRow = 0;
        });
        search = Optional.of(box);
    }

    /**
     * The known creatures the search and filter leave. Kept until the book, the search or the
     * filter changes: sorting hundreds of names every frame costs frames.
     */
    List<JournalRowEntity> rows() {
        String wanted = book.revision() + "/" + filter + "/" + query;
        if (!wanted.equals(sortedFor)) {
            sorted =
                    JournalViewCalculator.rows(
                            book.known(), row -> CreatureNameFormatter.of(row.id()), query, filter);
            sortedFor = wanted;
        }
        return sorted;
    }

    /** The dashes below them: only on the unfiltered, unsearched page. */
    private int dashes() {
        return filter == Enums.JournalFilter.ALL && query.isBlank() ? book.unknown() : 0;
    }

    /** The last line the list can start at. */
    private int lastRow(int lines) {
        return Math.max(0, lines - Constants.Bestiary.ROWS);
    }

    /** Draws the title, search, filters, lines, count and balance. */
    void render(CodexHostScreen host, GuiGraphics g, int mx, int my, float pt) {
        int ox = host.left();
        int oy = host.top();
        var theme = host.theme();
        JournalTextRenderer.centred(
                host, g, Component.translatable(KEY + "title"), 13, theme.ink());
        g.fill(ox + LEFT, oy + 23, ox + RIGHT, oy + 24, theme.inkMuted());
        g.renderOutline(ox + LEFT, oy + SEARCH_TOP, RIGHT - LEFT, 14, theme.inkMuted());
        search.ifPresent(box -> box.render(g, mx, my, pt)); // the page was drawn over it
        List<JournalRowEntity> rows = rows();
        int x = ox + LEFT;
        for (Enums.JournalFilter each : Enums.JournalFilter.values()) {
            Component label = filterLabel(each);
            int width = host.font().width(label) + 10;
            if (each == filter) {
                g.fill(x, oy + FILTER_TOP, x + width, oy + FILTER_TOP + 13, theme.wax());
            } else {
                g.renderOutline(x, oy + FILTER_TOP, width, 13, theme.inkMuted());
            }
            int color = each == filter ? theme.paperRow() : theme.ink();
            g.drawString(host.font(), label, x + 5, oy + FILTER_TOP + 3, color, false);
            x += width + 3;
        }
        JournalTextRenderer.right(
                host,
                g,
                Integer.toString(rows.size() + dashes()),
                FILTER_TOP + 3,
                theme.inkMuted());
        int lines = rows.size() + dashes();
        firstRow = Math.min(firstRow, lastRow(lines));
        for (int i = 0; i < Constants.Bestiary.ROWS && firstRow + i < lines; i++) {
            int index = firstRow + i;
            int y = oy + ROW_TOP + i * ROW_HEIGHT;
            if (index < rows.size()) {
                drawRow(host, g, rows.get(index), y, index == rowAt(host, mx, my, rows.size()));
            } else {
                unknownRow(host, g, y);
            }
        }
        if (lines > Constants.Bestiary.ROWS) scrollbar(host, g, lines);
        g.fill(ox + LEFT, oy + 193, ox + RIGHT, oy + 194, theme.inkMuted());
        Component found =
                Component.translatable(
                        KEY + "found", book.known().size(), book.known().size() + book.unknown());
        g.drawString(host.font(), found, ox + LEFT + 2, oy + 197, theme.inkMuted(), false);
        Component balance = CoinLabelsFormatter.component(host.balance());
        host.balanceAt(host.balance(), ox + RIGHT, oy + 197);
        g.drawString(
                host.font(),
                balance,
                ox + RIGHT - host.font().width(balance),
                oy + 197,
                theme.ink(),
                false);
    }

    /** A creature's card: its head, name and kills, and the bar of what comes next. */
    private void drawRow(
            CodexHostScreen host, GuiGraphics g, JournalRowEntity row, int y, boolean hovered) {
        int ox = host.left();
        var theme = host.theme();
        card(host, g, y, false);
        if (hovered)
            g.renderOutline(ox + LEFT - 3, y, CARD_RIGHT - LEFT + 3, ROW_HEIGHT - 2, theme.ink());
        CardRenderer.slot(g, ox + LEFT - 1, y + 2, 20);
        heads.draw(g, row.id(), ox + LEFT + 1, y + 4, HEAD);
        RowBarEntity bar = RowBarCalculator.of(row);
        String value = bar.whole() > 0 ? bar.done() + "/" + bar.whole() : "x" + bar.done();
        int valueX = ox + CARD_RIGHT - 4 - host.font().width(value);
        int nameX = ox + LEFT + NAME;
        String name =
                host.font()
                        .plainSubstrByWidth(
                                CreatureNameFormatter.of(row.id()), valueX - nameX - 12);
        g.drawString(host.font(), name, nameX, y + 3, theme.ink(), false);
        if (row.favourite()) {
            int after = nameX + host.font().width(name) + 2;
            g.blitSprite(ModIdFormatter.id("codex/star"), after, y + 3, 7, 7);
        }
        g.drawString(host.font(), value, valueX, y + 3, theme.inkMuted(), false);
        int barX = nameX;
        if (!bar.title().isEmpty()) {
            Component title = Component.translatableWithFallback(bar.title(), bar.title());
            g.drawString(host.font(), title, nameX, y + 14, theme.wax(), false);
            barX += host.font().width(title) + 4;
        }
        int room = ox + CARD_RIGHT - 4 - barX;
        if (bar.whole() == 0 || room < 8) return;
        CardRenderer.bar(
                g,
                theme,
                barX,
                y + 13,
                room,
                bar.unlocking() ? 9 : 8,
                bar.done(),
                bar.whole(),
                bar.unlocking() ? theme.barFill() : theme.barNext());
    }

    /** The card of a line; {@code off} for a creature not yet met. */
    private void card(CodexHostScreen host, GuiGraphics g, int y, boolean off) {
        CardRenderer.card(
                g,
                host.theme(),
                host.left() + LEFT - 3,
                y,
                CARD_RIGHT - LEFT + 3,
                ROW_HEIGHT - 2,
                off);
    }

    /** The card of a creature not yet met. */
    private void unknownRow(CodexHostScreen host, GuiGraphics g, int y) {
        var theme = host.theme();
        card(host, g, y, true);
        g.drawString(host.font(), "?", host.left() + LEFT + 6, y + 8, theme.inkMuted(), false);
        g.drawString(
                host.font(),
                "- - - - -",
                host.left() + LEFT + NAME,
                y + 8,
                theme.inkMuted(),
                false);
    }

    /** Draws the thumb where the list stands. */
    private void scrollbar(CodexHostScreen host, GuiGraphics g, int lines) {
        int track = TRACK;
        int thumb = ScrollbarCalculator.thumbHeight(track, lines, Constants.Bestiary.ROWS, 8);
        int top = ScrollbarCalculator.thumbTop(track, thumb, firstRow, lastRow(lines));
        int x = host.left() + RIGHT + 1;
        int y = host.top() + ROW_TOP;
        g.fill(x, y, x + 3, y + track, host.theme().paperRow());
        g.fill(x, y + top, x + 3, y + top + thumb, host.theme().inkMuted());
    }

    /** The words on a filter button. */
    private static Component filterLabel(Enums.JournalFilter filter) {
        return Component.translatable(KEY + "filter." + filter.name().toLowerCase(Locale.ROOT));
    }

    /** The index of the known row under the point, or -1. */
    private int rowAt(CodexHostScreen host, double mx, double my, int known) {
        double x = mx - host.left();
        double y = my - host.top() - ROW_TOP;
        if (x < LEFT || x >= RIGHT || y < 0 || y >= Constants.Bestiary.ROWS * ROW_HEIGHT) return -1;
        int index = firstRow + (int) y / ROW_HEIGHT;
        return index < known ? index : -1;
    }

    /** The creature whose line was clicked. */
    Optional<String> clickRow(CodexHostScreen host, double mx, double my) {
        List<JournalRowEntity> rows = rows();
        int index = rowAt(host, mx, my, rows.size());
        return index < 0 ? Optional.empty() : Optional.of(rows.get(index).id());
    }

    /** Shows or hides the search box, which belongs to this page only. */
    void show(boolean visible) {
        search.ifPresent(box -> {
            box.visible = visible;
            if (!visible) box.setFocused(false);
        });
    }

    /** Picks a filter; returns whether the click was on one. */
    boolean clickFilter(CodexHostScreen host, double mx, double my) {
        double y = my - host.top() - FILTER_TOP;
        if (y < 0 || y >= 13) return false;
        int x = host.left() + LEFT;
        for (Enums.JournalFilter each : Enums.JournalFilter.values()) {
            int width = host.font().width(filterLabel(each)) + 10;
            if (mx >= x && mx < x + width) {
                filter = each;
                firstRow = 0;
                return true;
            }
            x += width + 3;
        }
        return false;
    }

    /** Takes hold of the scrollbar, when there is one and the point is on it. */
    boolean grabScrollbar(CodexHostScreen host, double mx, double my) {
        double x = mx - host.left() - RIGHT - 1;
        double y = my - host.top() - ROW_TOP;
        dragging = lines() > Constants.Bestiary.ROWS && x >= -1 && x < 5 && y >= 0 && y < TRACK;
        drag(host, my);
        return dragging;
    }

    /** Moves the list with the held thumb. */
    void drag(CodexHostScreen host, double my) {
        if (!dragging) return;
        int thumb = ScrollbarCalculator.thumbHeight(TRACK, lines(), Constants.Bestiary.ROWS, 8);
        firstRow =
                ScrollbarCalculator.rowAt(
                        my - host.top() - ROW_TOP, TRACK, thumb, lastRow(lines()));
    }

    /** Lets go of the thumb. */
    void release() {
        dragging = false;
    }

    /** How many lines the list holds, unknown creatures included. */
    private int lines() {
        return rows().size() + dashes();
    }

    /** Moves the list by some lines, within its ends. */
    void scroll(int rows) {
        firstRow = Math.max(0, Math.min(firstRow + rows, lastRow(rows().size() + dashes())));
    }
}
