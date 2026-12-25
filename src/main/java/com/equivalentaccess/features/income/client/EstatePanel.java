package com.equivalentaccess.features.income.client;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.integration.LedgerBuyPayload;
import com.equivalentaccess.features.income.integration.LedgerRequestPayload;
import com.equivalentaccess.features.income.integration.LedgerRow;
import com.equivalentaccess.features.income.integration.LedgerStatePayload;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexPanel;
import com.equivalentaccess.shared.codex.Icons;
import com.equivalentaccess.shared.codex.Pages;
import com.equivalentaccess.shared.platform.CoinLabels;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** The Estate tab: every generator with its price, how many you own and its income. */
final class EstatePanel implements CodexPanel {
    private Optional<LedgerStatePayload> state = Optional.empty();
    private Optional<CodexHost> host = Optional.empty();
    private int page;
    private int ticks;
    private final List<Button> buyButtons = new ArrayList<>();
    private final List<Long> buyCosts = new ArrayList<>();

    /**
     * Stores a fresh state. True if rows, owned counts or prices changed and it must be rebuilt.
     */
    boolean update(LedgerStatePayload fresh) {
        boolean structural = state.map(s -> !s.rows().equals(fresh.rows())).orElse(true);
        state = Optional.of(fresh);
        return structural;
    }

    /** Asks for the state twice a second, so income, earnings and prices stay live. */
    @Override
    public void tick() {
        if (++ticks % 10 == 0) PacketDistributor.sendToServer(new LedgerRequestPayload());
        host.ifPresent(current -> {
            long balance = current.balance();
            for (int i = 0; i < buyButtons.size(); i++) {
                buyButtons.get(i).active = balance >= buyCosts.get(i);
            }
        });
    }

    /** Asks for the state as soon as the tab is shown. */
    @Override
    public void onShow() {
        PacketDistributor.sendToServer(new LedgerRequestPayload());
    }

    /** Builds one buy button per visible row and the page arrows. */
    @Override
    public void init(CodexHost host) {
        this.host = Optional.of(host);
        buyButtons.clear();
        buyCosts.clear();
        if (state.isEmpty()) return;
        page = Math.min(page, pageCount() - 1);
        List<LedgerRow> rows = visibleRows();
        for (int i = 0; i < rows.size(); i++) {
            LedgerRow row = rows.get(i);
            Button buy =
                    host.add(
                            Button.builder(
                                            CoinLabels.component(row.cost()),
                                            b ->
                                                    PacketDistributor.sendToServer(
                                                            new LedgerBuyPayload(row.id())))
                                    .bounds(
                                            host.left() + host.width() - 96,
                                            host.top() + rowY(i) + 2,
                                            86,
                                            18)
                                    .build());
            buy.active = host.balance() >= row.cost();
            buyButtons.add(buy);
            buyCosts.add(row.cost());
        }
        int by = host.top() + rowY(IncomeConstants.ROWS_PER_PAGE) + 6;
        host.add(
                                Button.builder(Component.literal("<"), b -> turn(-1))
                                        .bounds(host.left() + 10, by, 24, 18)
                                        .build())
                        .active =
                page > 0;
        host.add(
                                Button.builder(Component.literal(">"), b -> turn(1))
                                        .bounds(host.left() + 38, by, 24, 18)
                                        .build())
                        .active =
                page < pageCount() - 1;
    }

    /** Draws the totals and the rows of the current page. */
    @Override
    public void render(CodexHost host, GuiGraphics g, int mx, int my, float pt) {
        int ox = host.left();
        int oy = host.top();
        g.drawString(
                host.font(),
                Component.translatable("screen.equivalent_access.ledger"),
                ox + 10,
                oy + 8,
                host.theme().title(),
                false);
        if (state.isEmpty()) {
            g.drawString(
                    host.font(),
                    Component.translatable("screen.equivalent_access.estate.loading"),
                    ox + 10,
                    oy + 30,
                    host.theme().muted(),
                    false);
            return;
        }
        LedgerStatePayload current = state.get();
        g.drawString(
                host.font(),
                Component.translatable(
                        "screen.equivalent_access.ledger.balance",
                        CoinLabels.component(host.balance())),
                ox + 10,
                oy + 22,
                host.theme().balance(),
                false);
        g.drawString(
                host.font(),
                Component.translatable(
                        "screen.equivalent_access.ledger.rate",
                        CoinLabels.component(current.ratePerMinute())),
                ox + 10,
                oy + 34,
                host.theme().text(),
                false);
        Component earned =
                Component.translatable(
                        "screen.equivalent_access.ledger.earned",
                        CoinLabels.component(current.earned()));
        g.drawString(
                host.font(),
                earned,
                ox + host.width() - 10 - host.font().width(earned),
                oy + 34,
                host.theme().muted(),
                false);

        List<LedgerRow> rows = visibleRows();
        for (int i = 0; i < rows.size(); i++) drawRow(host, g, rows.get(i), oy + rowY(i));
        g.drawString(
                host.font(),
                Component.translatable(
                        "screen.equivalent_access.ledger.page", page + 1, pageCount()),
                ox + 70,
                oy + rowY(IncomeConstants.ROWS_PER_PAGE) + 11,
                host.theme().muted(),
                false);
    }

    private static void drawRow(CodexHost host, GuiGraphics g, LedgerRow row, int y) {
        int ox = host.left();
        Icons.of(row.icon()).ifPresent(icon -> g.renderItem(icon, ox + 10, y + 3));
        g.drawString(host.font(), row.name(), ox + 32, y + 2, host.theme().text(), false);
        g.drawString(
                host.font(),
                Component.translatable(
                        "screen.equivalent_access.ledger.row",
                        row.owned(),
                        CoinLabels.component(row.income())),
                ox + 32,
                y + 13,
                host.theme().muted(),
                false);
    }

    private static int rowY(int index) {
        return IncomeConstants.FIRST_ROW_Y + index * IncomeConstants.ROW_HEIGHT;
    }

    private int pageCount() {
        return Pages.count(rows().size(), IncomeConstants.ROWS_PER_PAGE);
    }

    private List<LedgerRow> visibleRows() {
        return Pages.visible(rows(), page, IncomeConstants.ROWS_PER_PAGE);
    }

    private List<LedgerRow> rows() {
        return state.map(LedgerStatePayload::rows).orElse(List.of());
    }

    private void turn(int by) {
        page = Pages.clamp(page + by, rows().size(), IncomeConstants.ROWS_PER_PAGE);
        host.ifPresent(CodexHost::rebuild);
    }
}
