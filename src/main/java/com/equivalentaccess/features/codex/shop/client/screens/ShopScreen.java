package com.equivalentaccess.features.codex.shop.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.client.screens.CodexPanelScreen;
import com.equivalentaccess.features.codex.domain.calculators.PagesCalculator;
import com.equivalentaccess.features.codex.shop.client.calculators.RowWidthsCalculator;
import com.equivalentaccess.features.codex.shop.client.states.RowStatusState;
import com.equivalentaccess.features.codex.shop.game.payloads.ShopBuyPayload;
import com.equivalentaccess.features.codex.shop.game.payloads.ShopCategoryPayload;
import com.equivalentaccess.features.codex.shop.game.payloads.ShopEntryPayload;
import com.equivalentaccess.features.codex.shop.game.payloads.ShopRequestPayload;
import com.equivalentaccess.features.codex.shop.game.payloads.ShopStatePayload;
import com.equivalentaccess.features.economy.money.domain.formatters.CoinTextFormatter;
import com.equivalentaccess.features.economy.money.domain.formatters.CoinsFormatter;
import com.equivalentaccess.features.economy.money.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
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

/** A shop tab: categories across the top, the selected category's entries below. */
public final class ShopScreen implements CodexPanelScreen {
    /** The shop shown. */
    private final String shopId;

    /** The shop as the server last sent it. */
    private Optional<ShopStatePayload> state = Optional.empty();

    /** The window the panel is in. */
    private Optional<CodexHostScreen> host = Optional.empty();

    /** The category picked. */
    private Optional<String> category = Optional.empty();

    /** The page of entries shown. */
    private int page;

    /** Client ticks counted between refreshes. */
    private int ticks;

    /** The buy buttons of the shown entries. */
    private final List<Button> buttons = new ArrayList<>();

    /** The entries of the picked category. */
    private final List<ShopEntryPayload> shown = new ArrayList<>();

    /** The tab of one shop. */
    public ShopScreen(String shopId) {
        this.shopId = shopId;
    }

    /** Stores a fresh state; true if the layout must be rebuilt. */
    public boolean update(ShopStatePayload fresh) {
        boolean structural = state.map(old -> changed(old.entries(), fresh.entries())).orElse(true);
        state = Optional.of(fresh);
        if (category.isEmpty() && !fresh.categories().isEmpty()) {
            category = Optional.of(fresh.categories().get(0).id());
        }
        return structural;
    }

    /** Asks for the state as soon as the tab is shown. */
    @Override
    public void onShow() {
        PacketDistributor.sendToServer(new ShopRequestPayload(shopId));
    }

    /** Asks for the state once a second and keeps the buttons in step with the player's balance. */
    @Override
    public void tick() {
        if (++ticks % 20 == 0) PacketDistributor.sendToServer(new ShopRequestPayload(shopId));
        host.ifPresent(current -> {
            long balance = current.balance();
            for (int i = 0; i < buttons.size(); i++) {
                ShopEntryPayload e = shown.get(page * Constants.Shop.ROWS_PER_PAGE + i);
                buttons.get(i).active = canBuy(e, balance);
            }
        });
    }

    /** Builds one button per visible entry and the page arrows. */
    @Override
    public void init(CodexHostScreen host) {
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
        int by = host.top() + rowY(Constants.Shop.ROWS_PER_PAGE) + 4;
        host.add(
                                Button.builder(Component.literal("<"), b -> turn(-1))
                                        .bounds(host.left() + Constants.Shop.MARGIN, by, 22, 16)
                                        .build())
                        .active =
                page > 0;
        host.add(
                                Button.builder(Component.literal(">"), b -> turn(1))
                                        .bounds(
                                                host.left() + Constants.Shop.MARGIN + 26,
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
        List<ShopCategoryPayload> categories = state.get().categories();
        for (int i = 0; i < categories.size(); i++) {
            int x = categoryLeft(host.get(), i, categories.size());
            int y = host.get().top() + Constants.Shop.CATEGORY_Y;
            if (mx >= x
                    && mx < x + categoryWidth(host.get(), categories.size())
                    && my >= y
                    && my < y + Constants.Shop.CATEGORY_HEIGHT) {
                category = Optional.of(categories.get(i).id());
                page = 0;
                host.get().play(Constants.Codex.PAGE_SOUND);
                host.get().rebuild();
                return true;
            }
        }
        return false;
    }

    /** The width of one category button. */
    private static int categoryWidth(CodexHostScreen host, int count) {
        return (host.width() - 2 * Constants.Shop.MARGIN) / Math.max(1, count);
    }

    /** The left edge of one category button. */
    private static int categoryLeft(CodexHostScreen host, int index, int count) {
        return host.left() + Constants.Shop.MARGIN + index * categoryWidth(host, count);
    }

    /** Draws the header, the categories, the rows and the tooltip of the row under the mouse. */
    @Override
    public void render(CodexHostScreen host, GuiGraphics g, int mx, int my, float pt) {
        int ox = host.left();
        int oy = host.top();
        Component title = Component.literal(state.map(ShopStatePayload::title).orElse("..."));
        g.drawString(
                host.font(),
                title,
                ox + Constants.Shop.MARGIN,
                oy + 6,
                host.theme().title(),
                false);
        Component balance = CoinLabelsFormatter.component(host.balance());
        g.drawString(
                host.font(),
                balance,
                ox + host.width() - Constants.Shop.MARGIN - host.font().width(balance),
                oy + 6,
                host.theme().balance(),
                false);
        if (state.isEmpty()) {
            g.drawString(
                    host.font(),
                    "Opening...",
                    ox + Constants.Shop.MARGIN,
                    oy + 30,
                    host.theme().muted(),
                    false);
            return;
        }
        drawCategories(host, g, state.get().categories());
        Optional<ShopEntryPayload> hovered = Optional.empty();
        List<ShopEntryPayload> rows = visible();
        for (int i = 0; i < rows.size(); i++) {
            int y = oy + rowY(i);
            drawRow(host, g, rows.get(i), y);
            if (isLocked(rows.get(i))) padlock(host, g, y);
            if (mx >= ox + Constants.Shop.MARGIN
                    && mx
                            < ox
                                    + host.width()
                                    - Constants.Shop.MARGIN
                                    - RowWidthsCalculator.button(isLocked(rows.get(i)))
                    && my >= y
                    && my < y + Constants.Shop.ROW_HEIGHT) {
                hovered = Optional.of(rows.get(i));
            }
        }
        g.drawString(
                host.font(),
                Component.literal("Page " + (page + 1) + " / " + pageCount()),
                ox + Constants.Shop.MARGIN + 56,
                oy + rowY(Constants.Shop.ROWS_PER_PAGE) + 8,
                host.theme().muted(),
                false);
        hovered.ifPresent(e -> drawTooltip(host, g, e, mx, my));
    }

    /** Draws the category buttons. */
    private void drawCategories(
            CodexHostScreen host, GuiGraphics g, List<ShopCategoryPayload> categories) {
        int width = categoryWidth(host, categories.size());
        int y = host.top() + Constants.Shop.CATEGORY_Y;
        for (int i = 0; i < categories.size(); i++) {
            ShopCategoryPayload c = categories.get(i);
            int x = categoryLeft(host, i, categories.size());
            boolean selected = category.filter(c.id()::equals).isPresent();
            if (selected) {
                g.fill(
                        x,
                        y,
                        x + width - 1,
                        y + Constants.Shop.CATEGORY_HEIGHT,
                        host.theme().selection());
            }
            String name = host.font().plainSubstrByWidth(c.name(), width - 4);
            g.drawString(
                    host.font(),
                    name,
                    x + 2,
                    y + 3,
                    selected ? host.theme().title() : host.theme().muted(),
                    false);
        }
    }

    /** Draws one entry's row. */
    private static void drawRow(CodexHostScreen host, GuiGraphics g, ShopEntryPayload e, int y) {
        int x = host.left() + Constants.Shop.MARGIN;
        RowStatusState status = statusOf(e);
        boolean dim = status.tone() == Enums.RowTone.LOCKED;
        int textWidth = RowWidthsCalculator.text(host.width(), dim);
        g.renderItem(e.stack(), x, y + 6);
        String name = e.name().orElseGet(() -> e.stack().getHoverName().getString());
        g.drawString(
                host.font(),
                host.font().plainSubstrByWidth(name, textWidth),
                x + 20,
                y + 5,
                dim ? host.theme().disabled() : host.theme().text(),
                false);
        int lineColor =
                switch (status.tone()) {
                    case LOCKED -> host.theme().bad();
                    case DONE -> host.theme().good();
                    case NORMAL -> host.theme().muted();
                };
        g.drawString(
                host.font(),
                host.font().plainSubstrByWidth(status.line(), textWidth),
                x + 20,
                y + 16,
                lineColor,
                false);
    }

    /** Shows what an entry is and what it needs. */
    private static void drawTooltip(
            CodexHostScreen host, GuiGraphics g, ShopEntryPayload e, int mx, int my) {
        List<Component> lines =
                new ArrayList<>(Screen.getTooltipFromItem(Minecraft.getInstance(), e.stack()));
        e.details().forEach(d -> lines.add(Component.literal(d)));
        if (!e.owned()) e.lock().ifPresent(lock -> lines.add(Component.literal(coins(lock))));
        g.renderComponentTooltip(host.font(), lines, mx, my);
    }

    /** The buy button of one entry. */
    private Button button(CodexHostScreen host, ShopEntryPayload e, int index) {
        boolean locked = isLocked(e);
        int width = RowWidthsCalculator.button(locked);
        Button button =
                host.add(
                        Button.builder(
                                        // the padlock drawn over it says locked
                                        Component.literal(locked ? "" : statusOf(e).button()),
                                        x ->
                                                PacketDistributor.sendToServer(
                                                        new ShopBuyPayload(shopId, e.id())))
                                .bounds(
                                        host.left() + host.width() - Constants.Shop.MARGIN - width,
                                        host.top() + rowY(index) + 3,
                                        width,
                                        20)
                                .build());
        if (e.lock().isPresent() && !e.owned()) {
            button.setTooltip(Tooltip.create(Component.literal(coins(e.lock().get()))));
        } else if (!e.owned() && !soldOut(e)) {
            button.setTooltip(Tooltip.create(CoinLabelsFormatter.component(e.price())));
        }
        button.active = canBuy(e, host.balance());
        return button;
    }

    /** Whether the entry still has a condition to meet. */
    private static boolean isLocked(ShopEntryPayload e) {
        return statusOf(e).tone() == Enums.RowTone.LOCKED;
    }

    /** Drawn after the widgets, so that it sits on the row's button. */
    private static void padlock(CodexHostScreen host, GuiGraphics g, int rowTop) {
        int x = host.left() + host.width() - Constants.Shop.MARGIN;
        g.blitSprite(
                ModIdFormatter.id("codex/lock"),
                x - Constants.Shop.LOCKED_BUTTON_WIDTH + 7,
                rowTop + 9,
                6,
                8);
    }

    /** Whether the server's list differs from the one shown. */
    private static boolean changed(List<ShopEntryPayload> old, List<ShopEntryPayload> fresh) {
        if (old.size() != fresh.size()) return true;
        for (int i = 0; i < fresh.size(); i++) {
            if (!fresh.get(i).sameView(old.get(i))) return true;
        }
        return false;
    }

    /** Whether the player could buy it now. */
    private static boolean canBuy(ShopEntryPayload e, long balance) {
        return !e.owned() && e.lock().isEmpty() && !soldOut(e) && balance >= e.price();
    }

    /** How the row looks: done, locked or open. */
    private static RowStatusState statusOf(ShopEntryPayload e) {
        return RowStatusState.of(
                e.owned() || soldOut(e),
                e.teaches(),
                e.lockBrief().map(ShopScreen::coins),
                e.note().map(ShopScreen::coins),
                CoinsFormatter.split(e.price(), CoinLabelsFormatter.formats()));
    }

    /** Writes the coin amounts the server left as marks. */
    private static String coins(String text) {
        return CoinTextFormatter.expand(text, CoinLabelsFormatter.formats());
    }

    /** Whether its purchase limit is reached. */
    private static boolean soldOut(ShopEntryPayload e) {
        return e.limit() > 0 && e.bought() >= e.limit();
    }

    /** The top of a row. */
    private static int rowY(int index) {
        return Constants.Shop.TOP_Y + index * Constants.Shop.ROW_HEIGHT;
    }

    /** How many pages the entries fill. */
    private int pageCount() {
        return PagesCalculator.count(shown.size(), Constants.Shop.ROWS_PER_PAGE);
    }

    /** The entries of the page shown. */
    private List<ShopEntryPayload> visible() {
        return PagesCalculator.visible(shown, page, Constants.Shop.ROWS_PER_PAGE);
    }

    /** Turns the page and rebuilds the buttons. */
    private void turn(int by) {
        page = PagesCalculator.clamp(page + by, shown.size(), Constants.Shop.ROWS_PER_PAGE);
        host.ifPresent(CodexHostScreen::rebuild);
    }
}
