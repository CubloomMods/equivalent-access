package com.equivalentaccess.features.codex.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.CodexSlice;
import com.equivalentaccess.features.codex.client.entities.BalanceSpotEntity;
import com.equivalentaccess.features.codex.client.entities.HubTabEntity;
import com.equivalentaccess.features.codex.client.handlers.CodexKeyHandler;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.client.renderers.SellIconRenderer;
import com.equivalentaccess.features.codex.client.services.CodexSoundsService;
import com.equivalentaccess.features.codex.client.widgets.SaleQuestionWidget;
import com.equivalentaccess.features.codex.client.widgets.TabBarWidget;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.features.codex.game.menus.CodexMenu;
import com.equivalentaccess.features.codex.game.payloads.ConfirmAnswerPayload;
import com.equivalentaccess.features.codex.game.payloads.ConfirmSalePayload;
import com.equivalentaccess.features.codex.game.payloads.ToggleLockPayload;
import com.equivalentaccess.features.codex.game.services.CodexThemesService;
import com.equivalentaccess.features.codex.game.states.ClientCodexState;
import com.equivalentaccess.features.economy.domain.states.ClientAccountState;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The Codex window: tabs that the features add, over our own menu. The slots belong to the
 * collection, so the other tabs hide them.
 */
public final class CodexScreen extends AbstractContainerScreen<CodexMenu>
        implements CodexHostScreen {
    /** The tabs built so far, so that each keeps its state. */
    private final Map<String, CodexPanelScreen> panels = new LinkedHashMap<>();

    /** The question asked before selling something that could be missed. */
    private final SaleQuestionWidget question = new SaleQuestionWidget();

    /** The tabs the window offers. */
    private final HubTabsRegistry tabs;

    /** The window's colours. */
    private final CodexThemesService themes;

    /** What this client knows of its account. */
    private final ClientAccountState account;

    /** What this client knows of the Codex. */
    private final ClientCodexState codex;

    /** The id of the tab shown. */
    private String currentTab = Constants.Codex.COLLECTION_TAB;

    /** Where the page wrote the balance, forgotten every frame. */
    private Optional<BalanceSpotEntity> balanceSpot = Optional.empty();

    /** The room beside the window that the widgets were built for. */
    private int side;

    /** Whether letting go of the button must not reach the container. */
    private boolean swallowRelease;

    /** Coin and page sounds. */
    private final CodexSoundsService sounds;

    /** How many sales were already heard. */
    private int heard;

    /** The window over this menu. */
    public CodexScreen(
            HubTabsRegistry tabs,
            CodexThemesService themes,
            ClientAccountState account,
            ClientCodexState codex,
            CodexSoundsService sounds,
            CodexMenu menu,
            Inventory inventory,
            Component title) {
        super(menu, inventory, title);
        this.tabs = tabs;
        this.themes = themes;
        this.account = account;
        this.codex = codex;
        this.sounds = sounds;
        // a sale answered after the last window closed is already in the balance
        codex.sale().clear();
        this.heard = codex.sale().sales();
        this.imageWidth = Constants.Codex.WIDTH;
        this.imageHeight = Constants.Codex.HEIGHT;
    }

    /** The window's left edge on screen. */
    @Override
    public int left() {
        return leftPos;
    }

    /** The window's top edge on screen. */
    @Override
    public int top() {
        return topPos;
    }

    /** The window's width in pixels. */
    @Override
    public int width() {
        return Constants.Codex.WIDTH;
    }

    /** The window's height in pixels. */
    @Override
    public int height() {
        return Constants.Codex.HEIGHT;
    }

    /** The money the server last reported. */
    @Override
    public long balance() {
        return account.balance();
    }

    /** Keeps the balance's place for the hover of this frame. */
    @Override
    public void balanceAt(long amount, int right, int top) {
        int width = font.width(CoinLabelsFormatter.component(amount));
        balanceSpot = Optional.of(new BalanceSpotEntity(amount, right - width, top, width));
    }

    /** The colours in use. */
    @Override
    public CodexThemeEntity theme() {
        return themes.current();
    }

    /** The game's font. */
    @Override
    public Font font() {
        return font;
    }

    /** The running client. */
    @Override
    public Minecraft minecraft() {
        return minecraft;
    }

    /** Adds a widget that the window draws and clicks. */
    @Override
    public <T extends GuiEventListener & Renderable & NarratableEntry> T add(T widget) {
        return addRenderableWidget(widget);
    }

    /** A tab's panel, built on first use. */
    @Override
    public CodexPanelScreen panel(String tabId) {
        return panels.computeIfAbsent(
                tabId, id -> tabs.find(id).orElseThrow().factory().apply(this));
    }

    /** Whether this tab is the one shown. */
    @Override
    public boolean shows(String tabId) {
        return currentTab.equals(tabId);
    }

    /** Plays a sound of the mod. */
    @Override
    public void play(String sound) {
        sounds.play(sound);
    }

    /** Gives a widget the keyboard. */
    @Override
    public void focus(GuiEventListener widget) {
        setFocused(widget);
    }

    /** Makes the widgets again. */
    @Override
    public void rebuild() {
        rebuildWidgets();
    }

    /** Adds the tab bar and the widgets of the current tab. */
    @Override
    protected void init() {
        super.init();
        topPos += Constants.Codex.TAB_HEIGHT / 2; // centre the window together with its tabs
        side = panel(currentTab).sideWidth(this);
        leftPos -= side / 2; // and together with what a tab shows beside it
        // a tab can stop having anything to show while the window is open
        if (tabs.shown().stream().noneMatch(t -> t.id().equals(currentTab))) {
            currentTab = Constants.Codex.COLLECTION_TAB;
        }
        add(
                new TabBarWidget(
                        tabs,
                        themes,
                        leftPos,
                        topPos - Constants.Codex.TAB_HEIGHT,
                        Constants.Codex.WIDTH,
                        () -> currentTab,
                        this::select));
        menu.showSlots(onCollection());
        panel(currentTab).init(this);
    }

    /** Whether the collection, the only tab with item slots, is shown. */
    private boolean onCollection() {
        return currentTab.equals(Constants.Codex.COLLECTION_TAB);
    }

    /** Shows another tab and builds its widgets. */
    private void select(HubTabEntity tab) {
        if (tab.id().equals(currentTab)) return;
        currentTab = tab.id();
        sounds.page();
        setFocused(null);
        rebuildWidgets();
        panel(currentTab).onShow();
    }

    /** Counts down messages and plays the coin sound. */
    @Override
    protected void containerTick() {
        super.containerTick();
        codex.tick();
        if (heard != codex.sale().sales()) {
            heard = codex.sale().sales();
            sounds.coins();
            codex.sale().launch(theme().coinTicks());
        }
        panel(currentTab).tick();
    }

    /** Draws the window, then over it the panel and the question or the tooltip. */
    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        if (panel(currentTab).sideWidth(this) != side) rebuildWidgets();
        Optional<ConfirmSalePayload> asked = codex.question(menu.containerId);
        // behind a question nothing lights up or names itself
        int overX = asked.isPresent() ? Constants.Codex.NO_MOUSE : mx;
        int overY = asked.isPresent() ? Constants.Codex.NO_MOUSE : my;
        super.render(g, overX, overY, pt);
        padlocks(g);
        balanceSpot = Optional.empty();
        panel(currentTab).render(this, g, overX, overY, pt);
        if (asked.isPresent()) {
            question.render(this, g, asked.get(), mx, my);
        } else {
            renderTooltip(g, mx, my);
            sellHint(g, mx, my);
            balanceHint(g, mx, my);
        }
    }

    /** Every digit of a shortened balance, while the mouse is on it. */
    private void balanceHint(GuiGraphics g, int mx, int my) {
        balanceSpot
                .filter(at -> mx >= at.left() && mx < at.left() + at.width())
                .filter(at -> my >= at.top() - 1 && my < at.top() + font.lineHeight)
                .flatMap(at -> CoinLabelsFormatter.full(at.amount()))
                .ifPresent(full -> g.renderTooltip(font, full, mx, my));
    }

    /** The id of a stack's item. */
    private static String itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    /** Alt-click on an inventory item locks or unlocks it. */
    private boolean toggleLockAt(double mx, double my) {
        if (!onCollection() || !menu.getCarried().isEmpty()) return false;
        for (Slot slot : menu.slots) {
            if (slot.index < Constants.Codex.INVENTORY_SLOTS
                    && slot.hasItem()
                    && isHovering(slot.x, slot.y, 16, 16, mx, my)) {
                PacketDistributor.sendToServer(new ToggleLockPayload(menu.containerId, slot.index));
                play(Constants.Codex.CLICK_SOUND);
                return true;
            }
        }
        return false;
    }

    /** Draws a padlock on every locked inventory stack. */
    private void padlocks(GuiGraphics g) {
        if (!onCollection()) return;
        g.pose().pushPose();
        g.pose().translate(0, 0, 300); // above slot items, below the carried stack and tooltips
        for (Slot slot : menu.slots) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()
                    && (stack.has(CodexSlice.LOCKED.get())
                            || codex.isLocked(codex.lockKey(itemId(stack))))) {
                g.blitSprite(
                        ModIdFormatter.id("codex/lock"),
                        leftPos + slot.x + 10,
                        topPos + slot.y,
                        6,
                        8);
            }
        }
        g.pose().popPose();
    }

    /** Names the sell slot when the empty cursor is over it. */
    private void sellHint(GuiGraphics g, int mx, int my) {
        if (hoveredSlot != null
                && hoveredSlot.index == Constants.Codex.SELL_SLOT
                && menu.getCarried().isEmpty()) {
            g.renderTooltip(font, Component.translatable("screen.equivalent_access.sell"), mx, my);
        }
    }

    /** Draws the window and its slots. */
    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blitSprite(
                ModIdFormatter.id("codex/panel"),
                leftPos,
                topPos,
                Constants.Codex.WIDTH,
                Constants.Codex.HEIGHT);
        if (!onCollection()) return;
        g.fill(
                leftPos + Constants.Codex.GRID_X,
                topPos + 17,
                leftPos + Constants.Codex.WIDTH - Constants.Codex.GRID_X,
                topPos + 18,
                theme().line());
        g.blitSprite(
                ModIdFormatter.id("codex/search"),
                leftPos + Constants.Codex.GRID_X,
                topPos + Constants.Codex.SEARCH_Y,
                Constants.Codex.SEARCH_WIDTH,
                Constants.Codex.SEARCH_HEIGHT);
        for (Slot slot : menu.slots) {
            String sprite =
                    slot.index == Constants.Codex.SELL_SLOT ? "codex/sell_slot" : "codex/slot";
            g.blitSprite(
                    ModIdFormatter.id(sprite), leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18);
            if (slot.index == Constants.Codex.SELL_SLOT && !slot.hasItem()) {
                SellIconRenderer.draw(g, font, theme(), leftPos + slot.x, topPos + slot.y);
            }
        }
    }

    /** The panels draw their own headings. */
    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {}

    /** Gives the click to the question, a lock, the tab or the slots. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        swallowRelease = false;
        Optional<ConfirmSalePayload> asked = codex.question(menu.containerId);
        if (asked.isPresent()) {
            swallowRelease = true;
            if (button == 0)
                question.answerAt(mx, my)
                        .ifPresent(sell -> {
                            play(Constants.Codex.CLICK_SOUND);
                            answer(asked.get(), sell);
                        });
            return true;
        }
        // a click outside the search box hands the keyboard back to the container
        if (getFocused() instanceof EditBox box && !box.isMouseOver(mx, my)) {
            box.setFocused(false);
            setFocused(null);
        }
        if (button == 0 && hasAltDown() && toggleLockAt(mx, my)) {
            swallowRelease = true;
            return true;
        }
        if (panel(currentTab).mouseClicked(mx, my, button)) {
            swallowRelease = true;
            return true;
        }
        boolean handled = super.mouseClicked(mx, my, button);
        // the tabs are outside the window, where letting go would throw what the cursor holds
        swallowRelease = handled && my < topPos;
        return handled;
    }

    /** Gives a drag the tab started to the tab. */
    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (swallowRelease) {
            panel(currentTab).mouseDragged(mx, my);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    /** Ends a drag without letting the container act on it. */
    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        panel(currentTab).mouseReleased();
        if (swallowRelease) {
            swallowRelease = false;
            // a button still gets its release, as other mods' buttons act on it; the slots do not
            setDragging(false);
            getChildAt(mx, my).ifPresent(child -> child.mouseReleased(mx, my, button));
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    /** Scrolls the tab, unless a question is open. */
    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (codex.question(menu.containerId).isPresent()) return true;
        return panel(currentTab).mouseScrolled(mx, my, scrollY)
                || super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    /** The question first, then a focused search box, then the Codex key and the container. */
    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        Optional<ConfirmSalePayload> asked = codex.question(menu.containerId);
        if (asked.isPresent()) {
            if (key == GLFW.GLFW_KEY_ESCAPE) answer(asked.get(), false);
            return true;
        }
        if (getFocused() instanceof EditBox box && box.isFocused()) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                box.setFocused(false);
                return true;
            }
            // Enter is for the page, such as to move from a search to what it found
            if ((key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)
                    && panel(currentTab).keyPressed(key)) {
                box.setFocused(false);
                setFocused(null);
                return true;
            }
            return box.keyPressed(key, scan, mods) || box.canConsumeInput();
        }
        if (panel(currentTab).keyPressed(key)) return true;
        if (CodexKeyHandler.KEY.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    /** Sends the answer to the sale question. */
    private void answer(ConfirmSalePayload sale, boolean sell) {
        codex.answered();
        PacketDistributor.sendToServer(
                new ConfirmAnswerPayload(menu.containerId, sale.question(), sell));
    }

    /** Forgets a question that was never answered. */
    @Override
    public void removed() {
        super.removed();
        codex.closed();
    }
}
