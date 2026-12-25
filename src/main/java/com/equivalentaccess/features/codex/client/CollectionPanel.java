package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.core.constants.CodexConstants;
import com.equivalentaccess.features.codex.domain.CatalogView;
import com.equivalentaccess.features.codex.integration.BuyPayload;
import com.equivalentaccess.features.codex.integration.CatalogEntry;
import com.equivalentaccess.features.codex.integration.ClientCodex;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexPanel;
import com.equivalentaccess.shared.codex.CodexTheme;
import com.equivalentaccess.shared.codex.Icons;
import com.equivalentaccess.shared.money.Coins;
import com.equivalentaccess.shared.platform.CoinLabels;
import com.equivalentaccess.shared.platform.ModIds;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** The collection: every learned item, searchable, bought with a click. */
final class CollectionPanel implements CodexPanel {
    private final CodexScreen screen;
    private final ClientCodex codex;
    private String query = "";
    private int firstRow;
    private int seen = -1;
    private List<CatalogEntry> shown = List.of();

    CollectionPanel(CodexScreen screen, ClientCodex codex) {
        this.screen = screen;
        this.codex = codex;
    }

    /** Adds the search box. */
    @Override
    public void init(CodexHost host) {
        EditBox search =
                host.add(
                        new EditBox(
                                host.font(),
                                host.left() + 10,
                                host.top() + 22,
                                150,
                                14,
                                Component.translatable("screen.equivalent_access.search")));
        search.setValue(query);
        search.setHint(Component.translatable("screen.equivalent_access.search"));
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
                        e -> false,
                        CatalogEntry::buy,
                        e -> name(e.itemId()));
        scroll(0);
    }

    private static String name(String itemId) {
        return Icons.of(itemId).map(s -> s.getHoverName().getString()).orElse(itemId);
    }

    /** Buys what was clicked: one to the cursor, or with shift a stack to the inventory. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        OptionalInt index = entryAt(mx, my);
        if (button != 0 || index.isEmpty()) return false;
        PacketDistributor.sendToServer(
                new BuyPayload(
                        screen.getMenu().containerId,
                        shown.get(index.getAsInt()).itemId(),
                        Screen.hasShiftDown()));
        return true;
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

    /** Draws the balance, the grid and the price of the item under the mouse. */
    @Override
    public void render(CodexHost host, GuiGraphics g, int mx, int my, float pt) {
        CodexTheme theme = host.theme();
        int ox = host.left();
        int oy = host.top();
        g.drawString(host.font(), screen.getTitle(), ox + 10, oy + 8, theme.title(), false);
        Component balance = CoinLabels.component(host.balance());
        int balanceX = ox + host.width() - 10 - host.font().width(balance);
        g.drawString(host.font(), balance, balanceX, oy + 8, theme.balance(), false);
        grid(host, g, mx, my);
        if (shown.isEmpty()) emptyMessage(host, g);
        codex.notice()
                .ifPresent(notice ->
                        g.drawCenteredString(
                                host.font(),
                                notice,
                                ox + host.width() / 2,
                                oy + CodexConstants.NOTICE_Y,
                                theme.bad()));
        g.drawString(
                host.font(),
                Component.translatable("screen.equivalent_access.sell"),
                ox + CodexConstants.SELL_X - 4,
                oy + CodexConstants.SELL_Y - 12,
                theme.muted(),
                false);
        if (mx >= balanceX && mx < ox + host.width() - 10 && my >= oy + 6 && my < oy + 18) {
            Locale locale = host.minecraft().getLocale();
            g.renderTooltip(
                    host.font(),
                    Component.translatable(
                            "screen.equivalent_access.balance_in_gold",
                            Coins.decimal(host.balance(), locale)),
                    mx,
                    my);
        }
        OptionalInt hovered = entryAt(mx, my);
        if (hovered.isPresent() && screen.getMenu().getCarried().isEmpty()) {
            price(host, g, shown.get(hovered.getAsInt()), mx, my);
        }
    }

    /** Says why the grid is empty, on its own strip so that the cells do not cross the words. */
    private void emptyMessage(CodexHost host, GuiGraphics g) {
        int x = host.left() + CodexConstants.GRID_X + 20;
        int y = host.top() + CodexConstants.GRID_Y + 30;
        int width = CodexConstants.GRID_COLUMNS * CodexConstants.CELL - 40;
        g.blitSprite(ModIds.id("codex/panel"), x, y, width, 22);
        g.drawCenteredString(
                host.font(),
                Component.translatable(
                        codex.catalog().isEmpty()
                                ? "screen.equivalent_access.collection_empty"
                                : "screen.equivalent_access.no_match"),
                x + width / 2,
                y + 7,
                host.theme().muted());
    }

    private void grid(CodexHost host, GuiGraphics g, int mx, int my) {
        int first = firstRow * CodexConstants.GRID_COLUMNS;
        OptionalInt hovered = entryAt(mx, my);
        for (int i = 0; i < CodexConstants.GRID_COLUMNS * CodexConstants.GRID_ROWS; i++) {
            int x = host.left() + CodexConstants.GRID_X + i % CodexConstants.GRID_COLUMNS * 20;
            int y = host.top() + CodexConstants.GRID_Y + i / CodexConstants.GRID_COLUMNS * 20;
            g.blitSprite(ModIds.id("codex/slot"), x + 1, y + 1, 18, 18);
            if (first + i >= shown.size()) continue;
            Icons.of(shown.get(first + i).itemId())
                    .ifPresent(stack -> g.renderItem(stack, x + 2, y + 2));
            if (hovered.isPresent() && hovered.getAsInt() == first + i) {
                g.fill(x + 2, y + 2, x + 18, y + 18, host.theme().highlight());
            }
        }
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
                                CoinLabels.component(entry.sell()))),
                mx,
                my);
    }
}
