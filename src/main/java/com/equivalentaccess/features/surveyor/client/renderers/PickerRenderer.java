package com.equivalentaccess.features.surveyor.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Draws the two picker buttons and the list one of them opens. */
public final class PickerRenderer {
    /** No instances: only static members. */
    private PickerRenderer() {}

    /** A button saying what is picked, lit while its list is open. */
    public static void button(
            CodexHostScreen host, GuiGraphics g, int x, Component words, boolean open) {
        int left = host.left() + x;
        int top = host.top() + Constants.Compass.BUTTON_Y;
        int right = left + Constants.Compass.BUTTON_WIDTH;
        int bottom = top + Constants.Compass.BUTTON_HEIGHT;
        g.fill(left, top, right, bottom, open ? host.theme().title() : host.theme().line());
        g.renderOutline(
                left,
                top,
                Constants.Compass.BUTTON_WIDTH,
                Constants.Compass.BUTTON_HEIGHT,
                host.theme().title());
        int color = open ? host.theme().ink() : host.theme().text();
        String name =
                host.font()
                        .plainSubstrByWidth(words.getString(), Constants.Compass.BUTTON_WIDTH - 16);
        g.drawString(host.font(), name, left + 4, top + 4, color, false);
        g.drawString(host.font(), "v", right - 8, top + 4, color, false);
    }

    /** Whether the mouse is over the button at this left edge. */
    public static boolean onButton(CodexHostScreen host, int x, double mouseX, double mouseY) {
        int left = host.left() + x;
        int top = host.top() + Constants.Compass.BUTTON_Y;
        return mouseX >= left
                && mouseX < left + Constants.Compass.BUTTON_WIDTH
                && mouseY >= top
                && mouseY < top + Constants.Compass.BUTTON_HEIGHT;
    }

    /** The open list's panel, its search field and the choices from {@code scroll} down. */
    public static void list(
            CodexHostScreen host, GuiGraphics g, List<Component> names, int picked, int scroll) {
        int left = host.left() + 11;
        int top = host.top() + Constants.Compass.PICKER_TOP;
        g.blitSprite(
                ModIdFormatter.id("compass/search"),
                left,
                top,
                158,
                206 - Constants.Compass.PICKER_TOP);
        g.renderOutline(left, top, 158, 206 - Constants.Compass.PICKER_TOP, host.theme().title());
        int end = Math.min(names.size(), scroll + Constants.Compass.CHOICES_SHOWN);
        for (int i = scroll; i < end; i++) {
            int y = choiceY(host, i - scroll);
            if (i == picked) {
                g.fill(
                        left + 5,
                        y,
                        left + 150,
                        y + Constants.Compass.CHOICE_HEIGHT,
                        host.theme().line());
            }
            String name = host.font().plainSubstrByWidth(names.get(i).getString(), 136);
            g.drawString(host.font(), name, left + 9, y + 4, host.theme().text(), false);
        }
    }

    /** The choice under the mouse, counted from the start of the list. */
    public static OptionalInt choiceAt(
            CodexHostScreen host, double mouseX, double mouseY, int scroll, int count) {
        if (mouseX < host.left() + 16 || mouseX >= host.left() + 161) return OptionalInt.empty();
        for (int i = 0; i < Constants.Compass.CHOICES_SHOWN; i++) {
            int y = choiceY(host, i);
            if (mouseY >= y && mouseY < y + Constants.Compass.CHOICE_HEIGHT) {
                return scroll + i < count ? OptionalInt.of(scroll + i) : OptionalInt.empty();
            }
        }
        return OptionalInt.empty();
    }

    /** The top of a shown choice. */
    private static int choiceY(CodexHostScreen host, int row) {
        return host.top() + Constants.Compass.CHOICES_TOP + row * Constants.Compass.CHOICE_HEIGHT;
    }
}
