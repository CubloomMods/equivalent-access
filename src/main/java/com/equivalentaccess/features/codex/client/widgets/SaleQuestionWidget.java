package com.equivalentaccess.features.codex.client.widgets;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.game.payloads.ConfirmSalePayload;
import com.equivalentaccess.features.codex.game.services.IconsService;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The question drawn over the Codex before a sale that loses something for good. */
public final class SaleQuestionWidget {
    /** The dialog's width in pixels. */
    private static final int WIDTH = 172;

    /** The width of each of its two buttons. */
    private static final int BUTTON_WIDTH = 68;

    /** The height of each button. */
    private static final int BUTTON_HEIGHT = 16;

    /** The dialog's left edge, as last drawn. */
    private int left;

    /** The top of the buttons, as last drawn. */
    private int buttonsTop;

    /** Draws the question centred in the window. */
    public void render(
            CodexHostScreen host, GuiGraphics g, ConfirmSalePayload sale, int mx, int my) {
        List<Component> lines = lines(sale);
        int height = lines.size() * 11 + BUTTON_HEIGHT + 24;
        left = host.left() + (host.width() - WIDTH) / 2;
        int top = host.top() + (host.height() - height) / 2;
        buttonsTop = top + height - BUTTON_HEIGHT - 8;
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        g.blitSprite(ModIdFormatter.id("codex/panel"), left, top, WIDTH, height);
        for (int i = 0; i < lines.size(); i++) {
            // no shadow: dark words on the page smear under one
            g.drawString(
                    host.font(),
                    lines.get(i),
                    left + (WIDTH - host.font().width(lines.get(i))) / 2,
                    top + 9 + i * 11,
                    i == 0 ? host.theme().title() : host.theme().text(),
                    false);
        }
        button(host, g, "screen.equivalent_access.keep", keepLeft(), mx, my);
        String sell = sale.unchecked() ? "sell_anyway" : "sell_it";
        button(host, g, "screen.equivalent_access." + sell, sellLeft(), mx, my);
        g.pose().popPose();
    }

    /** True to sell, false to keep, empty when neither button was clicked. */
    public Optional<Boolean> answerAt(double mx, double my) {
        if (my < buttonsTop || my >= buttonsTop + BUTTON_HEIGHT) return Optional.empty();
        if (mx >= keepLeft() && mx < keepLeft() + BUTTON_WIDTH) return Optional.of(false);
        if (mx >= sellLeft() && mx < sellLeft() + BUTTON_WIDTH) return Optional.of(true);
        return Optional.empty();
    }

    /** The left edge of the button that keeps the item. */
    private int keepLeft() {
        return left + 14;
    }

    /** The left edge of the button that sells it. */
    private int sellLeft() {
        return left + WIDTH - 14 - BUTTON_WIDTH;
    }

    /** Draws one button, lit under the mouse. */
    private void button(CodexHostScreen host, GuiGraphics g, String key, int x, int mx, int my) {
        boolean hover =
                mx >= x
                        && mx < x + BUTTON_WIDTH
                        && my >= buttonsTop
                        && my < buttonsTop + BUTTON_HEIGHT;
        g.blitSprite(
                ModIdFormatter.id(hover ? "codex/tab_selected" : "codex/tab"),
                x,
                buttonsTop,
                BUTTON_WIDTH,
                BUTTON_HEIGHT);
        Component label = Component.translatable(key);
        g.drawString(
                host.font(),
                label,
                x + (BUTTON_WIDTH - host.font().width(label)) / 2,
                buttonsTop + 4,
                hover ? host.theme().selectedTabText() : host.theme().tabText(),
                false);
    }

    /** What the sale would lose, one line per reason. */
    private static List<Component> lines(ConfirmSalePayload sale) {
        List<Component> lines = new ArrayList<>();
        if (sale.noBuyBack()) {
            lines.add(Component.translatable("screen.equivalent_access.confirm_no_buy_back"));
        }
        if (sale.unchecked()) {
            lines.add(Component.translatable("screen.equivalent_access.confirm_unchecked"));
            lines.add(Component.translatable("screen.equivalent_access.confirm_destroyed"));
        } else if (!sale.contents().isEmpty()) {
            lines.add(Component.translatable("screen.equivalent_access.confirm_filled"));
        } else {
            String key = sale.noBuyBack() ? "confirm_sell" : "confirm_altered";
            lines.add(Component.translatable("screen.equivalent_access." + key));
        }
        lines.add(item(sale.itemId(), sale.count()));
        sale.contents().stream()
                .limit(Constants.Codex.LISTED_CONTENTS)
                .forEach(c -> lines.add(item(c.itemId(), c.count())));
        int more = sale.contents().size() - Constants.Codex.LISTED_CONTENTS;
        if (more > 0) {
            lines.add(Component.translatable("screen.equivalent_access.and_more", more));
        }
        lines.add(
                Component.translatable(
                        "screen.equivalent_access.you_get",
                        CoinLabelsFormatter.component(sale.total())));
        return lines;
    }

    /** An item's name with how many there are. */
    private static Component item(String itemId, int count) {
        Component name =
                IconsService.of(itemId)
                        .<Component>map(ItemStack::getHoverName)
                        .orElse(Component.literal(itemId));
        return Component.translatable("screen.equivalent_access.times", count, name);
    }
}
