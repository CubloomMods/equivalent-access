package com.equivalentaccess.features.estate.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.client.screens.CodexPanelScreen;
import com.equivalentaccess.features.estate.client.calculators.BuyAmountCalculator;
import com.equivalentaccess.features.estate.client.renderers.EstateDrawRenderer;
import com.equivalentaccess.features.estate.client.renderers.EstateEffectsRenderer;
import com.equivalentaccess.features.estate.client.renderers.HoldingPageRenderer;
import com.equivalentaccess.features.estate.client.renderers.IndexPageRenderer;
import com.equivalentaccess.features.estate.client.states.CollectionState;
import com.equivalentaccess.features.estate.client.widgets.EstateButtonsWidget;
import com.equivalentaccess.features.estate.client.widgets.HitButtonWidget;
import com.equivalentaccess.features.estate.domain.calculators.EstateViewCalculator;
import com.equivalentaccess.features.estate.game.dtos.EstateRowDto;
import com.equivalentaccess.features.estate.game.payloads.EstateBuyPayload;
import com.equivalentaccess.features.estate.game.payloads.EstateCollectPayload;
import com.equivalentaccess.features.estate.game.payloads.EstateRequestPayload;
import com.equivalentaccess.features.estate.game.payloads.EstateStatePayload;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The Estate tab: an index of holdings and a page for each, like a journal. */
public final class EstateScreen implements CodexPanelScreen {
    /** The estate as the server last sent it. */
    private Optional<EstateStatePayload> state = Optional.empty();

    /** The window the panel is in. */
    private Optional<CodexHostScreen> host = Optional.empty();

    /** The holding whose page is open; empty on the index. */
    private Optional<String> open = Optional.empty();

    /** The contents page. */
    private final IndexPageRenderer index = new IndexPageRenderer();

    /** The animations. */
    private final EstateEffectsRenderer effects;

    /** The buttons over the pages, once the window is set up. */
    private Optional<EstateButtonsWidget> buttons = Optional.empty();

    /** A panel whose animations play through {@code effects}. */
    public EstateScreen(EstateEffectsRenderer effects) {
        this.effects = effects;
    }

    /** Stores a fresh state. */
    public void update(EstateStatePayload fresh) {
        state = Optional.of(fresh);
        // a first purchase turns to the holding's page once the server confirms it
        effects.confirm(fresh).ifPresent(this::show);
    }

    /** Asks for the state as soon as the tab is shown. */
    @Override
    public void onShow() {
        effects.forget();
        ask();
    }

    /** Asks the server how the estate stands. */
    private static void ask() {
        PacketDistributor.sendToServer(new EstateRequestPayload());
    }

    /** Adds the buttons over what the pages draw. */
    @Override
    public void init(CodexHostScreen opened) {
        host = Optional.of(opened);
        buttons = Optional.of(new EstateButtonsWidget(opened, this));
        offer();
    }

    /** Draws the open page, or the index, then marks where the keyboard is. */
    @Override
    public void render(CodexHostScreen current, GuiGraphics g, int mx, int my, float pt) {
        EstateDrawRenderer draw = new EstateDrawRenderer(current, g);
        draw.paper();
        offer();
        if (state.isEmpty()) {
            draw.text(
                    EstateDrawRenderer.words("loading"),
                    Constants.Income.PAGE_LEFT,
                    30,
                    draw.muted());
            return;
        }
        Optional<HitButtonWidget> focused = keyboardFocus(current);
        // what the mouse would show on hovering, the keyboard shows where it is
        int px = focused.map(b -> b.getX() + b.getWidth() / 2).orElse(mx);
        int py = focused.map(b -> b.getY() + b.getHeight() / 2).orElse(my);
        openRow()
                .ifPresentOrElse(
                        row -> {
                            HoldingPageRenderer.render(
                                    draw,
                                    row,
                                    current.balance(),
                                    effects.reveal(row.id(), current.theme()));
                            effects.draw(draw, row.id());
                            HoldingPageRenderer.hover(draw, row, mx, my);
                            HoldingPageRenderer.help(draw, row, mx, my);
                        },
                        () -> {
                            index.render(
                                    draw,
                                    state.get(),
                                    effects.shownBalance(current.balance(), current.theme()));
                            index.hover(
                                    draw, rows(), current.balance(), state.get().listed(), px, py);
                        });
        effects.burst(draw);
        focused.ifPresent(draw::ring);
    }

    /** The button the keyboard is on; none while the mouse is in use. */
    private Optional<HitButtonWidget> keyboardFocus(CodexHostScreen current) {
        if (!current.minecraft().getLastInputType().isKeyboard()) return Optional.empty();
        return buttons.flatMap(EstateButtonsWidget::focused);
    }

    /** Shows the buttons that belong to what is on the page. */
    private void offer() {
        if (buttons.isEmpty() || host.isEmpty()) return;
        long balance = host.get().balance();
        if (state.isEmpty()) {
            buttons.get().none();
            return;
        }
        openRow()
                .ifPresentOrElse(
                        row -> buttons.get().holding(row, balance),
                        () -> buttons.get().index(state.get(), index.first(), balance));
    }

    /** The holding of the open page, if the server still names it. */
    private Optional<EstateRowDto> openRow() {
        return open.flatMap(id -> rows().stream().filter(r -> r.id().equals(id)).findFirst());
    }

    /** Every holding; none before the server answers. */
    private List<EstateRowDto> rows() {
        return state.map(EstateStatePayload::rows).orElse(List.of());
    }

    /** A right click goes back; everything else is a button. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 1 || open.isEmpty()) return false;
        back();
        return true;
    }

    /** Opens the owned holding on a line, or buys the first of one the balance covers. */
    public void line(int line) {
        int at = index.first() + line;
        if (host.isEmpty() || at >= rows().size()) return;
        EstateRowDto row = rows().get(at);
        switch (EstateViewCalculator.click(row.owned(), row.cost(), host.get().balance())) {
            case OPEN -> {
                play(Constants.Codex.PAGE_SOUND);
                show(row.id());
            }
            case BUY -> buy(row, Enums.BuyAmount.ONE);
            case NOTHING -> play(Constants.Codex.REFUSED_SOUND);
        }
    }

    /** Turns to a holding's page, with the keyboard on the way back. */
    private void show(String holdingId) {
        open = Optional.of(holdingId);
        offer();
        buttons.ifPresent(b -> host.ifPresent(current -> current.focus(b.back())));
    }

    /** Returns to the index, with the keyboard on the line that was open. */
    public void back() {
        play(Constants.Codex.PAGE_SOUND);
        int line = 0;
        for (int i = 0; i < rows().size(); i++) {
            if (rows().get(i).id().equals(open.orElse(""))) line = i - index.first();
        }
        int at = Math.max(0, Math.min(line, Constants.Income.ROWS_PER_PAGE - 1));
        open = Optional.empty();
        offer();
        buttons.ifPresent(b -> host.ifPresent(current -> current.focus(b.line(at))));
    }

    /** Collects from every holding, when something waits. */
    public void collectAll() {
        if (host.isEmpty() || state.isEmpty() || state.get().waiting() == 0) return;
        effects.collecting(
                new CollectionState(
                        Optional.empty(), state.get().waiting(), host.get().balance(), 90, 186));
        PacketDistributor.sendToServer(new EstateCollectPayload(Optional.empty()));
    }

    /** Collects from the open holding, when something waits there. */
    public void collectOpen() {
        Optional<EstateRowDto> row = openRow().filter(r -> r.stored() > 0);
        if (host.isEmpty() || row.isEmpty()) return;
        effects.collecting(
                new CollectionState(
                        Optional.of(row.get().id()),
                        row.get().stored(),
                        host.get().balance(),
                        48,
                        167));
        PacketDistributor.sendToServer(new EstateCollectPayload(Optional.of(row.get().id())));
    }

    /** Buys as many of the open holding as the held keys ask. */
    public void buyHeld() {
        buy(BuyAmountCalculator.of(Screen.hasShiftDown(), Screen.hasControlDown()));
    }

    /** Buys more of the open holding, when the balance covers it. */
    public void buy(Enums.BuyAmount amount) {
        Optional<EstateRowDto> row = openRow();
        if (host.isEmpty() || row.isEmpty()) return;
        if (!HoldingPageRenderer.affordable(row.get(), amount, host.get().balance())) {
            play(Constants.Codex.REFUSED_SOUND);
            return;
        }
        buy(row.get(), amount);
    }

    /** Asks for a purchase, unless one of this holding is still unanswered. */
    private void buy(EstateRowDto row, Enums.BuyAmount amount) {
        if (effects.awaiting(row.id())) return;
        effects.asked(row, amount);
        PacketDistributor.sendToServer(new EstateBuyPayload(row.id(), amount));
    }

    /** Turns to the owned holding before or after the open one, round the list. */
    public void step(int by) {
        List<EstateRowDto> owned = rows().stream().filter(r -> r.owned() > 0).toList();
        for (int i = 0; i < owned.size(); i++) {
            if (owned.get(i).id().equals(open.orElse(""))) {
                open = Optional.of(owned.get(Math.floorMod(i + by, owned.size())).id());
                play(Constants.Codex.PAGE_SOUND);
                offer();
                return;
            }
        }
    }

    /**
     * On a holding the arrows turn the pages and backspace returns; on the index, up and down past
     * the first or last line move the list.
     */
    @Override
    public boolean keyPressed(int key) {
        if (openRow().isEmpty()) return scrollPast(key);
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            back();
            return true;
        }
        if (key != GLFW.GLFW_KEY_LEFT && key != GLFW.GLFW_KEY_RIGHT) return false;
        step(key == GLFW.GLFW_KEY_LEFT ? -1 : 1);
        return true;
    }

    /** Moves the list when the keyboard would leave it at the top or bottom. */
    private boolean scrollPast(int key) {
        int by = key == GLFW.GLFW_KEY_DOWN ? 1 : key == GLFW.GLFW_KEY_UP ? -1 : 0;
        if (by == 0 || buttons.isEmpty()) return false;
        int edge = by > 0 ? Constants.Income.ROWS_PER_PAGE - 1 : 0;
        if (!buttons.get().line(edge).isFocused()) return false;
        int before = index.first();
        index.scroll(by, rows().size());
        offer();
        return index.first() != before;
    }

    /** Plays a sound through the window. */
    private void play(String sound) {
        host.ifPresent(current -> current.play(sound));
    }

    /** The wheel moves the index. */
    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        if (openRow().isPresent()) return false;
        index.scroll(amount > 0 ? -1 : 1, rows().size());
        return true;
    }
}
