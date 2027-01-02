package com.equivalentaccess.features.codex.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.calculators.NoticePlaceCalculator;
import com.equivalentaccess.features.codex.client.formatters.PriceLinesFormatter;
import com.equivalentaccess.features.codex.client.renderers.CoinFlightRenderer;
import com.equivalentaccess.features.codex.client.widgets.SearchBoxWidget;
import com.equivalentaccess.features.codex.domain.calculators.CatalogViewCalculator;
import com.equivalentaccess.features.codex.domain.calculators.PriceHintCalculator;
import com.equivalentaccess.features.codex.domain.calculators.ScrollbarCalculator;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.codex.domain.states.SaleFlightState;
import com.equivalentaccess.features.codex.game.dtos.CatalogEntryDto;
import com.equivalentaccess.features.codex.game.payloads.BuyPayload;
import com.equivalentaccess.features.codex.game.payloads.GridClickPayload;
import com.equivalentaccess.features.codex.game.payloads.ToggleFavouritePayload;
import com.equivalentaccess.features.codex.game.services.IconsService;
import com.equivalentaccess.features.codex.game.states.ClientCodexState;
import com.equivalentaccess.features.economy.domain.formatters.CoinsFormatter;
import com.equivalentaccess.features.economy.domain.states.MoneyState;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

/** The collection: every learned item, searchable, bought with a click and sold by a drop. */
public final class CollectionScreen implements CodexPanelScreen {
    /** The window the panel is in. */
    private final CodexScreen screen;

    /** The catalogue and marks the server sent. */
    private final ClientCodexState codex;

    /** Whether the player wants to see coins fly. */
    private final ClientFeedbackService feedback;

    /** What is typed in the search box. */
    private String query = "";

    /** The search box, which also says how an empty grid fills. */
    private SearchBoxWidget search;

    /** The row of items at the top. */
    private int firstRow;

    /** The catalogue revision the shown list was made from. */
    private int seen = -1;

    /** The entries that match, in order. */
    private List<CatalogEntryDto> shown = List.of();

    /** Whether the scrollbar's thumb is held. */
    private boolean dragging;

    /** The flight whose start was noted, and where the mouse was then. */
    private int flown, flownFromX, flownFromY;

    /** The notice whose place was noted, and where the mouse was then. */
    private int noticed, noticeX, noticeY;

    /** The collection tab of this window. */
    public CollectionScreen(
            CodexScreen screen, ClientCodexState codex, ClientFeedbackService feedback) {
        this.screen = screen;
        this.codex = codex;
        this.feedback = feedback;
    }

    /** Adds the search box. */
    @Override
    public void init(CodexHostScreen host) {
        // the window draws the parchment behind it
        search =
                host.add(
                        new SearchBoxWidget(
                                host.font(),
                                host.left() + Constants.Codex.GRID_X + 4,
                                host.top() + Constants.Codex.SEARCH_Y + 3,
                                Constants.Codex.SEARCH_WIDTH - 8,
                                Constants.Codex.SEARCH_HEIGHT - 4,
                                Component.translatable("screen.equivalent_access.search"),
                                host.theme().selectedTabText(),
                                host.theme().disabled()));
        search.setValue(query);
        search.setResponder(text -> {
            query = text;
            firstRow = 0;
            filter();
        });
        filter();
    }

    /** Follows changes of the catalog. */
    @Override
    public void tick() {
        if (seen != codex.revision()) filter();
    }

    /** Searches and sorts the catalogue again. */
    private void filter() {
        seen = codex.revision();
        shown =
                CatalogViewCalculator.order(
                        CatalogViewCalculator.search(
                                codex.catalog(),
                                e -> name(e.itemId()),
                                CatalogEntryDto::itemId,
                                query),
                        e -> codex.isFavourite(e.itemId()),
                        CatalogEntryDto::buy,
                        e -> name(e.itemId()));
        scroll(0);
    }

    /** An item's translated name, or its id when unknown. */
    private static String name(String itemId) {
        return IconsService.of(itemId).map(s -> s.getHoverName().getString()).orElse(itemId);
    }

    /**
     * Buys what was clicked, one to the cursor or with shift a stack, takes the scrollbar, or with
     * something held offers the click to the server, which sells what came from the inventory.
     */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        dragging = false;
        if (button != 0 && button != 1) return false;
        if (button == 0 && onScrollbar(mx, my)) {
            dragging = true;
            mouseDragged(mx, my);
            return true;
        }
        OptionalInt index = entryAt(mx, my);
        if (!screen.getMenu().getCarried().isEmpty() && onGrid(mx, my) && !Screen.hasAltDown()) {
            screen.play(Constants.Codex.CLICK_SOUND);
            PacketDistributor.sendToServer(
                    new GridClickPayload(
                            screen.getMenu().containerId,
                            index.isPresent() ? shown.get(index.getAsInt()).itemId() : "",
                            button == 1,
                            Screen.hasShiftDown()));
            return true;
        }
        if (button != 0 || index.isEmpty()) return false;
        screen.play(Constants.Codex.CLICK_SOUND);
        if (Screen.hasAltDown()) {
            PacketDistributor.sendToServer(
                    new ToggleFavouritePayload(
                            screen.getMenu().containerId, shown.get(index.getAsInt()).itemId()));
            return true;
        }
        PacketDistributor.sendToServer(
                new BuyPayload(
                        screen.getMenu().containerId,
                        shown.get(index.getAsInt()).itemId(),
                        Screen.hasShiftDown()));
        return true;
    }

    /** Whether the point is on one of the grid's cells, filled or free. */
    private boolean onGrid(double mx, double my) {
        double x = mx - screen.left() - Constants.Codex.GRID_X;
        double y = my - screen.top() - Constants.Codex.GRID_Y;
        return x >= 0
                && x < Constants.Codex.GRID_COLUMNS * Constants.Codex.CELL
                && y >= 0
                && y < trackHeight();
    }

    /** Lets go of the scrollbar. */
    @Override
    public void mouseReleased() {
        dragging = false;
    }

    /** Scrolls with the held thumb. */
    @Override
    public void mouseDragged(double mx, double my) {
        if (!dragging) return;
        int row =
                ScrollbarCalculator.rowAt(
                        my - screen.top() - Constants.Codex.GRID_Y,
                        trackHeight(),
                        thumbHeight(),
                        lastRow());
        scroll(row - firstRow);
    }

    /** Whether the point is on a scrollbar that can move. */
    private boolean onScrollbar(double mx, double my) {
        double x = mx - screen.left() - Constants.Codex.SCROLL_X;
        double y = my - screen.top() - Constants.Codex.GRID_Y;
        return lastRow() > 0
                && x >= 0
                && x < Constants.Codex.SCROLL_WIDTH
                && y >= 0
                && y < trackHeight();
    }

    /** The height the scrollbar runs over. */
    private static int trackHeight() {
        return Constants.Codex.GRID_ROWS * Constants.Codex.CELL;
    }

    /** Rows the matching entries fill. */
    private int totalRows() {
        return (shown.size() + Constants.Codex.GRID_COLUMNS - 1) / Constants.Codex.GRID_COLUMNS;
    }

    /** The last row the grid can start at. */
    private int lastRow() {
        return Math.max(0, totalRows() - Constants.Codex.GRID_ROWS);
    }

    /** The thumb's height for this many rows. */
    private int thumbHeight() {
        return ScrollbarCalculator.thumbHeight(
                trackHeight(),
                totalRows(),
                Constants.Codex.GRID_ROWS,
                Constants.Codex.SMALLEST_THUMB);
    }

    /** Moves the grid a row for each notch of the wheel. */
    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scroll((int) -Math.signum(amount));
        return true;
    }

    /** Moves the grid by some rows, within its ends. */
    private void scroll(int rows) {
        firstRow =
                CatalogViewCalculator.clampRow(
                        firstRow + rows,
                        shown.size(),
                        Constants.Codex.GRID_COLUMNS,
                        Constants.Codex.GRID_ROWS);
    }

    /** The entry under the point, if any. */
    private OptionalInt entryAt(double mx, double my) {
        return CatalogViewCalculator.entryAt(
                (int) Math.floor(mx - screen.left() - Constants.Codex.GRID_X),
                (int) Math.floor(my - screen.top() - Constants.Codex.GRID_Y),
                Constants.Codex.CELL,
                Constants.Codex.GRID_COLUMNS,
                Constants.Codex.GRID_ROWS,
                firstRow,
                shown.size());
    }

    /** Draws the title, the balance, the grid and what the mouse is over. */
    @Override
    public void render(CodexHostScreen host, GuiGraphics g, int mx, int my, float pt) {
        CodexThemeEntity theme = host.theme();
        int ox = host.left();
        int oy = host.top();
        int right = ox + host.width() - Constants.Codex.GRID_X;
        boolean help = false;
        SaleFlightState sale = codex.sale();
        float progress = sale.progress(theme.coinTicks(), pt);
        long counted = sale.shown(host.balance(), theme.coinTicks(), pt);
        Component balance = CoinLabelsFormatter.component(counted);
        host.balanceAt(counted, right, oy + 6);
        // the title and its question mark give way, as the money matters more
        int titled = host.font().width(screen.getTitle()) + 16;
        if (ox + Constants.Codex.GRID_X + titled + host.font().width(balance) <= right) {
            g.drawString(
                    host.font(),
                    screen.getTitle(),
                    ox + Constants.Codex.GRID_X,
                    oy + 6,
                    theme.title(),
                    false);
            help = helpMark(host, g, mx, my);
        }
        g.drawString(
                host.font(),
                balance,
                right - host.font().width(balance),
                oy + 6,
                progress < 1 ? theme.good() : theme.balance(),
                false);
        grid(host, g, mx, my);
        scrollbar(host, g);
        coins(host, g, progress, mx, my, right - 16, oy + 6);
        searchLook(host);
        if (help) shortcuts(host, g, mx, my);
        OptionalInt hovered = entryAt(mx, my);
        if (hovered.isPresent()) {
            CatalogEntryDto entry = shown.get(hovered.getAsInt());
            codex.newItems().seen(entry.itemId());
            if (screen.getMenu().getCarried().isEmpty()) price(host, g, entry, mx, my);
        }
        notice(host, g, mx, my);
    }

    /** A solid box with a thin edge, for words that float over the page. */
    private static void strip(
            GuiGraphics g, int left, int top, int right, int bottom, int fill, int edge) {
        g.fill(left, top, right, bottom, edge);
        g.fill(left + 1, top + 1, right - 1, bottom - 1, fill);
    }

    /** The sold coins on their way to the balance, from where the mouse was when they left. */
    private void coins(
            CodexHostScreen host, GuiGraphics g, float progress, int mx, int my, int toX, int toY) {
        SaleFlightState sale = codex.sale();
        if (flown != sale.flights()) {
            flown = sale.flights();
            flownFromX = mx;
            flownFromY = my;
        }
        if (progress >= 1 || !feedback.flyingCoins()) return;
        CoinFlightRenderer.draw(
                g,
                CoinsFormatter.pieces(
                        sale.amount(), host.theme().coinsOfAKind(), MoneyState.current()),
                flownFromX,
                flownFromY,
                toX,
                toY,
                progress);
    }

    /** Draws the question mark beside the title and says whether the mouse is on it. */
    private boolean helpMark(CodexHostScreen host, GuiGraphics g, int mx, int my) {
        int x = host.left() + Constants.Codex.GRID_X + host.font().width(screen.getTitle()) + 5;
        int y = host.top() + 6;
        boolean over = mx >= x - 2 && mx < x + 8 && my >= y - 2 && my < y + 10;
        g.drawString(
                host.font(), "?", x, y, over ? host.theme().title() : host.theme().muted(), false);
        return over;
    }

    /** The one shortcut a player would not guess. */
    private static void shortcuts(CodexHostScreen host, GuiGraphics g, int mx, int my) {
        g.renderTooltip(
                host.font(), Component.translatable("screen.equivalent_access.help_lock"), mx, my);
    }

    /**
     * The words go in the search box, never on the grid: with nothing learned it says how to fill
     * the grid, and a search that finds nothing turns its words to the warning colour.
     */
    private void searchLook(CodexHostScreen host) {
        String words =
                codex.catalog().isEmpty()
                        ? "screen.equivalent_access.collection_empty"
                        : "screen.equivalent_access.search";
        boolean nothing = shown.isEmpty() && !codex.catalog().isEmpty();
        search.show(
                Component.translatable(words),
                nothing ? host.theme().bad() : host.theme().selectedTabText());
    }

    /** A small tag by where the mouse was when the trade was refused, above everything else. */
    private void notice(CodexHostScreen host, GuiGraphics g, int mx, int my) {
        // behind an open question there is no mouse to note
        if (noticed != codex.notices() && mx != Constants.Codex.NO_MOUSE) {
            noticed = codex.notices();
            noticeX = mx;
            noticeY = my;
        }
        if (codex.notice().isEmpty() || noticed != codex.notices()) return;
        Component notice = codex.notice().get();
        boolean locked =
                notice.getContents() instanceof TranslatableContents words
                        && words.getKey().equals(Constants.Codex.LOCKED_NOTICE_KEY);
        List<FormattedCharSequence> lines =
                host.font().split(notice, Constants.Codex.NOTICE_TEXT_WIDTH);
        int icon = locked ? 10 : 0;
        int text = lines.stream().mapToInt(host.font()::width).max().orElse(0);
        int width = text + icon + 10;
        int height = lines.size() * 10 + 6;
        int x =
                NoticePlaceCalculator.left(
                        noticeX, width, g.guiWidth(), Constants.Codex.NOTICE_EDGE);
        int y =
                NoticePlaceCalculator.top(
                        noticeY, height, Constants.Codex.NOTICE_GAP, Constants.Codex.NOTICE_EDGE);
        g.pose().pushPose();
        // above the price tooltip, which opens at the mouse too
        g.pose().translate(0, 0, 500);
        strip(g, x, y, x + width, y + height, host.theme().selection(), host.theme().bad());
        if (locked) g.blitSprite(ModIdFormatter.id("codex/lock"), x + 5, y + 3, 6, 8);
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(
                    host.font(),
                    lines.get(i),
                    x + 5 + icon,
                    y + 4 + i * 10,
                    host.theme().bad(),
                    false);
        }
        g.pose().popPose();
    }

    /** Draws the cells, items and their marks. */
    private void grid(CodexHostScreen host, GuiGraphics g, int mx, int my) {
        int x0 = host.left() + Constants.Codex.GRID_X;
        int y0 = host.top() + Constants.Codex.GRID_Y;
        g.blitSprite(
                ModIdFormatter.id("codex/paper"),
                x0,
                y0,
                Constants.Codex.GRID_COLUMNS * Constants.Codex.CELL,
                trackHeight());
        int first = firstRow * Constants.Codex.GRID_COLUMNS;
        OptionalInt hovered = entryAt(mx, my);
        for (int i = 0; i < Constants.Codex.GRID_ROWS * Constants.Codex.GRID_COLUMNS; i++) {
            int x = x0 + i % Constants.Codex.GRID_COLUMNS * Constants.Codex.CELL;
            int y = y0 + i / Constants.Codex.GRID_COLUMNS * Constants.Codex.CELL;
            g.blitSprite(
                    ModIdFormatter.id("codex/cell"),
                    x,
                    y,
                    Constants.Codex.CELL,
                    Constants.Codex.CELL);
            if (first + i >= shown.size()) continue;
            CatalogEntryDto entry = shown.get(first + i);
            IconsService.of(entry.itemId()).ifPresent(stack -> g.renderItem(stack, x + 1, y + 1));
            marks(host, g, entry, x, y);
            if (hovered.isPresent() && hovered.getAsInt() == first + i) {
                g.fill(x + 1, y + 1, x + 17, y + 17, host.theme().highlight());
            }
        }
    }

    /** What is drawn over an item's icon: greyed when too dear, a sparkle when new. */
    private void marks(CodexHostScreen host, GuiGraphics g, CatalogEntryDto entry, int x, int y) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        if (CatalogViewCalculator.affordable(host.balance(), entry.buy()) == 0) {
            // a fill blends with the icon under it, which a sprite drawn here would cover
            g.fill(x + 1, y + 1, x + 17, y + 17, host.theme().tooDear());
        }
        if (codex.isFavourite(entry.itemId())) {
            g.blitSprite(ModIdFormatter.id("codex/star"), x + 10, y + 1, 7, 7);
        }
        if (codex.newItems().isNew(entry.itemId())) {
            g.blitSprite(ModIdFormatter.id("codex/sparkle"), x + 12, y + 1, 5, 5);
            g.blitSprite(ModIdFormatter.id("codex/sparkle"), x + 1, y + 11, 5, 5);
        }
        g.pose().popPose();
    }

    /** Draws the scrollbar when there is something to scroll. */
    private void scrollbar(CodexHostScreen host, GuiGraphics g) {
        if (lastRow() == 0) return;
        int x = host.left() + Constants.Codex.SCROLL_X;
        int y = host.top() + Constants.Codex.GRID_Y;
        int thumb = thumbHeight();
        g.blitSprite(
                ModIdFormatter.id("codex/scroll_track"),
                x,
                y,
                Constants.Codex.SCROLL_WIDTH,
                trackHeight());
        g.blitSprite(
                ModIdFormatter.id("codex/scroll_thumb"),
                x,
                y + ScrollbarCalculator.thumbTop(trackHeight(), thumb, firstRow, lastRow()),
                Constants.Codex.SCROLL_WIDTH,
                thumb);
    }

    /** Shows an entry's name and price. */
    private void price(CodexHostScreen host, GuiGraphics g, CatalogEntryDto entry, int mx, int my) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(name(entry.itemId())));
        lines.addAll(
                PriceLinesFormatter.of(
                        PriceHintCalculator.offered(
                                entry.buy(), entry.sell(), Screen.hasShiftDown())));
        g.renderComponentTooltip(host.font(), lines, mx, my);
    }
}
