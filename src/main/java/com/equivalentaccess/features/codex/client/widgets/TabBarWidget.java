package com.equivalentaccess.features.codex.client.widgets;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.entities.HubTabEntity;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.domain.calculators.TabLayoutCalculator;
import com.equivalentaccess.features.codex.domain.entities.TabSlotEntity;
import com.equivalentaccess.features.codex.game.services.CodexThemesService;
import com.equivalentaccess.features.codex.game.services.IconsService;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/** The row of tabs above the Codex window. Reads the registry; reports clicks to the window. */
public final class TabBarWidget extends AbstractWidget {
    /** Which tab is shown. */
    private final Supplier<String> current;

    /** What picking a tab does. */
    private final Consumer<HubTabEntity> onSelect;

    /** The tabs offered. */
    private final HubTabsRegistry tabs;

    /** The window's colours. */
    private final CodexThemesService themes;

    /** A bar over the window for {@code tabs}. */
    public TabBarWidget(
            HubTabsRegistry tabs,
            CodexThemesService themes,
            int x,
            int y,
            int width,
            Supplier<String> current,
            Consumer<HubTabEntity> onSelect) {
        super(x, y, width, Constants.Codex.TAB_HEIGHT, Component.empty());
        this.tabs = tabs;
        this.themes = themes;
        this.current = current;
        this.onSelect = onSelect;
    }

    /** Draws the closed tabs low with their icons, and the open one joined to the window. */
    @Override
    protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
        Minecraft mc = Minecraft.getInstance();
        List<HubTabEntity> shownTabs = tabs.shown();
        List<TabSlotEntity> slots = slots(shownTabs);
        Optional<Component> hovered = Optional.empty();
        for (int i = 0; i < shownTabs.size(); i++) {
            HubTabEntity tab = shownTabs.get(i);
            int x = getX() + slots.get(i).x();
            int width = slots.get(i).width();
            if (tab.id().equals(current.get())) {
                open(g, tab, x, width);
                badge(g, tab.badge().getAsInt(), x + width - 2, getY());
                continue;
            }
            int top = getY() + Constants.Codex.TAB_HEIGHT - Constants.Codex.CLOSED_TAB_HEIGHT;
            boolean hover = mx >= x && mx < x + width && my >= top && my < getY() + getHeight();
            if (hover) hovered = Optional.of(title(tab));
            String sprite = hover ? "codex/tab_selected" : "codex/tab";
            g.blitSprite(
                    ModIdFormatter.id(sprite), x, top, width, Constants.Codex.CLOSED_TAB_HEIGHT);
            icon(g, tab, x + (width - Constants.Codex.TAB_ICON) / 2, top + 1);
            badge(g, tab.badge().getAsInt(), x + width - 1, top);
        }
        hovered.ifPresent(h -> g.renderTooltip(mc.font, h, mx, my));
    }

    /** The open tab: taller, over the window's top edge, with its icon and name. */
    private void open(GuiGraphics g, HubTabEntity tab, int x, int width) {
        Minecraft mc = Minecraft.getInstance();
        int join = themes.current().tabJoin();
        int bottom = getY() + Constants.Codex.TAB_HEIGHT + join;
        // the sprite runs on below the cut, so that no lower edge parts the tab from the window
        g.enableScissor(x, getY(), x + width, bottom);
        g.blitSprite(
                ModIdFormatter.id("codex/tab_selected"),
                x,
                getY(),
                width,
                Constants.Codex.TAB_HEIGHT + join + Constants.Codex.TAB_GAP * 4);
        g.disableScissor();
        int room = width - Constants.Codex.TAB_ICON - Constants.Codex.TAB_ICON_GAP - 4;
        String name = mc.font.plainSubstrByWidth(title(tab).getString(), room);
        int used = Constants.Codex.TAB_ICON + Constants.Codex.TAB_ICON_GAP + mc.font.width(name);
        int left = x + (width - used) / 2;
        icon(g, tab, left, getY() + 3);
        g.drawString(
                mc.font,
                name,
                left + Constants.Codex.TAB_ICON + Constants.Codex.TAB_ICON_GAP,
                getY() + 7,
                themes.current().selectedTabText(),
                false);
    }

    /** The tab's item, or the one the pack puts in its place. */
    private void icon(GuiGraphics g, HubTabEntity tab, int x, int y) {
        IconsService.of(themes.current().icon("tab." + tab.id(), tab.iconItem()))
                .ifPresent(icon -> g.renderItem(icon, x, y));
    }

    /** The tab's name. */
    private static Component title(HubTabEntity tab) {
        return Component.translatableWithFallback(tab.titleKey(), tab.titleKey());
    }

    /** Where each tab lies, with room in the open one for its name. */
    private List<TabSlotEntity> slots(List<HubTabEntity> shownTabs) {
        int open = 0;
        for (int i = 0; i < shownTabs.size(); i++) {
            if (shownTabs.get(i).id().equals(current.get())) open = i;
        }
        int name =
                shownTabs.isEmpty()
                        ? 0
                        : Minecraft.getInstance().font.width(title(shownTabs.get(open)));
        int wanted =
                Constants.Codex.TAB_ICON
                        + Constants.Codex.TAB_ICON_GAP
                        + name
                        + Constants.Codex.TAB_PADDING;
        return TabLayoutCalculator.of(getWidth(), shownTabs.size(), open, wanted);
    }

    /** A wax mark with a count in the tab's top right corner, above its icon. */
    private void badge(GuiGraphics g, int count, int right, int tabTop) {
        if (count <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        String text = count > 9 ? "9+" : Integer.toString(count);
        int width = Math.max(9, mc.font.width(text) + 3);
        int left = right - width;
        int top = tabTop - 2;
        int wax = themes.current().wax();
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        g.fill(left + 1, top, right - 1, top + 11, wax);
        g.fill(left, top + 1, right, top + 10, wax);
        g.drawString(
                mc.font,
                text,
                left + (width - mc.font.width(text) + 1) / 2,
                top + 2,
                themes.current().paperRow(),
                false);
        g.pose().popPose();
    }

    /** A left click selects the tab under the mouse. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || my < getY() || my >= getY() + Constants.Codex.TAB_HEIGHT) return false;
        List<HubTabEntity> shownTabs = tabs.shown();
        List<TabSlotEntity> slots = slots(shownTabs);
        for (int i = 0; i < shownTabs.size(); i++) {
            int left = getX() + slots.get(i).x();
            if (mx >= left && mx < left + slots.get(i).width()) {
                onSelect.accept(shownTabs.get(i));
                return true;
            }
        }
        return false;
    }

    /** No narration. */
    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {}
}
