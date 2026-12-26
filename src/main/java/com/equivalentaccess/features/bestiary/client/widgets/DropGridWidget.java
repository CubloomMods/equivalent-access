package com.equivalentaccess.features.bestiary.client.widgets;

import com.equivalentaccess.features.bestiary.client.renderers.JournalTextRenderer;
import com.equivalentaccess.features.bestiary.domain.entities.DropLineEntity;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.game.services.IconsService;
import com.equivalentaccess.features.economy.money.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/** The drop slots of a creature's page: two rows of four, the wheel moving through the rest. */
public final class DropGridWidget {
    /** The start of every text key of the page. */
    private static final String KEY = "screen.equivalent_access.bestiary.";

    /** The grid's left edge, in pixels from the window's left. */
    private static final int X = 80;

    /** The grid's top, in pixels from the window's top. */
    private static final int Y = 73;

    /** The space one drop takes. */
    private static final int SLOT = 20;

    /** Drops in one row. */
    private static final int PER_ROW = 4;

    /** Rows shown at once. */
    private static final int ROWS = 2;

    /** The row of drops at the top. */
    private int firstRow;

    /** Goes back to the first row, for another creature. */
    public void reset() {
        firstRow = 0;
    }

    /** Moves by rows; the next drawing keeps it inside what there is. */
    public void scroll(int rows) {
        firstRow = Math.max(0, firstRow + rows);
    }

    /** Draws the slots and returns the words for the one under the mouse. */
    public Optional<List<Component>> render(
            CodexHostScreen host, GuiGraphics g, List<DropLineEntity> drops, int mx, int my) {
        Optional<List<Component>> hovered = Optional.empty();
        int rows = (drops.size() + PER_ROW - 1) / PER_ROW;
        firstRow = Math.min(firstRow, Math.max(0, rows - ROWS));
        for (int i = 0; i < PER_ROW * ROWS; i++) {
            int index = firstRow * PER_ROW + i;
            if (index >= drops.size()) break;
            DropLineEntity line = drops.get(index);
            int x = host.left() + X + i % PER_ROW * SLOT;
            int y = host.top() + Y + i / PER_ROW * SLOT;
            g.blitSprite(ModIdFormatter.id("codex/slot"), x, y, 18, 18);
            Optional<ItemStack> stack = line.item().flatMap(IconsService::of);
            if (stack.isPresent()) {
                g.renderItem(stack.get(), x + 1, y + 1);
                if (!line.seen()) {
                    // greyed: known of, not yet had
                    g.pose().pushPose();
                    g.pose().translate(0, 0, 200);
                    g.fill(x + 1, y + 1, x + 17, y + 17, host.theme().tooDear());
                    g.pose().popPose();
                }
            } else {
                g.drawString(host.font(), "?", x + 6, y + 5, host.theme().muted(), false);
            }
            if (mx >= x && mx < x + 18 && my >= y && my < y + 18) {
                hovered = Optional.of(words(line, stack));
            }
        }
        if (rows > ROWS) {
            String more = firstRow + ROWS + "/" + rows;
            JournalTextRenderer.right(host, g, more, 62, host.theme().inkMuted());
        }
        return hovered;
    }

    /** The tooltip of one drop: only what its line gives away. */
    private static List<Component> words(DropLineEntity line, Optional<ItemStack> stack) {
        List<Component> words = new ArrayList<>();
        words.add(
                stack.map(ItemStack::getHoverName)
                        .orElseGet(() -> Component.translatable(KEY + "unseen")));
        String rarity = line.rarity().name().toLowerCase(Locale.ROOT);
        words.add(grey(Component.translatable(KEY + "rarity." + rarity)));
        line.chance()
                .ifPresent(chance ->
                        words.add(grey(Component.translatable(KEY + "chance", percent(chance)))));
        line.average()
                .ifPresent(average ->
                        words.add(
                                grey(
                                        Component.translatable(
                                                KEY + "average",
                                                String.format(Locale.ROOT, "%.2f", average)))));
        line.value()
                .ifPresent(value ->
                        words.add(
                                grey(
                                        Component.translatable(
                                                KEY + "sells",
                                                CoinLabelsFormatter.component(value)))));
        return words;
    }

    /** Greys a tooltip line. */
    private static Component grey(MutableComponent words) {
        return words.withStyle(ChatFormatting.GRAY);
    }

    /** A share as a percentage, with one decimal below ten. */
    private static String percent(double share) {
        double percent = share * 100;
        return String.format(Locale.ROOT, percent < 10 ? "%.1f%%" : "%.0f%%", percent);
    }
}
