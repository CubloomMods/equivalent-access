package com.equivalentaccess.features.surveyor.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.surveyor.client.entities.CompassChoiceEntity;
import com.equivalentaccess.features.surveyor.client.entities.PickerLayoutEntity;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Draws the two picker buttons and the list one of them opens. */
public final class PickerRenderer {
    /** No instances: only static members. */
    private PickerRenderer() {}

    /** A button saying what is picked, lit while its list is open. */
    public static void button(
            CodexHostScreen host, GuiGraphics g, int x, CompassChoiceEntity choice, boolean open) {
        int left = host.left() + x;
        int top = host.top() + Constants.Compass.BUTTON_Y;
        int right = left + Constants.Compass.BUTTON_WIDTH;
        g.blitSprite(
                ModIdFormatter.id("codex/button"),
                left,
                top,
                Constants.Compass.BUTTON_WIDTH,
                Constants.Compass.BUTTON_HEIGHT);
        if (open) {
            g.renderOutline(
                    left,
                    top,
                    Constants.Compass.BUTTON_WIDTH,
                    Constants.Compass.BUTTON_HEIGHT,
                    host.theme().title());
        }
        int color = host.theme().tabText();
        icon(host, g, choice, left + 2, top + 4, 8);
        // ends clear of the arrow; a longer name slides
        name(host, g, choice, left + 12, top, Constants.Compass.BUTTON_WIDTH - 22, color);
        g.drawString(host.font(), "v", right - 7, top + 4, color, false);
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

    /** The open list's choices under its button, the picked one lit. */
    public static void list(
            CodexHostScreen host,
            GuiGraphics g,
            PickerLayoutEntity at,
            List<CompassChoiceEntity> choices,
            int picked,
            int scroll) {
        int left = host.left() + at.left();
        int top = host.top() + at.top();
        g.blitSprite(ModIdFormatter.id("compass/drawer_open"), left, top, at.width(), at.height());
        g.renderOutline(left, top, at.width(), at.height(), host.theme().title());
        int end = Math.min(choices.size(), scroll + Constants.Compass.CHOICES_SHOWN);
        for (int i = scroll; i < end; i++) {
            int y = choiceY(host, at, i - scroll);
            if (i == picked) {
                g.fill(
                        left + 3,
                        y,
                        left + at.width() - 3,
                        y + Constants.Compass.CHOICE_HEIGHT,
                        host.theme().line());
            }
            CompassChoiceEntity choice = choices.get(i);
            icon(host, g, choice, left + 6, y + 2, 12);
            int coinY = y + 4;
            choice.metal()
                    .ifPresent(metal ->
                            MetalRenderer.draw(host, g, metal, left + at.width() - 14, coinY));
            name(host, g, choice, left + 22, y, at.width() - 40, host.theme().text());
        }
    }

    /** The choice under the mouse, if it is on one. */
    public static OptionalInt choiceAt(
            CodexHostScreen host,
            PickerLayoutEntity at,
            double mouseX,
            double mouseY,
            int scroll,
            int count) {
        if (mouseX < host.left() + at.left() + 3
                || mouseX >= host.left() + at.left() + at.width() - 3) {
            return OptionalInt.empty();
        }
        for (int i = 0; i < Constants.Compass.CHOICES_SHOWN; i++) {
            int y = choiceY(host, at, i);
            if (mouseY >= y && mouseY < y + Constants.Compass.CHOICE_HEIGHT) {
                return scroll + i < count ? OptionalInt.of(scroll + i) : OptionalInt.empty();
            }
        }
        return OptionalInt.empty();
    }

    /** A choice's name in a 16 high row; one too wide slides to and fro as vanilla's buttons do. */
    private static void name(
            CodexHostScreen host,
            GuiGraphics g,
            CompassChoiceEntity choice,
            int x,
            int top,
            int room,
            int color) {
        if (host.font().width(choice.name()) <= room) {
            g.drawString(host.font(), choice.name(), x, top + 4, color, false);
            return;
        }
        AbstractWidget.renderScrollingString(
                g, host.font(), choice.name(), x, top, x + room, top + 16, color);
    }

    /** A choice's item, or the first letter of its name on a coloured square. */
    private static void icon(
            CodexHostScreen host,
            GuiGraphics g,
            CompassChoiceEntity choice,
            int x,
            int y,
            int size) {
        if (choice.item().isPresent()) {
            ItemStack stack =
                    new ItemStack(
                            BuiltInRegistries.ITEM.get(
                                    ResourceLocation.parse(choice.item().get())));
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().scale(size / 16f, size / 16f, 1f);
            g.renderItem(stack, 0, 0);
            g.pose().popPose();
            return;
        }
        String name = choice.name().getString();
        String letter = name.substring(0, name.offsetByCodePoints(0, Math.min(1, name.length())));
        List<Integer> colors = host.theme().badges();
        g.fill(x, y, x + size, y + size, colors.get(Math.floorMod(name.hashCode(), colors.size())));
        g.drawString(
                host.font(),
                letter,
                x + (size - host.font().width(letter) + 1) / 2,
                y + (size - 7) / 2,
                host.theme().balance(),
                false);
    }

    /** The top of a shown choice, on the screen. */
    private static int choiceY(CodexHostScreen host, PickerLayoutEntity at, int row) {
        return host.top() + at.choicesTop() + row * Constants.Compass.CHOICE_HEIGHT;
    }
}
