package com.equivalentaccess.features.codex.client.widgets;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.entities.HubTabEntity;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.domain.calculators.TabLayoutCalculator;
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
    /** The width of one tab. */
    private final int tabWidth;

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
        super(
                x,
                y,
                TabLayoutCalculator.tabWidthFor(width, tabs.shown().size())
                        * Math.max(1, tabs.shown().size()),
                Constants.Codex.TAB_HEIGHT,
                Component.empty());
        this.tabs = tabs;
        this.themes = themes;
        this.tabWidth = TabLayoutCalculator.tabWidthFor(width, tabs.shown().size());
        this.current = current;
        this.onSelect = onSelect;
    }

    /** Draws each tab with its icon, and its title when there is room. */
    @Override
    protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
        Minecraft mc = Minecraft.getInstance();
        List<HubTabEntity> shownTabs = tabs.shown();
        boolean iconOnly = tabWidth < Constants.Codex.ICON_ONLY_BELOW;
        Optional<Component> hovered = Optional.empty();
        for (int i = 0; i < shownTabs.size(); i++) {
            HubTabEntity tab = shownTabs.get(i);
            int x = getX() + i * tabWidth;
            boolean selected = tab.id().equals(current.get());
            boolean hover =
                    mx >= x
                            && mx < x + tabWidth
                            && my >= getY()
                            && my < getY() + Constants.Codex.TAB_HEIGHT;
            if (hover)
                hovered =
                        Optional.of(
                                Component.translatableWithFallback(tab.titleKey(), tab.titleKey()));
            String sprite = selected || hover ? "codex/tab_selected" : "codex/tab";
            g.blitSprite(
                    ModIdFormatter.id(sprite), x, getY(), tabWidth - 2, Constants.Codex.TAB_HEIGHT);
            int iconX = iconOnly ? x + (tabWidth - 18) / 2 : x + 4;
            IconsService.of(themes.current().icon("tab." + tab.id(), tab.iconItem()))
                    .ifPresent(icon -> g.renderItem(icon, iconX, getY() + 2));
            badge(g, tab.badge().getAsInt(), x + tabWidth - 3);
            if (!iconOnly)
                g.drawString(
                        mc.font,
                        Component.translatableWithFallback(tab.titleKey(), tab.titleKey()),
                        x + 23,
                        getY() + 6,
                        selected || hover
                                ? themes.current().selectedTabText()
                                : themes.current().tabText(),
                        false);
        }
        if (iconOnly) hovered.ifPresent(h -> g.renderTooltip(mc.font, h, mx, my));
    }

    /** A wax mark with a count in the tab's top right corner, above its icon. */
    private void badge(GuiGraphics g, int count, int right) {
        if (count <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        String text = count > 9 ? "9+" : Integer.toString(count);
        int width = Math.max(9, mc.font.width(text) + 3);
        int left = right - width;
        int top = getY() - 2;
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
        int index = (int) ((mx - getX()) / tabWidth);
        if (mx < getX() || index < 0 || index >= shownTabs.size()) return false;
        onSelect.accept(shownTabs.get(index));
        return true;
    }

    /** No narration. */
    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {}
}
