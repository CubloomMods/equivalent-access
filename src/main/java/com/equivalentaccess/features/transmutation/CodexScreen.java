package com.equivalentaccess.features.transmutation;

import com.equivalentaccess.core.constants.CodexConstants;
import com.equivalentaccess.features.account.ClientAccount;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexPanel;
import com.equivalentaccess.shared.codex.HubTab;
import com.equivalentaccess.shared.codex.HubTabs;
import com.equivalentaccess.shared.codex.TabBarWidget;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import moze_intel.projecte.gameObjs.container.TransmutationContainer;
import moze_intel.projecte.gameObjs.gui.PEContainerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The Codex window. It REPLACES ProjectE's Transmutation screen on the client (see
 * TransmutationKeyClient) but works on the very same ProjectE menu, so all transmutation rules,
 * syncing and anti-exploit logic stay ProjectE's. The window only changes what is drawn and where
 * slots are clicked; tabs are panels contributed by the slices.
 */
public final class CodexScreen extends PEContainerScreen<TransmutationContainer>
        implements CodexHost {
    private final Map<String, CodexPanel> panels = new LinkedHashMap<>();
    private final List<Renderable> drawn = new ArrayList<>();
    private String currentTab = CodexConstants.TRANSMUTATION_TAB;

    private final HubTabs tabs;
    private final ClientAccount account;

    /** The window over {@code menu} with the tabs of {@code tabs}. */
    CodexScreen(
            HubTabs tabs,
            ClientAccount account,
            TransmutationContainer menu,
            Inventory inventory,
            Component title) {
        super(menu, inventory, Component.translatable("container.equivalent_access.transmutation"));
        this.tabs = tabs;
        this.account = account;
        this.imageWidth = CodexConstants.WIDTH;
        this.imageHeight = CodexConstants.HEIGHT;
    }

    // ---------------------------------------------------------------- CodexHost
    /** Left edge of the window. */
    @Override
    public int left() {
        return leftPos;
    }

    /** Top edge of the window. */
    @Override
    public int top() {
        return topPos;
    }

    /** Window width. */
    @Override
    public int width() {
        return CodexConstants.WIDTH;
    }

    /** Window height. */
    @Override
    public int height() {
        return CodexConstants.HEIGHT;
    }

    /** The copper the server last reported. */
    @Override
    public long balance() {
        return account.balance();
    }

    /** The screen font. */
    @Override
    public Font font() {
        return font;
    }

    /** The client. */
    @Override
    public Minecraft minecraft() {
        return minecraft;
    }

    /** Adds the widget and draws it in this window order. */
    @Override
    public <T extends GuiEventListener & Renderable & NarratableEntry> T add(T widget) {
        drawn.add(widget);
        return addRenderableWidget(widget);
    }

    /** Creates the panel on first use and keeps it. */
    @Override
    public CodexPanel panel(String tabId) {
        return panels.computeIfAbsent(
                tabId, id -> tabs.find(id).orElseThrow().factory().apply(this));
    }

    /** Builds the widgets again. */
    @Override
    public void rebuild() {
        rebuildWidgets();
    }

    /** The slot under the mouse, if any. */
    Optional<Slot> hoveredSlotForPanel() {
        return Optional.ofNullable(hoveredSlot);
    }

    // ---------------------------------------------------------------- lifecycle
    /** Adds the tab bar and the widgets of the current tab. */
    @Override
    public void init() {
        super.init();
        drawn.clear();
        add(
                new TabBarWidget(
                        tabs,
                        leftPos,
                        topPos - CodexConstants.TAB_HEIGHT - 2,
                        CodexConstants.WIDTH,
                        () -> currentTab,
                        this::select));
        panel(currentTab).init(this);
    }

    private void select(HubTab tab) {
        if (tab.id().equals(currentTab)) return;
        currentTab = tab.id();
        setFocused(null);
        rebuildWidgets();
        panel(currentTab).onShow();
    }

    /** Ticks the shown panel. */
    @Override
    protected void containerTick() {
        super.containerTick();
        panel(currentTab).tick();
    }

    /** Clears ProjectE learn and unlearn flags, as its own screen does. */
    @Override
    public void removed() {
        super.removed();
        menu.transmutationInventory.learnFlag = 0;
        menu.transmutationInventory.unlearnFlag = 0;
    }

    // ---------------------------------------------------------------- drawing
    /** Draws the window, the panel, the carried stack and the tooltip. */
    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g, mx, my, pt);
        g.fill(
                leftPos - 2,
                topPos - 2,
                leftPos + CodexConstants.WIDTH + 2,
                topPos + CodexConstants.HEIGHT + 2,
                0xFFB88830); // gold border
        g.fill(
                leftPos,
                topPos,
                leftPos + CodexConstants.WIDTH,
                topPos + CodexConstants.HEIGHT,
                0xF01C1410); // night panel

        CodexPanel panel = panel(currentTab);
        Optional<Slot> under = panel instanceof SlotPanel sp ? sp.slotAt(mx, my) : Optional.empty();
        under.ifPresentOrElse(slot -> hoveredSlot = slot, this::clearHoveredSlot);
        for (Renderable r : drawn) r.render(g, mx, my, pt);
        panel.render(this, g, mx, my, pt);

        ItemStack carried = menu.getCarried();
        if (!carried.isEmpty()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 232);
            g.renderItem(carried, mx - 8, my - 8);
            g.renderItemDecorations(font, carried, mx - 8, my - 8, null);
            g.pose().popPose();
        }
        renderTooltip(g, mx, my);
    }

    /**
     * Unused: render() draws the whole window itself, because vanilla would draw ProjectE's slots
     * at ProjectE's positions.
     */
    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {}

    private void clearHoveredSlot() {
        hoveredSlot = null;
    }

    // ---------------------------------------------------------------- input (vanilla container
    // input would hit ProjectE's own slot positions)
    /** Widgets first, then the panel, then ProjectE slots. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (GuiEventListener child : children()) {
            if (child.mouseClicked(mx, my, button)) {
                setFocused(child);
                if (button == 0) setDragging(true);
                return true;
            }
        }
        CodexPanel panel = panel(currentTab);
        if (panel.mouseClicked(mx, my, button)) return true;
        if (panel instanceof SlotPanel sp) {
            Optional<Slot> found = sp.slotAt(mx, my);
            if (found.isPresent()) {
                Slot slot = found.get();
                setFocused(null);
                slotClicked(
                        slot,
                        slot.index,
                        button,
                        hasShiftDown() ? ClickType.QUICK_MOVE : ClickType.PICKUP);
                return true;
            }
        }
        setFocused(null);
        return false;
    }

    /** Ends dragging and tells the widgets. */
    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        setDragging(false);
        for (GuiEventListener child : children()) {
            if (child.mouseReleased(mx, my, button)) return true;
        }
        return false;
    }

    /** Drags the focused widget. */
    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        GuiEventListener focused = getFocused();
        return focused != null
                && isDragging()
                && button == 0
                && focused.mouseDragged(mx, my, button, dx, dy);
    }

    /** The search box first, then close keys and slot shortcuts. */
    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        GuiEventListener focused = getFocused();
        if (focused instanceof EditBox box && box.isFocused()) {
            if (key == 256) { // ESC leaves the search box first, like ProjectE's screen
                box.setFocused(false);
                return true;
            }
            return box.keyPressed(key, scan, mods);
        }
        if (key == 256
                || minecraft.options.keyInventory.matches(key, scan)
                || TransmutationKeyClient.KEY.matches(key, scan)) {
            onClose();
            return true;
        }
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            if (checkHotbarKeyPressed(key, scan)) return true;
            if (minecraft.options.keyDrop.matches(key, scan)) {
                slotClicked(
                        hoveredSlot, hoveredSlot.index, hasControlDown() ? 1 : 0, ClickType.THROW);
                return true;
            }
        }
        return false;
    }
}
