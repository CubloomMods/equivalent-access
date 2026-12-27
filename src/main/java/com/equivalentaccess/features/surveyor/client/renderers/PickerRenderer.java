package com.equivalentaccess.features.surveyor.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.surveyor.client.entities.CompassChoiceEntity;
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
        int bottom = top + Constants.Compass.BUTTON_HEIGHT;
        g.fill(left, top, right, bottom, open ? host.theme().title() : host.theme().line());
        g.renderOutline(
                left,
                top,
                Constants.Compass.BUTTON_WIDTH,
                Constants.Compass.BUTTON_HEIGHT,
                host.theme().title());
        int color = open ? host.theme().ink() : host.theme().text();
        icon(host, g, choice, left + 2, top + 3, 10);
        name(host, g, choice, left + 14, top, Constants.Compass.BUTTON_WIDTH - 22, color);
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

    /** The open list's panel, its search field and the choices from {@code scroll} down. */
    public static void list(
            CodexHostScreen host,
            GuiGraphics g,
            List<CompassChoiceEntity> choices,
            int picked,
            int scroll) {
        int left = host.left() + 11;
        int top = host.top() + Constants.Compass.PICKER_TOP;
        g.blitSprite(
                ModIdFormatter.id("compass/search"),
                left,
                top,
                158,
                206 - Constants.Compass.PICKER_TOP);
        g.renderOutline(left, top, 158, 206 - Constants.Compass.PICKER_TOP, host.theme().title());
        int end = Math.min(choices.size(), scroll + Constants.Compass.CHOICES_SHOWN);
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
            CompassChoiceEntity choice = choices.get(i);
            icon(host, g, choice, left + 9, y + 2, 12);
            int coinY = y + 4;
            choice.metal()
                    .ifPresent(metal -> MetalRenderer.draw(host, g, metal, left + 139, coinY));
            name(host, g, choice, left + 25, y, 110, host.theme().text());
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
        List<Integer> colors = Constants.Compass.BADGE_COLORS;
        g.fill(x, y, x + size, y + size, colors.get(Math.floorMod(name.hashCode(), colors.size())));
        g.drawString(
                host.font(),
                letter,
                x + (size - host.font().width(letter) + 1) / 2,
                y + (size - 7) / 2,
                host.theme().balance(),
                false);
    }

    /** The top of a shown choice. */
    private static int choiceY(CodexHostScreen host, int row) {
        return host.top() + Constants.Compass.CHOICES_TOP + row * Constants.Compass.CHOICE_HEIGHT;
    }
}
