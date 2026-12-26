package com.equivalentaccess.features.income.client;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.income.domain.EstateView;
import com.equivalentaccess.features.income.integration.EstateBuyPayload;
import com.equivalentaccess.features.income.integration.EstateCollectPayload;
import com.equivalentaccess.features.income.integration.EstateRequestPayload;
import com.equivalentaccess.features.income.integration.EstateRow;
import com.equivalentaccess.features.income.integration.EstateStatePayload;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexPanel;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The Estate tab: an index of holdings and a page for each, like a journal. */
final class EstatePanel implements CodexPanel {
    /** The estate as the server last sent it. */
    private Optional<EstateStatePayload> state = Optional.empty();

    /** The window the panel is in. */
    private Optional<CodexHost> host = Optional.empty();

    /** The holding whose page is open; empty on the index. */
    private Optional<String> open = Optional.empty();

    /** The contents page. */
    private final IndexPage index = new IndexPage();

    /** Client ticks counted for the animations. */
    private int ticks;

    /** The animations. */
    private final EstateEffects effects;

    /** A panel whose animations play through {@code effects}. */
    EstatePanel(EstateEffects effects) {
        this.effects = effects;
    }

    /** Stores a fresh state. */
    void update(EstateStatePayload fresh) {
        state = Optional.of(fresh);
        // a first purchase turns to the holding's page once the server confirms it
        effects.confirm(fresh, ticks).ifPresent(id -> open = Optional.of(id));
    }

    /** Counts ticks for the animations; the server refreshes the state once a second. */
    @Override
    public void tick() {
        ticks++;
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

    /** The pages have no widgets; only the window is remembered. */
    @Override
    public void init(CodexHost opened) {
        host = Optional.of(opened);
    }

    /** Draws the open page, or the index. */
    @Override
    public void render(CodexHost current, GuiGraphics g, int mx, int my, float pt) {
        EstateDraw draw = new EstateDraw(current, g);
        draw.paper();
        if (state.isEmpty()) {
            draw.text(EstateDraw.words("loading"), EstateDraw.LEFT, 30, draw.muted());
            return;
        }
        openRow()
                .ifPresentOrElse(
                        row -> {
                            HoldingPage.render(
                                    draw,
                                    row,
                                    current.balance(),
                                    effects.reveal(row.id(), ticks + pt));
                            effects.draw(draw, row.id(), ticks + pt);
                            HoldingPage.hover(draw, row, mx, my);
                        },
                        () -> {
                            index.render(
                                    draw,
                                    state.get(),
                                    effects.shownBalance(current.balance(), ticks + pt));
                            index.hover(draw, rows(), current.balance(), mx, my);
                        });
        effects.burst(draw, ticks + pt);
    }

    /** The holding of the open page, if the server still names it. */
    private Optional<EstateRow> openRow() {
        return open.flatMap(id -> rows().stream().filter(r -> r.id().equals(id)).findFirst());
    }

    /** Every holding; none before the server answers. */
    private List<EstateRow> rows() {
        return state.map(EstateStatePayload::rows).orElse(List.of());
    }

    /** Opens a holding, turns a page, buys or collects; a right click goes back. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 1 && open.isPresent()) {
            open = Optional.empty();
            return true;
        }
        if (button != 0 || host.isEmpty() || state.isEmpty()) return false;
        CodexHost current = host.get();
        double x = mx - current.left();
        double y = my - current.top();
        Optional<EstateRow> row = openRow();
        if (row.isPresent()) return onHolding(current, row.get(), x, y);
        if (IndexPage.collects(state.get())
                && state.get().waiting() > 0
                && IndexPage.onCollectAll(x, y)) {
            effects.collecting(
                    new Collection(
                            Optional.empty(), state.get().waiting(), current.balance(), 90, 186),
                    ticks);
            PacketDistributor.sendToServer(new EstateCollectPayload(Optional.empty()));
            return true;
        }
        Optional<EstateRow> clicked = index.rowAt(x, y, rows());
        clicked.ifPresent(r -> onRow(r, current.balance()));
        return clicked.isPresent();
    }

    /** Opens an owned holding, or buys the first of one the balance covers. */
    private void onRow(EstateRow row, long balance) {
        switch (EstateView.click(row.owned(), row.cost(), balance)) {
            case OPEN -> open = Optional.of(row.id());
            case BUY -> {
                effects.asked(row, Enums.BuyAmount.ONE, ticks);
                PacketDistributor.sendToServer(new EstateBuyPayload(row.id(), Enums.BuyAmount.ONE));
            }
            case NOTHING -> {}
        }
    }

    /** A click on a holding's page. */
    private boolean onHolding(CodexHost current, EstateRow row, double x, double y) {
        if (y >= 9 && y < 21) {
            if (x >= EstateDraw.LEFT && x < EstateDraw.LEFT + 40) {
                open = Optional.empty();
                return true;
            }
            int width = current.font().width("<  >");
            if (x >= EstateDraw.RIGHT - width - 2 && x < EstateDraw.RIGHT + 2) {
                step(x < EstateDraw.RIGHT - width / 2.0 ? -1 : 1);
                return true;
            }
        }
        if (HoldingPage.onCollect(row, x, y)) {
            effects.collecting(
                    new Collection(Optional.of(row.id()), row.stored(), current.balance(), 48, 140),
                    ticks);
            PacketDistributor.sendToServer(new EstateCollectPayload(Optional.of(row.id())));
            return true;
        }
        Optional<Enums.BuyAmount> amount = HoldingPage.buyAt(row, x, y, current.balance());
        amount.ifPresent(a -> {
            effects.asked(row, a, ticks);
            PacketDistributor.sendToServer(new EstateBuyPayload(row.id(), a));
        });
        return amount.isPresent();
    }

    /** Turns to the owned holding before or after the open one, round the list. */
    private void step(int by) {
        List<EstateRow> owned = rows().stream().filter(r -> r.owned() > 0).toList();
        for (int i = 0; i < owned.size(); i++) {
            if (owned.get(i).id().equals(open.orElse(""))) {
                open = Optional.of(owned.get(Math.floorMod(i + by, owned.size())).id());
                return;
            }
        }
    }

    /** The arrows turn the pages and backspace returns to the index. */
    @Override
    public boolean keyPressed(int key) {
        if (openRow().isEmpty()) return false;
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            open = Optional.empty();
            return true;
        }
        if (key != GLFW.GLFW_KEY_LEFT && key != GLFW.GLFW_KEY_RIGHT) return false;
        step(key == GLFW.GLFW_KEY_LEFT ? -1 : 1);
        return true;
    }

    /** The wheel moves the index. */
    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        if (openRow().isPresent()) return false;
        index.scroll(amount > 0 ? -1 : 1, rows().size());
        return true;
    }
}
