package com.equivalentaccess.core.hub;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The row of tabs above the Codex window. Reads the registry; reports clicks to the window. */
public final class TabBarWidget extends AbstractWidget {
    public static final int TAB_W = 82, TAB_H = 20;
    private final Supplier<String> current;
    private final Consumer<HubTab> onSelect;

    public TabBarWidget(int x, int y, Supplier<String> current, Consumer<HubTab> onSelect) {
        super(x, y, TAB_W * Math.max(1, HubTabs.all().size()), TAB_H, Component.empty());
        this.current = current;
        this.onSelect = onSelect;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
        Minecraft mc = Minecraft.getInstance();
        List<HubTab> tabs = HubTabs.all();
        for (int i = 0; i < tabs.size(); i++) {
            HubTab tab = tabs.get(i);
            int x = getX() + i * TAB_W;
            boolean selected = tab.id().equals(current.get());
            boolean hover = mx >= x && mx < x + TAB_W && my >= getY() && my < getY() + TAB_H;
            g.fill(x, getY(), x + TAB_W - 2, getY() + TAB_H, 0xFFB88830);
            g.fill(x + 1, getY() + 1, x + TAB_W - 3, getY() + TAB_H, selected ? 0xFFD8C898 : hover ? 0xFF684828 : 0xFF503018);
            ResourceLocation iconId = ResourceLocation.tryParse(tab.iconItem());
            ItemStack icon = iconId == null ? ItemStack.EMPTY : BuiltInRegistries.ITEM.getOptional(iconId).map(ItemStack::new).orElse(ItemStack.EMPTY);
            if (!icon.isEmpty()) g.renderItem(icon, x + 4, getY() + 2);
            g.drawString(mc.font, Component.translatableWithFallback(tab.titleKey(), tab.titleKey()), x + 23, getY() + 6, selected ? 0xFF382808 : 0xFFE8D8B0, false);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || my < getY() || my >= getY() + TAB_H) return false;
        List<HubTab> tabs = HubTabs.all();
        int index = (int) ((mx - getX()) / TAB_W);
        if (mx < getX() || index < 0 || index >= tabs.size()) return false;
        onSelect.accept(tabs.get(index));
        return true;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {}
}
