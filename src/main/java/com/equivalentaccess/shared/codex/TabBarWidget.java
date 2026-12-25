package com.equivalentaccess.shared.codex;

import com.equivalentaccess.core.constants.CodexConstants;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** The row of tabs above the Codex window. Reads the registry; reports clicks to the window. */
public final class TabBarWidget extends AbstractWidget {
    private final int tabWidth;
    private final Supplier<String> current;
    private final Consumer<HubTab> onSelect;

    private final HubTabs tabs;

    /** A bar over the window for {@code tabs}. */
    public TabBarWidget(
            HubTabs tabs,
            int x,
            int y,
            int width,
            Supplier<String> current,
            Consumer<HubTab> onSelect) {
        super(
                x,
                y,
                TabLayout.tabWidthFor(width, tabs.all().size()) * Math.max(1, tabs.all().size()),
                CodexConstants.TAB_HEIGHT,
                Component.empty());
        this.tabs = tabs;
        this.tabWidth = TabLayout.tabWidthFor(width, tabs.all().size());
        this.current = current;
        this.onSelect = onSelect;
    }

    /** Draws each tab with its icon, and its title when there is room. */
    @Override
    protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
        Minecraft mc = Minecraft.getInstance();
        List<HubTab> shownTabs = tabs.all();
        boolean iconOnly = tabWidth < CodexConstants.ICON_ONLY_BELOW;
        Optional<Component> hovered = Optional.empty();
        for (int i = 0; i < shownTabs.size(); i++) {
            HubTab tab = shownTabs.get(i);
            int x = getX() + i * tabWidth;
            boolean selected = tab.id().equals(current.get());
            boolean hover =
                    mx >= x
                            && mx < x + tabWidth
                            && my >= getY()
                            && my < getY() + CodexConstants.TAB_HEIGHT;
            if (hover)
                hovered =
                        Optional.of(
                                Component.translatableWithFallback(tab.titleKey(), tab.titleKey()));
            g.fill(x, getY(), x + tabWidth - 2, getY() + CodexConstants.TAB_HEIGHT, 0xFFB88830);
            g.fill(
                    x + 1,
                    getY() + 1,
                    x + tabWidth - 3,
                    getY() + CodexConstants.TAB_HEIGHT,
                    selected ? 0xFFD8C898 : hover ? 0xFF684828 : 0xFF503018);
            ResourceLocation iconId = ResourceLocation.tryParse(tab.iconItem());
            ItemStack icon =
                    iconId == null
                            ? ItemStack.EMPTY
                            : BuiltInRegistries.ITEM
                                    .getOptional(iconId)
                                    .map(ItemStack::new)
                                    .orElse(ItemStack.EMPTY);
            if (!icon.isEmpty())
                g.renderItem(icon, iconOnly ? x + (tabWidth - 18) / 2 : x + 4, getY() + 2);
            if (!iconOnly)
                g.drawString(
                        mc.font,
                        Component.translatableWithFallback(tab.titleKey(), tab.titleKey()),
                        x + 23,
                        getY() + 6,
                        selected ? 0xFF382808 : 0xFFE8D8B0,
                        false);
        }
        if (iconOnly) hovered.ifPresent(h -> g.renderTooltip(mc.font, h, mx, my));
    }

    /** A left click selects the tab under the mouse. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || my < getY() || my >= getY() + CodexConstants.TAB_HEIGHT) return false;
        List<HubTab> shownTabs = tabs.all();
        int index = (int) ((mx - getX()) / tabWidth);
        if (mx < getX() || index < 0 || index >= shownTabs.size()) return false;
        onSelect.accept(shownTabs.get(index));
        return true;
    }

    /** No narration. */
    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {}
}
