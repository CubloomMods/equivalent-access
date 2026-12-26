package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.features.bestiary.domain.JournalRow;
import com.equivalentaccess.features.bestiary.integration.BestiaryBuyPayload;
import com.equivalentaccess.features.bestiary.integration.BestiaryRequestPayload;
import com.equivalentaccess.features.bestiary.integration.BestiaryStatePayload;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexPanel;
import com.equivalentaccess.shared.platform.ModIds;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/** The Bestiary tab: a parchment journal, open at its contents or at one creature. */
final class BestiaryPanel implements CodexPanel {
    private final JournalBook book = new JournalBook();
    private final ContentsPage contents = new ContentsPage(book);
    private final CreaturePage page = new CreaturePage();
    private Optional<CodexHost> host = Optional.empty();
    private Optional<String> open = Optional.empty();
    private int ticks;

    void update(BestiaryStatePayload state) {
        book.update(state.known(), state.unknown());
    }

    /** Asks for the state as soon as the tab is shown. */
    @Override
    public void onShow() {
        PacketDistributor.sendToServer(new BestiaryRequestPayload());
    }

    /** Keeps the page up to date. */
    @Override
    public void tick() {
        if (++ticks % BestiaryConstants.REFRESH_TICKS == 0) onShow();
    }

    /** Adds the widgets of the open page. */
    @Override
    public void init(CodexHost opened) {
        host = Optional.of(opened);
        contents.init(opened);
        contents.show(open.isEmpty());
    }

    /** Draws the parchment and the open page. */
    @Override
    public void render(CodexHost current, GuiGraphics g, int mx, int my, float pt) {
        g.blitSprite(
                ModIds.id("codex/paper"),
                current.left() + 8,
                current.top() + 8,
                current.width() - 16,
                current.height() - 16);
        Optional<JournalRow> row = openRow();
        if (row.isPresent()) {
            page.render(current, g, row.get(), mx, my);
        } else {
            contents.render(current, g, mx, my, pt);
        }
    }

    private Optional<JournalRow> openRow() {
        return open.flatMap(
                id -> book.known().stream().filter(row -> row.id().equals(id)).findFirst());
    }

    /** A filter or a line on the contents page; the index and arrows on a creature's page. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || host.isEmpty()) return false;
        CodexHost current = host.get();
        if (open.isPresent()) {
            double x = mx - current.left();
            double y = my - current.top();
            return purchase(x, y) || turn(current, x, y);
        }
        Optional<String> clicked = contents.clickRow(current, mx, my);
        clicked.ifPresent(id -> openAt(Optional.of(id)));
        return clicked.isPresent() || contents.clickFilter(current, mx, my);
    }

    private boolean purchase(double x, double y) {
        Optional<JournalRow> row = openRow();
        if (row.isEmpty()) return false;
        OptionalInt count = CreaturePage.buyAt(row.get(), x, y);
        count.ifPresent(many ->
                PacketDistributor.sendToServer(new BestiaryBuyPayload(row.get().id(), many)));
        return count.isPresent();
    }

    private boolean turn(CodexHost current, double x, double y) {
        if (y < 12 || y >= 25) return false;
        if (x >= 14 && x < 14 + 40) {
            openAt(Optional.empty());
            return true;
        }
        int right = 166;
        int width = current.font().width("<  >");
        if (x < right - width - 2 || x >= right + 2) return false;
        List<JournalRow> rows = contents.rows();
        int at = 0;
        while (at < rows.size() && !rows.get(at).id().equals(open.orElse(""))) at++;
        if (rows.isEmpty()) return true;
        int step = x < right - width / 2.0 ? -1 : 1;
        openAt(Optional.of(rows.get(Math.floorMod(at + step, rows.size())).id()));
        return true;
    }

    private void openAt(Optional<String> entityId) {
        open = entityId;
        contents.show(open.isEmpty());
    }

    /** The wheel moves through the lines of the contents. */
    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        if (open.isEmpty()) contents.scroll(amount > 0 ? -1 : 1);
        return true;
    }
}
