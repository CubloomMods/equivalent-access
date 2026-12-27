package com.equivalentaccess.features.bestiary.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.client.renderers.AnswerRenderer;
import com.equivalentaccess.features.bestiary.client.states.JournalBookState;
import com.equivalentaccess.features.bestiary.domain.entities.JournalEntity;
import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.features.bestiary.game.payloads.BestiaryBuyPayload;
import com.equivalentaccess.features.bestiary.game.payloads.BestiaryRequestPayload;
import com.equivalentaccess.features.bestiary.game.payloads.BestiaryStatePayload;
import com.equivalentaccess.features.bestiary.game.payloads.FavouritePayload;
import com.equivalentaccess.features.bestiary.game.payloads.OpenCreaturePayload;
import com.equivalentaccess.features.bestiary.game.payloads.PurchasePayload;
import com.equivalentaccess.features.bestiary.game.payloads.RowPayload;
import com.equivalentaccess.features.bestiary.game.payloads.ToggleCreatureFavouritePayload;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.client.screens.CodexPanelScreen;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The Bestiary tab: a parchment journal, open at its contents or at one creature. */
public final class BestiaryScreen implements CodexPanelScreen {
    /** The journal as the server last told it. */
    private final JournalBookState book = new JournalBookState();

    /** The list of creatures. */
    private final ContentsScreen contents = new ContentsScreen(book);

    /** The page of one creature. */
    private final CreatureScreen page = new CreatureScreen();

    /** The strip that says how a purchase went. */
    private final AnswerRenderer answer = new AnswerRenderer();

    /** The window around the panel, once it was set up. */
    private Optional<CodexHostScreen> host = Optional.empty();

    /** The creature whose page is open; empty on the contents. */
    private Optional<String> open = Optional.empty();

    /** Client ticks counted while waiting for the journal. */
    private int ticks;

    /** Whether the whole journal was asked for and has not arrived. */
    private boolean waiting;

    /** Takes the whole journal the server sent. */
    public void update(BestiaryStatePayload state) {
        book.update(new JournalEntity(state.known(), state.unknown()));
        waiting = false;
    }

    /** Takes one changed line. */
    public void update(RowPayload changed) {
        book.update(changed.row());
    }

    /** Marks a creature pinned or not, as the server decided. */
    public void pinned(FavouritePayload favourite) {
        book.pin(favourite.entityId(), favourite.pinned());
    }

    /** Shows how a purchase went. */
    public void answer(PurchasePayload purchase) {
        answer.show(purchase);
    }

    /**
     * Asks for the whole journal as soon as the tab is shown; after that the server sends only what
     * changes.
     */
    @Override
    public void onShow() {
        waiting = true;
        ask();
    }

    /** Opens a creature's page, asked for from another tab. */
    public void look(String entityId) {
        openAt(Optional.of(entityId));
    }

    /** Asks the server for the whole journal. */
    private static void ask() {
        PacketDistributor.sendToServer(new BestiaryRequestPayload());
    }

    /** Asks again while no answer came: the server ignores requests that follow too closely. */
    @Override
    public void tick() {
        answer.tick();
        if (waiting && ++ticks % Constants.Bestiary.RETRY_TICKS == 0) ask();
    }

    /** Adds the widgets of the open page. */
    @Override
    public void init(CodexHostScreen opened) {
        host = Optional.of(opened);
        contents.init(opened);
        contents.show(open.isEmpty());
    }

    /** Draws the parchment and the open page. */
    @Override
    public void render(CodexHostScreen current, GuiGraphics g, int mx, int my, float pt) {
        g.blitSprite(
                ModIdFormatter.id("codex/paper"),
                current.left() + 8,
                current.top() + 8,
                current.width() - 16,
                current.height() - 16);
        Optional<JournalRowEntity> row = openRow();
        if (row.isPresent()) {
            page.render(current, g, row.get(), mx, my);
            answer.render(current, g);
        } else {
            contents.render(current, g, mx, my, pt);
        }
    }

    /** The line of the open creature, while the journal has it. */
    private Optional<JournalRowEntity> openRow() {
        return open.flatMap(
                id -> book.known().stream().filter(row -> row.id().equals(id)).findFirst());
    }

    /** A filter or a line on the contents page; the index and arrows on a creature's page. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 1 && open.isPresent()) {
            openAt(Optional.empty()); // a right click goes back to the contents
            return true;
        }
        if (button != 0 || host.isEmpty()) return false;
        CodexHostScreen current = host.get();
        if (open.isPresent()) {
            double x = mx - current.left();
            double y = my - current.top();
            if (CreatureScreen.onStar(x, y)) {
                pin(open.get());
                return true;
            }
            return purchase(x, y) || turn(current, x, y);
        }
        if (contents.grabScrollbar(current, mx, my)) return true;
        Optional<String> clicked = contents.clickRow(current, mx, my);
        // alt-click pins, as on the collection page
        clicked.ifPresent(id -> {
            if (Screen.hasAltDown()) {
                pin(id);
            } else {
                openAt(Optional.of(id));
            }
        });
        if (clicked.isPresent()) return true;
        boolean filtered = contents.clickFilter(current, mx, my);
        if (filtered) current.play(Constants.Codex.PAGE_SOUND);
        return filtered;
    }

    /** Asks the server to pin or unpin a creature. */
    private void pin(String entityId) {
        host.ifPresent(current -> current.play(Constants.Codex.CLICK_SOUND));
        PacketDistributor.sendToServer(new ToggleCreatureFavouritePayload(entityId));
    }

    /** Asks for sigils when a buy button was clicked; false elsewhere. */
    private boolean purchase(double x, double y) {
        Optional<JournalRowEntity> row = openRow();
        if (row.isEmpty()) return false;
        OptionalInt count = CreatureScreen.buyAt(row.get(), x, y);
        count.ifPresent(many ->
                PacketDistributor.sendToServer(new BestiaryBuyPayload(row.get().id(), many)));
        return count.isPresent();
    }

    /** Goes back or to the next creature when the top line was clicked there. */
    private boolean turn(CodexHostScreen current, double x, double y) {
        if (y < 12 || y >= 25) return false;
        if (x >= 14 && x < 14 + 40) {
            openAt(Optional.empty());
            return true;
        }
        int right = 166;
        int width = current.font().width("<  >");
        if (x < right - width - 2 || x >= right + 2) return false;
        step(x < right - width / 2.0 ? -1 : 1);
        return true;
    }

    /** Opens the creature before or after the open one, among those the contents list. */
    private void step(int by) {
        List<JournalRowEntity> rows = contents.rows();
        if (rows.isEmpty()) return;
        int at = 0;
        while (at < rows.size() && !rows.get(at).id().equals(open.orElse(""))) at++;
        openAt(Optional.of(rows.get(Math.floorMod(at + by, rows.size())).id()));
    }

    /** The left and right arrows turn a creature's page. */
    @Override
    public boolean keyPressed(int key) {
        if (open.isEmpty() || (key != GLFW.GLFW_KEY_LEFT && key != GLFW.GLFW_KEY_RIGHT)) {
            return false;
        }
        step(key == GLFW.GLFW_KEY_LEFT ? -1 : 1);
        return true;
    }

    /** The scrollbar of the contents follows a drag. */
    @Override
    public void mouseDragged(double mx, double my) {
        host.ifPresent(current -> contents.drag(current, my));
    }

    /** Letting go drops the scrollbar. */
    @Override
    public void mouseReleased() {
        contents.release();
    }

    /** Opens a creature's page, or the contents, and tells the server which is looked at. */
    private void openAt(Optional<String> entityId) {
        if (!entityId.equals(open)) {
            host.ifPresent(current -> current.play(Constants.Codex.PAGE_SOUND));
        }
        entityId.ifPresent(id -> PacketDistributor.sendToServer(new OpenCreaturePayload(id)));
        page.drops().reset();
        answer.clear();
        open = entityId;
        contents.show(open.isEmpty());
    }

    /** The wheel moves through the lines of the contents, or the drops of a page. */
    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        if (open.isEmpty()) {
            contents.scroll(amount > 0 ? -1 : 1);
        } else {
            page.drops().scroll(amount > 0 ? -1 : 1);
        }
        return true;
    }
}
