package com.equivalentaccess.features.income.client;

import com.equivalentaccess.features.income.integration.LedgerPayloads;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexPanel;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Estate tab: every generator with its price, how many you own and its income. Click a price to
 * buy one.
 */
public final class EstatePanel implements CodexPanel {
    private static final int ROW_H = 24, ROWS_PER_PAGE = 6, FIRST_ROW_Y = 50;

    private LedgerPayloads.State state;
    private int page;
    private int ticks;
    private final java.util.List<Button> buyButtons = new java.util.ArrayList<>();
    private final java.util.List<Long> buyCosts = new java.util.ArrayList<>();
    private CodexHost host;

    /**
     * Stores a fresh state. Returns true if the layout must be rebuilt (rows, owned counts or
     * prices changed).
     */
    public boolean update(LedgerPayloads.State state) {
        boolean structural = this.state == null || !this.state.rows().equals(state.rows());
        this.state = state;
        return structural;
    }

    @Override
    public void tick() {
        // poll the server twice a second so income, earnings and prices stay live while this tab is
        // open
        if (++ticks % 10 == 0) PacketDistributor.sendToServer(new LedgerPayloads.Request());
        if (host != null) {
            long emc = host.emc();
            for (int i = 0; i < buyButtons.size(); i++)
                buyButtons.get(i).active = emc >= buyCosts.get(i);
        }
    }

    private static String num(long v) {
        return NumberFormat.getIntegerInstance(Locale.US).format(v);
    }

    /**
     * 1,200 -> 1.2k, 80,000 -> 80k, 700,000 -> 700k, 2,200,000 -> 2.2M: keeps the row text short.
     */
    private static String compact(long v) {
        if (v >= 1_000_000_000L) return trim(v / 1e9) + "B";
        if (v >= 1_000_000L) return trim(v / 1e6) + "M";
        if (v >= 10_000L) return trim(v / 1e3) + "k";
        return num(v);
    }

    private static String trim(double d) {
        return d == Math.floor(d) ? String.valueOf((long) d) : String.format(Locale.US, "%.1f", d);
    }

    private int pageCount() {
        return state == null
                ? 1
                : Math.max(1, (state.rows().size() + ROWS_PER_PAGE - 1) / ROWS_PER_PAGE);
    }

    @Override
    public void onShow() {
        PacketDistributor.sendToServer(new LedgerPayloads.Request());
    }

    @Override
    public void init(CodexHost host) {
        this.host = host;
        buyButtons.clear();
        buyCosts.clear();
        if (state == null) return;
        page = Math.min(page, pageCount() - 1);
        List<LedgerPayloads.Row> rows = state.rows();
        for (int i = 0; i < ROWS_PER_PAGE; i++) {
            int idx = page * ROWS_PER_PAGE + i;
            if (idx >= rows.size()) break;
            LedgerPayloads.Row row = rows.get(idx);
            Button buy =
                    host.add(
                            Button.builder(
                                            Component.literal(num(row.cost())),
                                            b ->
                                                    PacketDistributor.sendToServer(
                                                            new LedgerPayloads.Buy(row.id())))
                                    .bounds(
                                            host.left() + host.width() - 96,
                                            host.top() + FIRST_ROW_Y + i * ROW_H + 2,
                                            86,
                                            18)
                                    .build());
            buy.active = host.emc() >= row.cost();
            buyButtons.add(buy);
            buyCosts.add(row.cost());
        }
        int by = host.top() + FIRST_ROW_Y + ROWS_PER_PAGE * ROW_H + 6;
        host.add(
                                Button.builder(
                                                Component.literal("<"),
                                                b -> {
                                                    page = Math.max(0, page - 1);
                                                    host.rebuild();
                                                })
                                        .bounds(host.left() + 10, by, 24, 18)
                                        .build())
                        .active =
                page > 0;
        host.add(
                                Button.builder(
                                                Component.literal(">"),
                                                b -> {
                                                    page = Math.min(pageCount() - 1, page + 1);
                                                    host.rebuild();
                                                })
                                        .bounds(host.left() + 38, by, 24, 18)
                                        .build())
                        .active =
                page < pageCount() - 1;
    }

    @Override
    public void render(CodexHost host, GuiGraphics g, int mx, int my, float pt) {
        int ox = host.left(), oy = host.top();
        g.drawString(
                host.font(),
                Component.translatable("screen.equivalent_access.ledger"),
                ox + 10,
                oy + 8,
                0xE8C060,
                false);
        if (state == null) {
            g.drawString(
                    host.font(),
                    Component.translatable("screen.equivalent_access.estate.loading"),
                    ox + 10,
                    oy + 30,
                    0xA89870,
                    false);
            return;
        }
        g.drawString(
                host.font(),
                Component.translatable("screen.equivalent_access.ledger.emc", num(host.emc())),
                ox + 10,
                oy + 22,
                0x5CC8E8,
                false);
        g.drawString(
                host.font(),
                Component.translatable(
                        "screen.equivalent_access.ledger.rate", num(state.ratePerMinute())),
                ox + 10,
                oy + 34,
                0xD8C898,
                false);
        Component earned =
                Component.translatable(
                        "screen.equivalent_access.ledger.earned", num(state.earned()));
        g.drawString(
                host.font(),
                earned,
                ox + host.width() - 10 - host.font().width(earned),
                oy + 34,
                0xB8A070,
                false);

        List<LedgerPayloads.Row> rows = state.rows();
        for (int i = 0; i < ROWS_PER_PAGE; i++) {
            int idx = page * ROWS_PER_PAGE + i;
            if (idx >= rows.size()) break;
            LedgerPayloads.Row row = rows.get(idx);
            int y = oy + FIRST_ROW_Y + i * ROW_H;
            ResourceLocation iconId = ResourceLocation.tryParse(row.icon());
            ItemStack icon =
                    iconId == null
                            ? ItemStack.EMPTY
                            : BuiltInRegistries.ITEM
                                    .getOptional(iconId)
                                    .map(ItemStack::new)
                                    .orElse(ItemStack.EMPTY);
            if (!icon.isEmpty()) g.renderItem(icon, ox + 10, y + 3);
            g.drawString(host.font(), row.name(), ox + 32, y + 2, 0xE8E0C8, false);
            g.drawString(
                    host.font(),
                    Component.translatable(
                            "screen.equivalent_access.ledger.row",
                            row.owned(),
                            compact(row.income())),
                    ox + 32,
                    y + 13,
                    0xA89870,
                    false);
        }
        g.drawString(
                host.font(),
                Component.translatable(
                        "screen.equivalent_access.ledger.page", page + 1, pageCount()),
                ox + 70,
                oy + FIRST_ROW_Y + ROWS_PER_PAGE * ROW_H + 11,
                0xA89870,
                false);
    }
}
