package com.equivalentaccess.features.shop.client;

import com.equivalentaccess.features.shop.integration.ShopPayloads;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexPanel;
import com.equivalentaccess.shared.codex.Fmt;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * A shop tab: categories on the left, the selected category's entries on the right, a buy button
 * per row.
 */
final class ShopPanel implements CodexPanel {
    private static final int ROW_H = 28,
            ROWS = 6,
            TOP_Y = 26,
            CAT_X = 10,
            CAT_W = 64,
            CAT_H = 15,
            ENTRY_X = 80;

    private final String shopId;
    private ShopPayloads.State state;
    private String category = "";
    private int page, ticks;
    private final List<Button> buttons = new ArrayList<>();
    private final List<ShopPayloads.Entry> shown = new ArrayList<>();
    private CodexHost host;

    ShopPanel(String shopId) {
        this.shopId = shopId;
    }

    /** Returns true if the layout must be rebuilt. */
    boolean update(ShopPayloads.State fresh) {
        boolean structural = state == null || state.entries().size() != fresh.entries().size();
        if (!structural) {
            for (int i = 0; i < fresh.entries().size(); i++) {
                if (!fresh.entries().get(i).sameView(state.entries().get(i))) {
                    structural = true;
                    break;
                }
            }
        }
        state = fresh;
        if (category.isEmpty() && !fresh.categories().isEmpty())
            category = fresh.categories().get(0).id();
        return structural;
    }

    @Override
    public void onShow() {
        PacketDistributor.sendToServer(new ShopPayloads.Request(shopId));
    }

    @Override
    public void tick() {
        if (++ticks % 20 == 0) PacketDistributor.sendToServer(new ShopPayloads.Request(shopId));
        if (host != null) {
            long emc = host.emc();
            for (int i = 0; i < buttons.size(); i++) {
                ShopPayloads.Entry e = shown.get(page * ROWS + i);
                buttons.get(i).active =
                        !e.owned() && e.lock().isEmpty() && !soldOut(e) && emc >= e.price();
            }
        }
    }

    private static RowStatus statusOf(ShopPayloads.Entry e) {
        return RowStatus.of(
                e.owned() || soldOut(e),
                e.teaches(),
                e.lockBrief(),
                e.note(),
                Fmt.compact(e.price()));
    }

    private static boolean soldOut(ShopPayloads.Entry e) {
        return e.limit() > 0 && e.bought() >= e.limit();
    }

    private List<ShopPayloads.Entry> inCategory() {
        List<ShopPayloads.Entry> out = new ArrayList<>();
        if (state != null)
            for (ShopPayloads.Entry e : state.entries())
                if (e.category().equals(category)) out.add(e);
        return out;
    }

    private int pageCount() {
        return Math.max(1, (shown.size() + ROWS - 1) / ROWS);
    }

    @Override
    public void init(CodexHost host) {
        this.host = host;
        buttons.clear();
        shown.clear();
        if (state == null) return;
        shown.addAll(inCategory());
        page = Math.min(page, pageCount() - 1);
        for (int i = 0; i < ROWS; i++) {
            int idx = page * ROWS + i;
            if (idx >= shown.size()) break;
            ShopPayloads.Entry e = shown.get(idx);
            RowStatus status = statusOf(e);
            String label = status.button();
            Button b =
                    host.add(
                            Button.builder(
                                            Component.literal(label),
                                            x ->
                                                    PacketDistributor.sendToServer(
                                                            new ShopPayloads.Buy(shopId, e.id())))
                                    .bounds(
                                            host.left() + host.width() - 76,
                                            host.top() + TOP_Y + i * ROW_H + 3,
                                            66,
                                            20)
                                    .build());
            if (!e.lock().isEmpty() && !e.owned())
                b.setTooltip(Tooltip.create(Component.literal(e.lock())));
            else if (!e.owned() && !soldOut(e))
                b.setTooltip(Tooltip.create(Component.literal(Fmt.full(e.price()) + " EMC")));
            b.active = !e.owned() && e.lock().isEmpty() && !soldOut(e) && host.emc() >= e.price();
            buttons.add(b);
        }
        int by = host.top() + TOP_Y + ROWS * ROW_H + 4;
        host.add(
                                Button.builder(
                                                Component.literal("<"),
                                                b -> {
                                                    page = Math.max(0, page - 1);
                                                    host.rebuild();
                                                })
                                        .bounds(host.left() + ENTRY_X, by, 22, 16)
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
                                        .bounds(host.left() + ENTRY_X + 26, by, 22, 16)
                                        .build())
                        .active =
                page < pageCount() - 1;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (state == null || button != 0) return false;
        int ox = host.left(), oy = host.top();
        for (int i = 0; i < state.categories().size(); i++) {
            int y = oy + TOP_Y + i * CAT_H;
            if (mx >= ox + CAT_X && mx < ox + CAT_X + CAT_W && my >= y && my < y + CAT_H) {
                category = state.categories().get(i).id();
                page = 0;
                host.rebuild();
                return true;
            }
        }
        return false;
    }

    @Override
    public void render(CodexHost host, GuiGraphics g, int mx, int my, float pt) {
        int ox = host.left(), oy = host.top();
        g.drawString(
                host.font(),
                state == null ? Component.literal("...") : Component.literal(state.title()),
                ox + 10,
                oy + 8,
                0xE8C060,
                false);
        Component emc = Component.literal("EMC: " + Fmt.full(host.emc()));
        g.drawString(
                host.font(),
                emc,
                ox + host.width() - 10 - host.font().width(emc),
                oy + 8,
                0x5CC8E8,
                false);
        if (state == null) {
            g.drawString(host.font(), "Opening...", ox + 10, oy + 30, 0xA89870, false);
            return;
        }
        for (int i = 0; i < state.categories().size(); i++) {
            ShopPayloads.Category c = state.categories().get(i);
            int y = oy + TOP_Y + i * CAT_H;
            boolean selected = c.id().equals(category);
            if (selected) g.fill(ox + CAT_X - 2, y, ox + CAT_X + CAT_W, y + CAT_H - 1, 0xFF503018);
            g.drawString(
                    host.font(),
                    host.font().plainSubstrByWidth(c.name(), CAT_W - 4),
                    ox + CAT_X + 2,
                    y + 3,
                    selected ? 0xE8C060 : 0xA89870,
                    false);
        }
        g.fill(
                ox + ENTRY_X - 4,
                oy + TOP_Y,
                ox + ENTRY_X - 3,
                oy + TOP_Y + ROWS * ROW_H,
                0xFF5A4020);

        ItemStack hovered = ItemStack.EMPTY;
        ShopPayloads.Entry hoveredEntry = null;
        for (int i = 0; i < ROWS; i++) {
            int idx = page * ROWS + i;
            if (idx >= shown.size()) break;
            ShopPayloads.Entry e = shown.get(idx);
            int y = oy + TOP_Y + i * ROW_H;
            RowStatus status = statusOf(e);
            boolean dim = status.tone() == RowStatus.Tone.LOCKED;
            int textWidth = host.width() - ENTRY_X - 20 - 84; // room left of the buy button
            g.renderItem(e.stack(), ox + ENTRY_X, y + 6);
            String name = e.name().isEmpty() ? e.stack().getHoverName().getString() : e.name();
            g.drawString(
                    host.font(),
                    host.font().plainSubstrByWidth(name, textWidth),
                    ox + ENTRY_X + 20,
                    y + 5,
                    dim ? 0x806850 : 0xE8E0C8,
                    false);
            int lineColor =
                    switch (status.tone()) {
                        case LOCKED -> 0xC87860;
                        case DONE -> 0x78C878;
                        default -> 0xA89870;
                    };
            g.drawString(
                    host.font(),
                    host.font().plainSubstrByWidth(status.line(), textWidth),
                    ox + ENTRY_X + 20,
                    y + 16,
                    lineColor,
                    false);
            if (mx >= ox + ENTRY_X && mx < ox + ENTRY_X + 90 && my >= y && my < y + ROW_H) {
                hovered = e.stack();
                hoveredEntry = e;
            }
        }
        g.drawString(
                host.font(),
                Component.literal("Page " + (page + 1) + " / " + pageCount()),
                ox + ENTRY_X + 56,
                oy + TOP_Y + ROWS * ROW_H + 8,
                0xA89870,
                false);
        if (!hovered.isEmpty()) {
            List<Component> lines =
                    new ArrayList<>(
                            net.minecraft.client.gui.screens.Screen.getTooltipFromItem(
                                    net.minecraft.client.Minecraft.getInstance(), hovered));
            if (hoveredEntry != null) {
                hoveredEntry.details().forEach(d -> lines.add(Component.literal(d)));
                if (!hoveredEntry.lock().isEmpty() && !hoveredEntry.owned())
                    lines.add(Component.literal(hoveredEntry.lock()));
            }
            g.renderComponentTooltip(host.font(), lines, mx, my);
        }
    }
}
