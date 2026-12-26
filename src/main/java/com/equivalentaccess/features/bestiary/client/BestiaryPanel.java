package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.features.bestiary.integration.BestiaryRequestPayload;
import com.equivalentaccess.features.bestiary.integration.BestiaryStatePayload;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexPanel;
import com.equivalentaccess.shared.platform.ModIds;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/** The Bestiary tab: a parchment journal. */
final class BestiaryPanel implements CodexPanel {
    private final JournalBook book = new JournalBook();
    private final ContentsPage contents = new ContentsPage(book);
    private Optional<CodexHost> host = Optional.empty();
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
        contents.render(current, g, mx, my, pt);
    }

    /** A left click on a filter picks it. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        return button == 0 && host.map(open -> contents.clickFilter(open, mx, my)).orElse(false);
    }

    /** The wheel moves through the lines. */
    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        contents.scroll(amount > 0 ? -1 : 1);
        return true;
    }
}
