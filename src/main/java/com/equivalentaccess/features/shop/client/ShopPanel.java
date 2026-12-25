package com.equivalentaccess.features.shop.client;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.constants.ShopConstants;
import com.equivalentaccess.features.shop.integration.ShopBuyPayload;
import com.equivalentaccess.features.shop.integration.ShopCategoryPayload;
import com.equivalentaccess.features.shop.integration.ShopEntryPayload;
import com.equivalentaccess.features.shop.integration.ShopRequestPayload;
import com.equivalentaccess.features.shop.integration.ShopStatePayload;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexPanel;
import com.equivalentaccess.shared.codex.Fmt;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** A shop tab: categories on the left, the selected category's entries on the right. */
final class ShopPanel implements CodexPanel {
    private final String shopId;
    private Optional<ShopStatePayload> state = Optional.empty();
    private Optional<CodexHost> host = Optional.empty();
    private String category = "";
    private int page;
    private int ticks;
    private final List<Button> buttons = new ArrayList<>();
    private final List<ShopEntryPayload> shown = new ArrayList<>();

    /** The tab of one shop. */
    ShopPanel(String shopId) {
        this.shopId = shopId;
    }

    /** Stores a fresh state; true if the layout must be rebuilt. */
    boolean update(ShopStatePayload fresh) {
        boolean structural = state.map(old -> changed(old.entries(), fresh.entries())).orElse(true);
        state = Optional.of(fresh);
        if (category.isEmpty() && !fresh.categories().isEmpty()) {
            category = fresh.categories().get(0).id();
        }
        return structural;
    }

    /** Asks for the state as soon as the tab is shown. */
    @Override
    public void onShow() {
        PacketDistributor.sendToServer(new ShopRequestPayload(shopId));
    }

    /** Asks for the state once a second and keeps the buttons in step with the player's EMC. */
    @Override
    public void tick() {
        if (++ticks % 20 == 0) PacketDistributor.sendToServer(new ShopRequestPayload(shopId));
        host.ifPresent(current -> {
            long emc = current.emc();
            for (int i = 0; i < buttons.size(); i++) {
                ShopEntryPayload e = shown.get(page * ShopConstants.ROWS_PER_PAGE + i);
                buttons.get(i).active = canBuy(e, emc);
            }
        });
    }

    /** Builds one button per visible entry and the page arrows. */
    @Override
    public void init(CodexHost host) {
        this.host = Optional.of(host);
        buttons.clear();
        shown.clear();
        if (state.isEmpty()) return;
        for (ShopEntryPayload e : state.get().entries()) {
            if (e.category().equals(category)) shown.add(e);
        }
        page = Math.min(page, pageCount() - 1);
        List<ShopEntryPayload> rows = visible();
        for (int i = 0; i < rows.size(); i++) buttons.add(button(host, rows.get(i), i));
        int by = host.top() + rowY(ShopConstants.ROWS_PER_PAGE) + 4;
        host.add(
                                Button.builder(Component.literal("<"), b -> turn(-1))
                                        .bounds(host.left() + ShopConstants.ENTRY_X, by, 22, 16)
                                        .build())
                        .active =
                page > 0;
        host.add(
                                Button.builder(Component.literal(">"), b -> turn(1))
                                        .bounds(
                                                host.left() + ShopConstants.ENTRY_X + 26,
                                                by,
                                                22,
                                                16)
                                        .build())
                        .active =
                page < pageCount() - 1;
    }

    /** A click on a category selects it. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (state.isEmpty() || host.isEmpty() || button != 0) return false;
        int ox = host.get().left();
        int oy = host.get().top();
        List<ShopCategoryPayload> categories = state.get().categories();
        for (int i = 0; i < categories.size(); i++) {
            int y = oy + ShopConstants.TOP_Y + i * ShopConstants.CATEGORY_HEIGHT;
            if (mx >= ox + ShopConstants.CATEGORY_X
                    && mx < ox + ShopConstants.CATEGORY_X + ShopConstants.CATEGORY_WIDTH
                    && my >= y
                    && my < y + ShopConstants.CATEGORY_HEIGHT) {
                category = categories.get(i).id();
                page = 0;
                host.get().rebuild();
                return true;
            }
        }
        return false;
    }

    /** Draws the header, the categories, the rows and the tooltip of the row under the mouse. */
    @Override
    public void render(CodexHost host, GuiGraphics g, int mx, int my, float pt) {
        int ox = host.left();
        int oy = host.top();
        Component title = Component.literal(state.map(ShopStatePayload::title).orElse("..."));
        g.drawString(host.font(), title, ox + 10, oy + 8, 0xE8C060, false);
        Component emc = Component.literal("EMC: " + Fmt.full(host.emc()));
        g.drawString(
                host.font(),
                emc,
                ox + host.width() - 10 - host.font().width(emc),
                oy + 8,
                0x5CC8E8,
                false);
        if (state.isEmpty()) {
            g.drawString(host.font(), "Opening...", ox + 10, oy + 30, 0xA89870, false);
            return;
        }
        drawCategories(host, g, state.get().categories());
        g.fill(
                ox + ShopConstants.ENTRY_X - 4,
                oy + ShopConstants.TOP_Y,
                ox + ShopConstants.ENTRY_X - 3,
                oy + rowY(ShopConstants.ROWS_PER_PAGE),
                0xFF5A4020);
        Optional<ShopEntryPayload> hovered = Optional.empty();
        List<ShopEntryPayload> rows = visible();
        for (int i = 0; i < rows.size(); i++) {
            int y = oy + rowY(i);
            drawRow(host, g, rows.get(i), y);
            if (mx >= ox + ShopConstants.ENTRY_X
                    && mx < ox + ShopConstants.ENTRY_X + 90
                    && my >= y
                    && my < y + ShopConstants.ROW_HEIGHT) {
                hovered = Optional.of(rows.get(i));
            }
        }
        g.drawString(
                host.font(),
                Component.literal("Page " + (page + 1) + " / " + pageCount()),
                ox + ShopConstants.ENTRY_X + 56,
                oy + rowY(ShopConstants.ROWS_PER_PAGE) + 8,
                0xA89870,
                false);
        hovered.ifPresent(e -> drawTooltip(host, g, e, mx, my));
    }

    private void drawCategories(
            CodexHost host, GuiGraphics g, List<ShopCategoryPayload> categories) {
        int x = host.left() + ShopConstants.CATEGORY_X;
        for (int i = 0; i < categories.size(); i++) {
            ShopCategoryPayload c = categories.get(i);
            int y = host.top() + ShopConstants.TOP_Y + i * ShopConstants.CATEGORY_HEIGHT;
            boolean selected = c.id().equals(category);
            if (selected) {
                g.fill(
                        x - 2,
                        y,
                        x + ShopConstants.CATEGORY_WIDTH,
                        y + ShopConstants.CATEGORY_HEIGHT - 1,
                        0xFF503018);
            }
            String name =
                    host.font().plainSubstrByWidth(c.name(), ShopConstants.CATEGORY_WIDTH - 4);
            g.drawString(host.font(), name, x + 2, y + 3, selected ? 0xE8C060 : 0xA89870, false);
        }
    }

    private static void drawRow(CodexHost host, GuiGraphics g, ShopEntryPayload e, int y) {
        int x = host.left() + ShopConstants.ENTRY_X;
        RowStatus status = statusOf(e);
        boolean dim = status.tone() == Enums.RowTone.LOCKED;
        int textWidth = host.width() - ShopConstants.ENTRY_X - 20 - 84; // room left of the button
        g.renderItem(e.stack(), x, y + 6);
        String name = e.name().isEmpty() ? e.stack().getHoverName().getString() : e.name();
        g.drawString(
                host.font(),
                host.font().plainSubstrByWidth(name, textWidth),
                x + 20,
                y + 5,
                dim ? 0x806850 : 0xE8E0C8,
                false);
        int lineColor =
                switch (status.tone()) {
                    case LOCKED -> 0xC87860;
                    case DONE -> 0x78C878;
                    case NORMAL -> 0xA89870;
                };
        g.drawString(
                host.font(),
                host.font().plainSubstrByWidth(status.line(), textWidth),
                x + 20,
                y + 16,
                lineColor,
                false);
    }

    private static void drawTooltip(
            CodexHost host, GuiGraphics g, ShopEntryPayload e, int mx, int my) {
        List<Component> lines =
                new ArrayList<>(Screen.getTooltipFromItem(Minecraft.getInstance(), e.stack()));
        e.details().forEach(d -> lines.add(Component.literal(d)));
        if (!e.lock().isEmpty() && !e.owned()) lines.add(Component.literal(e.lock()));
        g.renderComponentTooltip(host.font(), lines, mx, my);
    }

    private Button button(CodexHost host, ShopEntryPayload e, int index) {
        Button button =
                host.add(
                        Button.builder(
                                        Component.literal(statusOf(e).button()),
                                        x ->
                                                PacketDistributor.sendToServer(
                                                        new ShopBuyPayload(shopId, e.id())))
                                .bounds(
                                        host.left() + host.width() - 76,
                                        host.top() + rowY(index) + 3,
                                        66,
                                        20)
                                .build());
        if (!e.lock().isEmpty() && !e.owned()) {
            button.setTooltip(Tooltip.create(Component.literal(e.lock())));
        } else if (!e.owned() && !soldOut(e)) {
            button.setTooltip(Tooltip.create(Component.literal(Fmt.full(e.price()) + " EMC")));
        }
        button.active = canBuy(e, host.emc());
        return button;
    }

    private static boolean changed(List<ShopEntryPayload> old, List<ShopEntryPayload> fresh) {
        if (old.size() != fresh.size()) return true;
        for (int i = 0; i < fresh.size(); i++) {
            if (!fresh.get(i).sameView(old.get(i))) return true;
        }
        return false;
    }

    private static boolean canBuy(ShopEntryPayload e, long emc) {
        return !e.owned() && e.lock().isEmpty() && !soldOut(e) && emc >= e.price();
    }

    private static RowStatus statusOf(ShopEntryPayload e) {
        return RowStatus.of(
                e.owned() || soldOut(e),
                e.teaches(),
                e.lockBrief(),
                e.note(),
                Fmt.compact(e.price()));
    }

    private static boolean soldOut(ShopEntryPayload e) {
        return e.limit() > 0 && e.bought() >= e.limit();
    }

    private static int rowY(int index) {
        return ShopConstants.TOP_Y + index * ShopConstants.ROW_HEIGHT;
    }

    private int pageCount() {
        return Math.max(
                1, (shown.size() + ShopConstants.ROWS_PER_PAGE - 1) / ShopConstants.ROWS_PER_PAGE);
    }

    private List<ShopEntryPayload> visible() {
        int from = Math.min(shown.size(), page * ShopConstants.ROWS_PER_PAGE);
        return shown.subList(from, Math.min(shown.size(), from + ShopConstants.ROWS_PER_PAGE));
    }

    private void turn(int by) {
        page = Math.max(0, Math.min(pageCount() - 1, page + by));
        host.ifPresent(CodexHost::rebuild);
    }
}
