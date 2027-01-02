package com.equivalentaccess.features.chronicle.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.chronicle.client.calculators.BuyAmountCalculator;
import com.equivalentaccess.features.chronicle.client.renderers.ChronicleDrawRenderer;
import com.equivalentaccess.features.chronicle.client.renderers.ChronicleEffectsRenderer;
import com.equivalentaccess.features.chronicle.client.renderers.IndexPageRenderer;
import com.equivalentaccess.features.chronicle.client.renderers.StoryPageRenderer;
import com.equivalentaccess.features.chronicle.client.states.CollectionState;
import com.equivalentaccess.features.chronicle.client.states.SceneClockState;
import com.equivalentaccess.features.chronicle.client.widgets.ChronicleButtonsWidget;
import com.equivalentaccess.features.chronicle.client.widgets.HitButtonWidget;
import com.equivalentaccess.features.chronicle.domain.calculators.ChronicleViewCalculator;
import com.equivalentaccess.features.chronicle.game.dtos.ChronicleRowDto;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleBuyPayload;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleCollectPayload;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleRequestPayload;
import com.equivalentaccess.features.chronicle.game.payloads.ChronicleStatePayload;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.client.screens.CodexPanelScreen;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The Chronicle tab: an index of stories and a page for each, like a journal. */
public final class ChronicleScreen implements CodexPanelScreen {
    /** The chronicle as the server last sent it. */
    private Optional<ChronicleStatePayload> state = Optional.empty();

    /** The window the panel is in. */
    private Optional<CodexHostScreen> host = Optional.empty();

    /** The story whose page is open; empty on the index. */
    private Optional<String> open = Optional.empty();

    /** The contents page. */
    private final IndexPageRenderer index = new IndexPageRenderer();

    /** Since when the open page has shown what it shows. */
    private final SceneClockState clock = new SceneClockState();

    /** The animations. */
    private final ChronicleEffectsRenderer effects;

    /** The buttons over the pages, once the window is set up. */
    private Optional<ChronicleButtonsWidget> buttons = Optional.empty();

    /** A panel whose animations play through {@code effects}. */
    public ChronicleScreen(ChronicleEffectsRenderer effects) {
        this.effects = effects;
    }

    /** Stores a fresh state. */
    public void update(ChronicleStatePayload fresh) {
        state = Optional.of(fresh);
        // a first purchase turns to the story's page once the server confirms it
        effects.confirm(fresh).ifPresent(this::show);
    }

    /** Asks for the state as soon as the tab is shown. */
    @Override
    public void onShow() {
        effects.forget();
        clock.forget();
        ask();
    }

    /** Asks the server how the chronicle stands. */
    private static void ask() {
        PacketDistributor.sendToServer(new ChronicleRequestPayload());
    }

    /** Adds the buttons over what the pages draw. */
    @Override
    public void init(CodexHostScreen opened) {
        host = Optional.of(opened);
        buttons = Optional.of(new ChronicleButtonsWidget(opened, this));
        offer();
    }

    /** Draws the open page, or the index, then marks where the keyboard is. */
    @Override
    public void render(CodexHostScreen current, GuiGraphics g, int mx, int my, float pt) {
        ChronicleDrawRenderer draw = new ChronicleDrawRenderer(current, g);
        draw.paper();
        offer();
        if (state.isEmpty()) {
            draw.text(
                    ChronicleDrawRenderer.words("loading"),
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
                            StoryPageRenderer.render(
                                    draw,
                                    row,
                                    current.balance(),
                                    effects.reveal(row.id(), current.theme()),
                                    // buying one more starts the scene again
                                    clock.ticks(row.id() + " " + row.owned(), Util.getMillis()));
                            effects.draw(draw, row.id());
                            StoryPageRenderer.hover(draw, row, mx, my);
                            StoryPageRenderer.help(draw, row, mx, my);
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
        return buttons.flatMap(ChronicleButtonsWidget::focused);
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
                        row -> buttons.get().story(row, balance),
                        () -> buttons.get().index(state.get(), index.first(), balance));
    }

    /** The story of the open page, if the server still names it. */
    private Optional<ChronicleRowDto> openRow() {
        return open.flatMap(id -> rows().stream().filter(r -> r.id().equals(id)).findFirst());
    }

    /** Every story; none before the server answers. */
    private List<ChronicleRowDto> rows() {
        return state.map(ChronicleStatePayload::rows).orElse(List.of());
    }

    /** A right click goes back; everything else is a button. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 1 || open.isEmpty()) return false;
        back();
        return true;
    }

    /** Opens the owned story on a line, or buys the first of one the balance covers. */
    public void line(int line) {
        int at = index.first() + line;
        if (host.isEmpty() || at >= rows().size()) return;
        ChronicleRowDto row = rows().get(at);
        switch (ChronicleViewCalculator.click(row.owned(), row.cost(), host.get().balance())) {
            case OPEN -> {
                play(Constants.Codex.PAGE_SOUND);
                show(row.id());
            }
            case BUY -> buy(row, Enums.BuyAmount.ONE);
            case NOTHING -> play(Constants.Codex.REFUSED_SOUND);
        }
    }

    /** Turns to a story's page, with the keyboard on the way back. */
    private void show(String storyId) {
        open = Optional.of(storyId);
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
        clock.forget();
        offer();
        buttons.ifPresent(b -> host.ifPresent(current -> current.focus(b.line(at))));
    }

    /** Collects from every story, when something waits. */
    public void collectAll() {
        if (host.isEmpty() || state.isEmpty() || state.get().waiting() == 0) return;
        effects.collecting(
                new CollectionState(
                        Optional.empty(), state.get().waiting(), host.get().balance(), 90, 186));
        PacketDistributor.sendToServer(new ChronicleCollectPayload(Optional.empty()));
    }

    /** Collects from the open story, when something waits there. */
    public void collectOpen() {
        Optional<ChronicleRowDto> row = openRow().filter(r -> r.stored() > 0);
        if (host.isEmpty() || row.isEmpty()) return;
        effects.collecting(
                new CollectionState(
                        Optional.of(row.get().id()),
                        row.get().stored(),
                        host.get().balance(),
                        48,
                        167));
        PacketDistributor.sendToServer(new ChronicleCollectPayload(Optional.of(row.get().id())));
    }

    /** Buys as many of the open story as the held keys ask. */
    public void buyHeld() {
        buy(BuyAmountCalculator.of(Screen.hasShiftDown(), Screen.hasControlDown()));
    }

    /** Buys more of the open story, when the balance covers it. */
    public void buy(Enums.BuyAmount amount) {
        Optional<ChronicleRowDto> row = openRow();
        if (host.isEmpty() || row.isEmpty()) return;
        if (!StoryPageRenderer.affordable(row.get(), amount, host.get().balance())) {
            play(Constants.Codex.REFUSED_SOUND);
            return;
        }
        buy(row.get(), amount);
    }

    /** Asks for a purchase, unless one of this story is still unanswered. */
    private void buy(ChronicleRowDto row, Enums.BuyAmount amount) {
        if (effects.awaiting(row.id())) return;
        effects.asked(row, amount);
        PacketDistributor.sendToServer(new ChronicleBuyPayload(row.id(), amount));
    }

    /** Turns to the owned story before or after the open one, round the list. */
    public void step(int by) {
        List<ChronicleRowDto> owned = rows().stream().filter(r -> r.owned() > 0).toList();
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
     * On a story the arrows turn the pages and backspace returns; on the index, up and down past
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
