package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.core.constants.CodexConstants;
import com.equivalentaccess.features.codex.domain.CatalogView;
import com.equivalentaccess.features.codex.domain.Scrollbar;
import com.equivalentaccess.features.codex.integration.BuyPayload;
import com.equivalentaccess.features.codex.integration.CatalogEntry;
import com.equivalentaccess.features.codex.integration.ClientCodex;
import com.equivalentaccess.features.codex.integration.ToggleMarkPayload;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexPanel;
import com.equivalentaccess.shared.codex.CodexTheme;
import com.equivalentaccess.shared.codex.Icons;
import com.equivalentaccess.shared.platform.CoinLabels;
import com.equivalentaccess.shared.platform.ModIds;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.Stream;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

/** The collection: every learned item, searchable, bought with a click. */
final class CollectionPanel implements CodexPanel {
    private final CodexScreen screen;
    private final ClientCodex codex;
    private String query = "";
    private int firstRow;
    private int seen = -1;
    private List<CatalogEntry> shown = List.of();
    private boolean dragging;

    CollectionPanel(CodexScreen screen, ClientCodex codex) {
        this.screen = screen;
        this.codex = codex;
    }

    /** Adds the search box. */
    @Override
    public void init(CodexHost host) {
        // no border of its own: the window draws the parchment behind it
        EditBox search =
                host.add(
                        new EditBox(
                                host.font(),
                                host.left() + CodexConstants.GRID_X + 4,
                                host.top() + CodexConstants.SEARCH_Y + 3,
                                CodexConstants.SEARCH_WIDTH - 8,
                                CodexConstants.SEARCH_HEIGHT - 4,
                                Component.translatable("screen.equivalent_access.search")));
        search.setBordered(false);
        search.setTextColor(host.theme().selectedTabText());
        search.setValue(query);
        search.setHint(
                Component.translatable("screen.equivalent_access.search")
                        .withStyle(style -> style.withColor(host.theme().disabled() & 0xFFFFFF)));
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

    private void filter() {
        seen = codex.revision();
        shown =
                CatalogView.order(
                        CatalogView.search(
                                codex.catalog(),
                                e -> name(e.itemId()),
                                CatalogEntry::itemId,
                                query),
                        e -> codex.isFavourite(e.itemId()),
                        CatalogEntry::buy,
                        e -> name(e.itemId()));
        scroll(0);
    }

    private static String name(String itemId) {
        return Icons.of(itemId).map(s -> s.getHoverName().getString()).orElse(itemId);
    }

    /** Buys what was clicked, one to the cursor or with shift a stack, or takes the scrollbar. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        dragging = false;
        if (button != 0) return false;
        if (onScrollbar(mx, my)) {
            dragging = true;
            mouseDragged(mx, my);
            return true;
        }
        OptionalInt index = entryAt(mx, my);
        if (index.isEmpty()) return false;
        if (Screen.hasAltDown()) {
            PacketDistributor.sendToServer(
                    new ToggleMarkPayload(
                            screen.getMenu().containerId,
                            shown.get(index.getAsInt()).itemId(),
                            false));
            return true;
        }
        PacketDistributor.sendToServer(
                new BuyPayload(
                        screen.getMenu().containerId,
                        shown.get(index.getAsInt()).itemId(),
                        Screen.hasShiftDown()));
        return true;
    }

    @Override
    public void mouseReleased() {
        dragging = false;
    }

    @Override
    public void mouseDragged(double mx, double my) {
        if (!dragging) return;
        int row =
                Scrollbar.rowAt(
                        my - screen.top() - CodexConstants.GRID_Y,
                        trackHeight(),
                        thumbHeight(),
                        lastRow());
        scroll(row - firstRow);
    }

    private boolean onScrollbar(double mx, double my) {
        double x = mx - screen.left() - CodexConstants.SCROLL_X;
        double y = my - screen.top() - CodexConstants.GRID_Y;
        return lastRow() > 0
                && x >= 0
                && x < CodexConstants.SCROLL_WIDTH
                && y >= 0
                && y < trackHeight();
    }

    private static int trackHeight() {
        return CodexConstants.GRID_ROWS * CodexConstants.CELL;
    }

    private int totalRows() {
        return (shown.size() + CodexConstants.GRID_COLUMNS - 1) / CodexConstants.GRID_COLUMNS;
    }

    private int lastRow() {
        return Math.max(0, totalRows() - CodexConstants.GRID_ROWS);
    }

    private int thumbHeight() {
        return Scrollbar.thumbHeight(
                trackHeight(),
                totalRows(),
                CodexConstants.GRID_ROWS,
                CodexConstants.SMALLEST_THUMB);
    }

    /** Moves the grid a row for each notch of the wheel. */
    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scroll((int) -Math.signum(amount));
        return true;
    }

    private void scroll(int rows) {
        firstRow =
                CatalogView.clampRow(
                        firstRow + rows,
                        shown.size(),
                        CodexConstants.GRID_COLUMNS,
                        CodexConstants.GRID_ROWS);
    }

    private OptionalInt entryAt(double mx, double my) {
        return CatalogView.entryAt(
                (int) Math.floor(mx - screen.left() - CodexConstants.GRID_X),
                (int) Math.floor(my - screen.top() - CodexConstants.GRID_Y),
                CodexConstants.CELL,
                CodexConstants.GRID_COLUMNS,
                CodexConstants.GRID_ROWS,
                firstRow,
                shown.size());
    }

    /** Draws the title, the balance, the grid and what the mouse is over. */
    @Override
    public void render(CodexHost host, GuiGraphics g, int mx, int my, float pt) {
        CodexTheme theme = host.theme();
        int ox = host.left();
        int oy = host.top();
        int right = ox + host.width() - CodexConstants.GRID_X;
        g.drawString(
                host.font(), screen.getTitle(), ox + CodexConstants.GRID_X, oy + 6, theme.title());
        boolean help = helpMark(host, g, mx, my);
        Component balance = CoinLabels.component(host.balance());
        g.drawString(
                host.font(), balance, right - host.font().width(balance), oy + 6, theme.balance());
        grid(host, g, mx, my);
        saleFloat(host, g, right, oy);
        scrollbar(host, g);
        if (shown.isEmpty()) emptyMessage(host, g);
        codex.notice().ifPresent(notice -> notice(host, g, notice));
        if (help) shortcuts(host, g, mx, my);
        OptionalInt hovered = entryAt(mx, my);
        if (hovered.isPresent()) {
            CatalogEntry entry = shown.get(hovered.getAsInt());
            codex.newItems().seen(entry.itemId());
            if (screen.getMenu().getCarried().isEmpty()) price(host, g, entry, mx, my);
        }
    }

    /** A solid box with a thin edge, for words that float over the page. */
    private static void strip(
            GuiGraphics g, int left, int top, int right, int bottom, int fill, int edge) {
        g.fill(left, top, right, bottom, edge);
        g.fill(left + 1, top + 1, right - 1, bottom - 1, fill);
    }

    /** The amount of the last sales, rising under the balance. */
    private void saleFloat(CodexHost host, GuiGraphics g, int right, int top) {
        if (!codex.sale().showing()) return;
        Component amount =
                Component.literal("+").append(CoinLabels.component(codex.sale().amount()));
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        int left = right - host.font().width(amount);
        int y = top + 24 - codex.sale().rise();
        strip(g, left - 3, y - 2, right + 2, y + 10, host.theme().selection(), host.theme().good());
        g.drawString(host.font(), amount, left, y, host.theme().good());
        g.pose().popPose();
    }

    /** Draws the question mark beside the title and says whether the mouse is on it. */
    private boolean helpMark(CodexHost host, GuiGraphics g, int mx, int my) {
        int x = host.left() + CodexConstants.GRID_X + host.font().width(screen.getTitle()) + 5;
        int y = host.top() + 6;
        boolean over = mx >= x - 2 && mx < x + 8 && my >= y - 2 && my < y + 10;
        g.drawString(
                host.font(), "?", x, y, over ? host.theme().title() : host.theme().muted(), false);
        return over;
    }

    private static void shortcuts(CodexHost host, GuiGraphics g, int mx, int my) {
        List<Component> lines =
                Stream.of("buy", "stack", "sell", "one", "favourite", "lock", "search")
                        .<Component>map(key ->
                                Component.translatable("screen.equivalent_access.help_" + key))
                        .toList();
        g.renderComponentTooltip(host.font(), lines, mx, my);
    }

    /** Says why the grid is empty. */
    private void emptyMessage(CodexHost host, GuiGraphics g) {
        Component message =
                Component.translatable(
                        codex.catalog().isEmpty()
                                ? "screen.equivalent_access.collection_empty"
                                : "screen.equivalent_access.no_match");
        g.drawString(
                host.font(),
                message,
                host.left() + (host.width() - host.font().width(message)) / 2,
                host.top() + CodexConstants.GRID_Y + 40,
                host.theme().selectedTabText(),
                false);
    }

    /** A strip over the foot of the grid, with as many lines as the words need. */
    private static void notice(CodexHost host, GuiGraphics g, Component notice) {
        int width = CodexConstants.GRID_COLUMNS * CodexConstants.CELL;
        List<FormattedCharSequence> lines = host.font().split(notice, width - 12);
        int x = host.left() + CodexConstants.GRID_X;
        int y = host.top() + CodexConstants.NOTICE_Y;
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        int bottom = y + lines.size() * 10 + 8;
        strip(g, x, y, x + width, bottom, host.theme().selection(), host.theme().bad());
        for (int i = 0; i < lines.size(); i++) {
            g.drawCenteredString(
                    host.font(), lines.get(i), x + width / 2, y + 5 + i * 10, host.theme().bad());
        }
        g.pose().popPose();
    }

    private void grid(CodexHost host, GuiGraphics g, int mx, int my) {
        int x0 = host.left() + CodexConstants.GRID_X;
        int y0 = host.top() + CodexConstants.GRID_Y;
        g.blitSprite(
                ModIds.id("codex/paper"),
                x0,
                y0,
                CodexConstants.GRID_COLUMNS * CodexConstants.CELL,
                trackHeight());
        int first = firstRow * CodexConstants.GRID_COLUMNS;
        OptionalInt hovered = entryAt(mx, my);
        for (int i = 0; i < CodexConstants.GRID_ROWS * CodexConstants.GRID_COLUMNS; i++) {
            int x = x0 + i % CodexConstants.GRID_COLUMNS * CodexConstants.CELL;
            int y = y0 + i / CodexConstants.GRID_COLUMNS * CodexConstants.CELL;
            g.blitSprite(ModIds.id("codex/cell"), x, y, CodexConstants.CELL, CodexConstants.CELL);
            if (first + i >= shown.size()) continue;
            CatalogEntry entry = shown.get(first + i);
            Icons.of(entry.itemId()).ifPresent(stack -> g.renderItem(stack, x + 1, y + 1));
            marks(host, g, entry, x, y);
            if (hovered.isPresent() && hovered.getAsInt() == first + i) {
                g.fill(x + 1, y + 1, x + 17, y + 17, host.theme().highlight());
            }
        }
    }

    /** What is drawn over an item's icon: greyed when too dear, a sparkle when new. */
    private void marks(CodexHost host, GuiGraphics g, CatalogEntry entry, int x, int y) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        if (CatalogView.affordable(host.balance(), entry.buy()) == 0) {
            // a fill blends with the icon under it, which a sprite drawn here would cover
            g.fill(x + 1, y + 1, x + 17, y + 17, host.theme().tooDear());
        }
        if (codex.isFavourite(entry.itemId())) {
            g.blitSprite(ModIds.id("codex/star"), x + 10, y + 1, 7, 7);
        }
        if (codex.newItems().isNew(entry.itemId())) {
            g.blitSprite(ModIds.id("codex/sparkle"), x + 12, y + 1, 5, 5);
            g.blitSprite(ModIds.id("codex/sparkle"), x + 1, y + 11, 5, 5);
        }
        g.pose().popPose();
    }

    private void scrollbar(CodexHost host, GuiGraphics g) {
        if (lastRow() == 0) return;
        int x = host.left() + CodexConstants.SCROLL_X;
        int y = host.top() + CodexConstants.GRID_Y;
        int thumb = thumbHeight();
        g.blitSprite(
                ModIds.id("codex/scroll_track"), x, y, CodexConstants.SCROLL_WIDTH, trackHeight());
        g.blitSprite(
                ModIds.id("codex/scroll_thumb"),
                x,
                y + Scrollbar.thumbTop(trackHeight(), thumb, firstRow, lastRow()),
                CodexConstants.SCROLL_WIDTH,
                thumb);
    }

    private void price(CodexHost host, GuiGraphics g, CatalogEntry entry, int mx, int my) {
        g.renderComponentTooltip(
                host.font(),
                List.of(
                        Component.literal(name(entry.itemId())),
                        Component.translatable(
                                "screen.equivalent_access.buy_price",
                                CoinLabels.component(entry.buy())),
                        Component.translatable(
                                "screen.equivalent_access.sell_price",
                                CoinLabels.component(entry.sell())),
                        Component.translatable(
                                "screen.equivalent_access.can_buy",
                                CatalogView.affordable(host.balance(), entry.buy()))),
                mx,
                my);
    }
}
