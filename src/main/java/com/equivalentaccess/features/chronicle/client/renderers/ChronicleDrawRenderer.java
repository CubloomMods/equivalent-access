package com.equivalentaccess.features.chronicle.client.renderers;

import static com.equivalentaccess.core.constants.Constants.Income.PAGE_LEFT;
import static com.equivalentaccess.core.constants.Constants.Income.PAGE_RIGHT;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.client.calculators.SceneFrameCalculator;
import com.equivalentaccess.features.chronicle.client.states.CollectionState;
import com.equivalentaccess.features.chronicle.client.states.PictureState;
import com.equivalentaccess.features.chronicle.client.states.PointState;
import com.equivalentaccess.features.chronicle.client.states.SheetState;
import com.equivalentaccess.features.chronicle.client.widgets.HitButtonWidget;
import com.equivalentaccess.features.chronicle.domain.calculators.ChronicleViewCalculator;
import com.equivalentaccess.features.chronicle.domain.entities.SpanEntity;
import com.equivalentaccess.features.chronicle.game.dtos.ChronicleRowDto;
import com.equivalentaccess.features.codex.client.renderers.CardRenderer;
import com.equivalentaccess.features.codex.client.renderers.CoinFlightRenderer;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.features.codex.game.services.IconsService;
import com.equivalentaccess.features.economy.domain.formatters.CoinsFormatter;
import com.equivalentaccess.features.economy.domain.states.MoneyState;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** The strokes the Chronicle pages are drawn with; positions are inside the window. */
public final class ChronicleDrawRenderer {
    /** The window drawn on. */
    private final CodexHostScreen host;

    /** What draws. */
    private final GuiGraphics g;

    /** Draws on the Codex window of {@code host}. */
    public ChronicleDrawRenderer(CodexHostScreen host, GuiGraphics g) {
        this.host = host;
        this.g = g;
    }

    /** A translated line of the Chronicle page. */
    public static Component words(String key, Object... args) {
        return Component.translatable("screen.equivalent_access.chronicle." + key, args);
    }

    /** A wait such as "12 min". */
    static Component waitText(long minutes) {
        SpanEntity span = ChronicleViewCalculator.span(minutes);
        return words("span." + span.unit().name().toLowerCase(Locale.ROOT), span.amount());
    }

    /** The colour of what is not yet the player's. */
    int faint() {
        return host.theme().faint();
    }

    /** The dark writing colour. */
    int ink() {
        return host.theme().ink();
    }

    /** The lighter writing colour. */
    public int muted() {
        return host.theme().inkMuted();
    }

    /** The window's colours and animation lengths. */
    CodexThemeEntity theme() {
        return host.theme();
    }

    /** The colour of seals and of what needs a look. */
    int wax() {
        return host.theme().wax();
    }

    /** The parchment behind the page. */
    public void paper() {
        g.blitSprite(
                ModIdFormatter.id("codex/paper"),
                host.left() + 8,
                host.top() + 8,
                host.width() - 16,
                host.height() - 16);
    }

    /** A line of writing that starts at {@code x}. */
    public void text(Component text, int x, int y, int colour) {
        g.drawString(host.font(), text, host.left() + x, host.top() + y, colour, false);
    }

    /** A line of writing that ends at {@code x}. */
    void right(Component text, int x, int y, int colour) {
        text(text, x - host.font().width(text), y, colour);
    }

    /** The balance, ending at {@code x}; pointing at it shows all of a shortened one. */
    void balance(long amount, int x, int y) {
        right(CoinLabelsFormatter.component(amount), x, y, ink());
        host.balanceAt(amount, host.left() + x, host.top() + y);
    }

    /** A line of writing centred on {@code x}. */
    void centred(Component text, int x, int y, int colour) {
        text(text, x - host.font().width(text) / 2, y, colour);
    }

    /** How wide a line of writing is. */
    int width(Component text) {
        return host.font().width(text);
    }

    /** A pack's long name, cut to the room it has. */
    String cut(String name, int room) {
        if (host.font().width(name) <= room) return name;
        return host.font().plainSubstrByWidth(name, room - host.font().width(".")) + ".";
    }

    /** A line in wax on its own strip of paper, ending at {@code x}, to be read over a picture. */
    void note(Component text, int x, int y) {
        fill(x - width(text) - 2, y - 1, width(text) + 3, 10, host.theme().paperRow());
        right(text, x, y, wax());
    }

    /** A line round the button the keyboard is on. */
    public void ring(HitButtonWidget button) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        g.renderOutline(button.getX(), button.getY(), button.getWidth(), button.getHeight(), wax());
        g.pose().popPose();
    }

    /** A rule across the page. */
    void rule(int y) {
        fill(PAGE_LEFT, y, PAGE_RIGHT - PAGE_LEFT, 1, host.theme().paperRow());
    }

    /** A filled rectangle. */
    void fill(int x, int y, int width, int height, int colour) {
        int ox = host.left() + x;
        int oy = host.top() + y;
        g.fill(ox, oy, ox + width, oy + height, colour);
    }

    /** The card of a row of the index. */
    void card(int x, int y, int width, int height, boolean off) {
        CardRenderer.card(g, host.theme(), host.left() + x, host.top() + y, width, height, off);
    }

    /** The slot of a row's icon. */
    void slot(int x, int y, int size) {
        CardRenderer.slot(g, host.left() + x, host.top() + y, size);
    }

    /** How full a story's store is, gold once it is full. */
    void store(int x, int y, int width, long stored, long capacity) {
        CardRenderer.bar(
                g,
                host.theme(),
                host.left() + x,
                host.top() + y,
                width,
                7,
                stored,
                capacity,
                stored >= capacity ? host.theme().barFull() : host.theme().barFill());
    }

    /** A count over the corner of an icon, ending at {@code x}, as on a stack of items. */
    void count(int count, int x, int y) {
        String words = Integer.toString(count);
        g.pose().pushPose();
        g.pose().translate(0, 0, 250);
        g.drawString(
                host.font(),
                words,
                host.left() + x - host.font().width(words),
                host.top() + y,
                0xFFFFFFFF,
                true);
        g.pose().popPose();
    }

    /** A thin bar filled by {@code done} of {@code whole}. */
    void bar(int y, long done, long whole) {
        int width = PAGE_RIGHT - PAGE_LEFT;
        int filled = whole <= 0 ? 0 : (int) Math.min(width, width * ((double) done / whole));
        fill(PAGE_LEFT, y + 1, width, 1, host.theme().paperRow());
        fill(PAGE_LEFT, y, filled, 3, wax());
        fill(PAGE_RIGHT, y - 1, 1, 5, ink());
    }

    /** Ink scattering from the Buy button after a purchase, {@code progress} of 0 to 1. */
    void burst(int y, float progress) {
        float centre = PAGE_LEFT + 6;
        float middle = y + 8;
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        double reach = 4 + 18 * progress;
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * i / 4;
            int x = (int) Math.round(centre + Math.cos(angle) * reach);
            int dot = (int) Math.round(middle + Math.sin(angle) * reach);
            fill(x, dot, 2, 2, wax());
        }
        g.pose().popPose();
    }

    /** The collected coins arcing from the button to the balance, one after another. */
    void coins(CollectionState from, float progress) {
        CoinFlightRenderer.draw(
                g,
                CoinsFormatter.pieces(
                        from.amount(), host.theme().coinsOfAKind(), MoneyState.current()),
                host.left() + from.fromX(),
                host.top() + from.fromY(),
                host.left() + PAGE_RIGHT - 16,
                host.top() + 10,
                progress);
    }

    /** A button that names what it buys on the left and its price on the right. */
    void buy(Component label, Component price, int x, int y, int width, boolean ready) {
        g.blitSprite(
                ModIdFormatter.id(ready ? "codex/button" : "codex/button_off"),
                host.left() + x,
                host.top() + y,
                width,
                17);
        int colour = ready ? host.theme().tabText() : muted();
        text(label, x + 6, y + 5, colour);
        right(price, x + width - 6, y + 5, colour);
    }

    /** A button with its words, pale when it cannot be pressed. */
    void button(Component label, int x, int y, int width, boolean ready) {
        g.blitSprite(
                ModIdFormatter.id(ready ? "codex/button" : "codex/button_off"),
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
        return x >= PAGE_LEFT && x < PAGE_RIGHT && y >= top && y < bottom;
    }

    /** Where the mouse is inside the window. */
    Optional<PointState> pointed(int mouseX, int mouseY) {
        return Optional.of(new PointState(mouseX - host.left(), mouseY - host.top()));
    }

    /** A box of lines beside the mouse. */
    public void tooltip(List<Component> lines, int mouseX, int mouseY) {
        g.renderComponentTooltip(host.font(), lines, mouseX, mouseY);
    }

    /** A story's scene, {@code ticks} into its movement, inked in as far as {@code reveal}. */
    void scene(ChronicleRowDto row, int x, int y, float reveal, long ticks) {
        PictureState picture = SceneArtRenderer.of(row);
        SheetState sheet = SceneArtRenderer.sheet(picture.sprite());
        int frame = SceneFrameCalculator.at(sheet.steps(), ticks);
        int inked = Math.round(Constants.Income.SCENE_WIDTH * reveal);
        if (inked < Constants.Income.SCENE_WIDTH) {
            // without blending the faint colour would be ignored
            RenderSystem.enableBlend();
            tint(host.theme().fadedScene());
            picture(picture, sheet, frame, x, y, Constants.Income.SCENE_WIDTH);
            g.setColor(1, 1, 1, 1);
            RenderSystem.disableBlend();
        }
        picture(picture, sheet, frame, x, y, inked);
        if (inked > 0 && inked < Constants.Income.SCENE_WIDTH) {
            fill(x + inked, y, 1, Constants.Income.SCENE_HEIGHT, wax());
        }
        if (picture.hasSign()) icon(row.icon(), x + 101, y + 18, 1, true);
    }

    /** Draws what follows through a colour, whose alpha says how much of it shows. */
    private void tint(int colour) {
        g.setColor(
                (colour >> 16 & 255) / 255f,
                (colour >> 8 & 255) / 255f,
                (colour & 255) / 255f,
                (colour >>> 24) / 255f);
    }

    /** The left part of one frame of a scene picture, {@code width} wide. */
    private void picture(
            PictureState picture, SheetState sheet, int frame, int x, int y, int width) {
        g.blit(
                SceneArtRenderer.file(picture.sprite()),
                host.left() + x,
                host.top() + y,
                0,
                frame * Constants.Income.SCENE_HEIGHT,
                width,
                Constants.Income.SCENE_HEIGHT,
                Constants.Income.SCENE_WIDTH,
                sheet.count() * Constants.Income.SCENE_HEIGHT);
    }

    /** An item's picture, washed out when it is not yet the player's. */
    void icon(String itemId, int x, int y, float scale, boolean owned) {
        IconsService.of(itemId)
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
        fill(x, y, size, size, host.theme().fade());
        g.pose().popPose();
    }
}
