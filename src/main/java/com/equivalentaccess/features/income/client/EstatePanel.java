package com.equivalentaccess.features.income.client;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.integration.LedgerBuyPayload;
import com.equivalentaccess.features.income.integration.LedgerRequestPayload;
import com.equivalentaccess.features.income.integration.LedgerRow;
import com.equivalentaccess.features.income.integration.LedgerStatePayload;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexPanel;
import com.equivalentaccess.shared.codex.Fmt;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** The Estate tab: every generator with its price, how many you own and its income. */
public final class EstatePanel implements CodexPanel {
    private Optional<LedgerStatePayload> state = Optional.empty();
    private Optional<CodexHost> host = Optional.empty();
    private int page;
    private int ticks;
    private final List<Button> buyButtons = new ArrayList<>();
    private final List<Long> buyCosts = new ArrayList<>();

    /**
     * Stores a fresh state. True if rows, owned counts or prices changed and it must be rebuilt.
     */
    public boolean update(LedgerStatePayload fresh) {
        boolean structural = state.map(s -> !s.rows().equals(fresh.rows())).orElse(true);
        state = Optional.of(fresh);
        return structural;
    }

    /** Asks for the state twice a second, so income, earnings and prices stay live. */
    @Override
    public void tick() {
        if (++ticks % 10 == 0) PacketDistributor.sendToServer(new LedgerRequestPayload());
        host.ifPresent(current -> {
            long emc = current.emc();
            for (int i = 0; i < buyButtons.size(); i++) {
                buyButtons.get(i).active = emc >= buyCosts.get(i);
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
                                            Component.literal(Fmt.full(row.cost())),
                                            b ->
                                                    PacketDistributor.sendToServer(
                                                            new LedgerBuyPayload(row.id())))
                                    .bounds(
                                            host.left() + host.width() - 96,
                                            host.top() + rowY(i) + 2,
                                            86,
                                            18)
                                    .build());
            buy.active = host.emc() >= row.cost();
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
                0xE8C060,
                false);
        if (state.isEmpty()) {
            g.drawString(
                    host.font(),
                    Component.translatable("screen.equivalent_access.estate.loading"),
                    ox + 10,
                    oy + 30,
                    0xA89870,
                    false);
            return;
        }
        LedgerStatePayload current = state.get();
        g.drawString(
                host.font(),
                Component.translatable("screen.equivalent_access.ledger.emc", Fmt.full(host.emc())),
                ox + 10,
                oy + 22,
                0x5CC8E8,
                false);
        g.drawString(
                host.font(),
                Component.translatable(
                        "screen.equivalent_access.ledger.rate", Fmt.full(current.ratePerMinute())),
                ox + 10,
                oy + 34,
                0xD8C898,
                false);
        Component earned =
                Component.translatable(
                        "screen.equivalent_access.ledger.earned", Fmt.full(current.earned()));
        g.drawString(
                host.font(),
                earned,
                ox + host.width() - 10 - host.font().width(earned),
                oy + 34,
                0xB8A070,
                false);

        List<LedgerRow> rows = visibleRows();
        for (int i = 0; i < rows.size(); i++) drawRow(host, g, rows.get(i), oy + rowY(i));
        g.drawString(
                host.font(),
                Component.translatable(
                        "screen.equivalent_access.ledger.page", page + 1, pageCount()),
                ox + 70,
                oy + rowY(IncomeConstants.ROWS_PER_PAGE) + 11,
                0xA89870,
                false);
    }

    private static void drawRow(CodexHost host, GuiGraphics g, LedgerRow row, int y) {
        int ox = host.left();
        Optional.ofNullable(ResourceLocation.tryParse(row.icon()))
                .flatMap(BuiltInRegistries.ITEM::getOptional)
                .map(ItemStack::new)
                .ifPresent(icon -> g.renderItem(icon, ox + 10, y + 3));
        g.drawString(host.font(), row.name(), ox + 32, y + 2, 0xE8E0C8, false);
        g.drawString(
                host.font(),
                Component.translatable(
                        "screen.equivalent_access.ledger.row",
                        row.owned(),
                        Fmt.compactThousands(row.income())),
                ox + 32,
                y + 13,
                0xA89870,
                false);
    }

    private static int rowY(int index) {
        return IncomeConstants.FIRST_ROW_Y + index * IncomeConstants.ROW_HEIGHT;
    }

    private int pageCount() {
        int rows = state.map(s -> s.rows().size()).orElse(0);
        return Math.max(
                1, (rows + IncomeConstants.ROWS_PER_PAGE - 1) / IncomeConstants.ROWS_PER_PAGE);
    }

    private List<LedgerRow> visibleRows() {
        List<LedgerRow> rows = state.map(LedgerStatePayload::rows).orElse(List.of());
        int from = Math.min(rows.size(), page * IncomeConstants.ROWS_PER_PAGE);
        return rows.subList(from, Math.min(rows.size(), from + IncomeConstants.ROWS_PER_PAGE));
    }

    private void turn(int by) {
        page = Math.max(0, Math.min(pageCount() - 1, page + by));
        host.ifPresent(CodexHost::rebuild);
    }
}
