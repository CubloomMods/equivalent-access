package com.equivalentaccess.features.income.client;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.domain.EstateView;
import com.equivalentaccess.features.income.domain.Span;
import com.equivalentaccess.features.income.integration.EstateRow;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.Icons;
import com.equivalentaccess.shared.platform.CoinLabels;
import com.equivalentaccess.shared.platform.ModIds;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** The strokes the Estate pages are drawn with; positions are inside the window. */
final class EstateDraw {
    /** The left edge of what is written on the paper. */
    static final int LEFT = 14;

    /** The right edge of it. */
    static final int RIGHT = 166;

    /** The middle of the window. */
    static final int MIDDLE = 90;

    /** The window drawn on. */
    private final CodexHost host;

    /** What draws. */
    private final GuiGraphics g;

    /** Draws on the Codex window of {@code host}. */
    EstateDraw(CodexHost host, GuiGraphics g) {
        this.host = host;
        this.g = g;
    }

    /** A translated line of the Estate page. */
    static Component words(String key, Object... args) {
        return Component.translatable("screen.equivalent_access.estate." + key, args);
    }

    /** A sum of copper with its coins. */
    static Component coins(long copper) {
        return CoinLabels.component(copper);
    }

    /** A wait such as "12 min". */
    static Component waitText(long minutes) {
        Span span = EstateView.span(minutes);
        return words("span." + span.unit().name().toLowerCase(Locale.ROOT), span.amount());
    }

    /** The colour of what is not yet the player's. */
    int faint() {
        return (host.theme().inkMuted() & 0x00FFFFFF) | 0x99000000;
    }

    /** The dark writing colour. */
    int ink() {
        return host.theme().ink();
    }

    /** The lighter writing colour. */
    int muted() {
        return host.theme().inkMuted();
    }

    /** The colour of seals and of what needs a look. */
    int wax() {
        return host.theme().wax();
    }

    /** The parchment behind the page. */
    void paper() {
        g.blitSprite(
                ModIds.id("codex/paper"),
                host.left() + 8,
                host.top() + 8,
                host.width() - 16,
                host.height() - 16);
    }

    /** A line of writing that starts at {@code x}. */
    void text(Component text, int x, int y, int colour) {
        g.drawString(host.font(), text, host.left() + x, host.top() + y, colour, false);
    }

    /** A line of writing that ends at {@code x}. */
    void right(Component text, int x, int y, int colour) {
        text(text, x - host.font().width(text), y, colour);
    }

    /** A line of writing centred on {@code x}. */
    void centred(Component text, int x, int y, int colour) {
        text(text, x - host.font().width(text) / 2, y, colour);
    }

    /** A rule across the page. */
    void rule(int y) {
        fill(LEFT, y, RIGHT - LEFT, 1, host.theme().paperRow());
    }

    /** A filled rectangle. */
    void fill(int x, int y, int width, int height, int colour) {
        int ox = host.left() + x;
        int oy = host.top() + y;
        g.fill(ox, oy, ox + width, oy + height, colour);
    }

    /** A thin bar filled by {@code done} of {@code whole}. */
    void bar(int y, long done, long whole) {
        int width = RIGHT - LEFT;
        int filled = whole <= 0 ? 0 : (int) Math.min(width, width * ((double) done / whole));
        fill(LEFT, y + 1, width, 1, host.theme().paperRow());
        fill(LEFT, y, filled, 3, wax());
        fill(RIGHT, y - 1, 1, 5, ink());
    }

    /** A wax seal, or only its ring when it cannot be pressed. */
    void seal(int x, int y, boolean ready) {
        g.blitSprite(
                ModIds.id(ready ? "codex/seal" : "codex/seal_empty"),
                host.left() + x,
                host.top() + y,
                9,
                9);
    }

    /** A button with its words, pale when it cannot be pressed. */
    void button(Component label, int x, int y, int width, boolean ready) {
        g.blitSprite(
                ModIds.id(ready ? "codex/tab" : "codex/tab_selected"),
                host.left() + x,
                host.top() + y,
                width,
                17);
        centred(label, x + width / 2, y + 5, ready ? host.theme().tabText() : muted());
    }

    /** Whether the mouse is over the written part of the page between two heights. */
    boolean over(int mouseX, int mouseY, int top, int bottom) {
        int x = mouseX - host.left();
        int y = mouseY - host.top();
        return x >= LEFT && x < RIGHT && y >= top && y < bottom;
    }

    /** A box of lines beside the mouse. */
    void tooltip(List<Component> lines, int mouseX, int mouseY) {
        g.renderComponentTooltip(host.font(), lines, mouseX, mouseY);
    }

    /** A holding's scene, faint when not yet owned, with its item on the workshop's sign. */
    void scene(EstateRow row, int x, int y) {
        Picture picture = SceneArt.of(row);
        boolean owned = row.owned() > 0;
        // without blending the faint colour would be ignored
        RenderSystem.enableBlend();
        g.setColor(1, 1, 1, owned ? 1 : 0.4f);
        g.blit(
                picture.texture(),
                host.left() + x,
                host.top() + y,
                0,
                0,
                IncomeConstants.SCENE_WIDTH,
                IncomeConstants.SCENE_HEIGHT,
                IncomeConstants.SCENE_WIDTH,
                IncomeConstants.SCENE_HEIGHT);
        g.setColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
        if (picture.hasSign()) icon(row.icon(), x + 101, y + 18, 1, owned);
    }

    /** An item's picture, washed out when it is not yet the player's. */
    void icon(String itemId, int x, int y, float scale, boolean owned) {
        Icons.of(itemId)
                .ifPresent(stack -> {
                    g.pose().pushPose();
                    g.pose().translate(host.left() + x, host.top() + y, 0);
                    g.pose().scale(scale, scale, 1);
                    g.renderItem(stack, 0, 0);
                    g.pose().popPose();
                });
        if (owned) return;
        int size = Math.round(16 * scale);
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        fill(x, y, size, size, 0xA0E9D9B0);
        g.pose().popPose();
    }
}
