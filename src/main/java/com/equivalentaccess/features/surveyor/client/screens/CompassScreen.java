package com.equivalentaccess.features.surveyor.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.gateways.CreatureFacesGateway;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.client.screens.CodexPanelScreen;
import com.equivalentaccess.features.codex.client.widgets.SearchBoxWidget;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.surveyor.client.calculators.CompassViewCalculator;
import com.equivalentaccess.features.surveyor.client.entities.CompassLineEntity;
import com.equivalentaccess.features.surveyor.client.formatters.CompassWordsFormatter;
import com.equivalentaccess.features.surveyor.client.renderers.PlacePageRenderer;
import com.equivalentaccess.features.surveyor.client.states.CompassPageState;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import com.equivalentaccess.features.surveyor.game.payloads.CompassActionPayload;
import com.equivalentaccess.features.surveyor.game.payloads.CompassRequestPayload;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The compass page: a carved board with dimension ribbons on the left, mod ribbons on the right,
 * folding categories and a sign for each place.
 */
public final class CompassScreen implements CodexPanelScreen {
    /** The places, as the server last sent them. */
    private final Supplier<List<CompassRowEntity>> rows;

    /** What the player chose. */
    private final CompassPageState state;

    /** Who draws creatures' faces, when a feature does. */
    private final Supplier<Optional<CreatureFacesGateway>> faces;

    /** The first ribbon shown on the left and on the right. */
    private final int[] ribbonScroll = new int[2];

    /** The window, kept for clicks. */
    private Optional<CodexHostScreen> window = Optional.empty();

    /** A page over {@code rows}, keeping its choices in {@code state}. */
    public CompassScreen(
            Supplier<List<CompassRowEntity>> rows,
            CompassPageState state,
            Supplier<Optional<CreatureFacesGateway>> faces) {
        this.faces = faces;
        this.rows = rows;
        this.state = state;
    }

    /** Adds the search box, keeping what was typed. */
    @Override
    public void init(CodexHostScreen host) {
        window = Optional.of(host);
        SearchBoxWidget box =
                host.add(
                        new SearchBoxWidget(
                                host.font(),
                                host.left() + 17,
                                host.top() + 33,
                                146,
                                10,
                                CompassWordsFormatter.words("search"),
                                host.theme().text(),
                                host.theme().disabled()));
        box.setValue(state.query());
        box.setResponder(state::search);
        box.visible = opened().isEmpty();
    }

    /** Asks for the list as it may have changed while another tab showed. */
    @Override
    public void onShow() {
        PacketDistributor.sendToServer(new CompassRequestPayload());
    }

    /** The board, the ribbons, the list and the footer. */
    @Override
    public void render(
            CodexHostScreen host, GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int left = host.left();
        int top = host.top();
        sprite(g, "board", left + 7, top + 7, 166, 202);
        Optional<CompassRowEntity> page = opened();
        if (page.isPresent()) {
            PlacePageRenderer.render(host, g, page.get(), state, faces.get(), mouseX, mouseY);
            ribbons(host, g, mouseX, mouseY);
            return;
        }
        title(host, g);
        sprite(g, "search", left + 13, top + 30, 154, 14);
        list(host, g);
        footer(host, g);
        ribbons(host, g, mouseX, mouseY);
    }

    /** A ribbon, a heading or a sign. */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || window.isEmpty()) return false;
        CodexHostScreen host = window.get();
        if (clickRibbon(host, mouseX, mouseY)) {
            host.rebuild();
            return true;
        }
        Optional<CompassRowEntity> page = opened();
        if (page.isPresent()) return clickPage(host, page.get(), mouseX, mouseY);
        Optional<CompassLineEntity> line = lineAt(host, mouseX, mouseY);
        if (line.isEmpty()) return false;
        Optional<CompassRowEntity> row = line.get().row();
        if (row.isEmpty()) {
            state.fold(line.get().category());
            host.play(Constants.Codex.PAGE_SOUND);
            return true;
        }
        if (!Screen.hasAltDown() && mouseX < actionLeft(host, row.get())) {
            state.open(row.get().id());
            host.play(Constants.Codex.PAGE_SOUND);
            host.rebuild();
            return true;
        }
        Optional<Enums.CompassAction> action =
                Screen.hasAltDown()
                        ? Optional.of(Enums.CompassAction.FAVOURITE)
                        : state.click(row.get());
        host.play(Constants.Codex.CLICK_SOUND);
        action.ifPresent(asked -> send(row.get().id(), asked));
        return true;
    }

    /** The place whose page is open, while the server still lists it. */
    private Optional<CompassRowEntity> opened() {
        return state.opened()
                .flatMap(id -> rows.get().stream().filter(row -> row.id().equals(id)).findFirst());
    }

    /** Back, the favourite mark or the button. */
    private boolean clickPage(
            CodexHostScreen host, CompassRowEntity row, double mouseX, double mouseY) {
        Optional<Enums.PlaceSpot> spot =
                PlacePageRenderer.spotAt(host, row, faces.get().isPresent(), mouseX, mouseY);
        if (spot.isEmpty()) return false;
        switch (spot.get()) {
            case BACK -> {
                state.back();
                host.play(Constants.Codex.PAGE_SOUND);
                host.rebuild();
            }
            case STAR -> {
                host.play(Constants.Codex.CLICK_SOUND);
                send(row.id(), Enums.CompassAction.FAVOURITE);
            }
            case BUTTON -> {
                host.play(Constants.Codex.CLICK_SOUND);
                state.click(row).ifPresent(asked -> send(row.id(), asked));
            }
            case CREATURE ->
                    faces.get()
                            .ifPresent(gateway ->
                                    PlacePageRenderer.creature(host, row, mouseX, mouseY)
                                            .ifPresent(id -> gateway.open(host, id)));
        }
        return true;
    }

    /** Asks the server to act on a place. */
    private static void send(String id, Enums.CompassAction action) {
        PacketDistributor.sendToServer(new CompassActionPayload(id, action));
    }

    /** Where the part of a sign that acts starts; left of it opens the page. */
    private static int actionLeft(CodexHostScreen host, CompassRowEntity row) {
        int width =
                row.standing() == Enums.CompassStanding.FOR_SALE
                        ? Math.max(
                                host.font().width(CompassWordsFormatter.words("buy")),
                                host.font().width(CoinLabelsFormatter.component(row.price())))
                        : host.font()
                                .width(
                                        CompassWordsFormatter.words(
                                                row.standing() == Enums.CompassStanding.STORED
                                                        ? "take"
                                                        : "return"));
        return host.left() + 16 + 143 - width - 4;
    }

    /** Moves the list, or the ribbons on the side under the mouse. */
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (window.isEmpty()) return false;
        CodexHostScreen host = window.get();
        if (opened().isPresent()) return true;
        int step = amount > 0 ? -1 : 1;
        if (mouseX < host.left()) return scrollRibbons(0, step, dimensionRibbons().size() + 1);
        if (mouseX >= host.left() + host.width()) return scrollRibbons(1, step, mods().size());
        state.scrollBy(
                step, CompassViewCalculator.lastScroll(lines(), Constants.Compass.LIST_HEIGHT));
        return true;
    }

    /** Moves one side's ribbons. */
    private boolean scrollRibbons(int side, int step, int count) {
        int last = Math.max(0, count - Constants.Compass.RIBBONS_SHOWN);
        ribbonScroll[side] = Math.max(0, Math.min(last, ribbonScroll[side] + step));
        return true;
    }

    /** The lines for what the player chose. */
    private List<CompassLineEntity> lines() {
        return CompassViewCalculator.lines(
                rows.get(), state, row -> CompassWordsFormatter.place(row).getString());
    }

    /** The dimensions some place is in. */
    private List<String> dimensionRibbons() {
        return CompassViewCalculator.dimensions(rows.get());
    }

    /** The mods some place is of. */
    private List<String> mods() {
        return CompassViewCalculator.mods(rows.get());
    }

    /** What is being listed, in two lines at the top. */
    private void title(CodexHostScreen host, GuiGraphics g) {
        Component first =
                state.yours()
                        ? CompassWordsFormatter.words("yours")
                        : state.dimension()
                                .map(CompassWordsFormatter::dimension)
                                .orElseGet(() -> CompassWordsFormatter.words("everywhere"));
        Component second =
                state.mod()
                        .<Component>map(id -> Component.literal(CompassWordsFormatter.mod(id)))
                        .orElseGet(() -> CompassWordsFormatter.words("every_mod"));
        centered(host, g, first, host.top() + 11, host.theme().title());
        centered(host, g, second, host.top() + 20, host.theme().muted());
    }

    /** The headings and signs from the scroll position down. */
    private void list(CodexHostScreen host, GuiGraphics g) {
        List<CompassLineEntity> lines = lines();
        state.scrollBy(0, CompassViewCalculator.lastScroll(lines, Constants.Compass.LIST_HEIGHT));
        if (lines.isEmpty()) {
            centered(
                    host,
                    g,
                    CompassWordsFormatter.words("nothing"),
                    host.top() + Constants.Compass.LIST_TOP + 20,
                    host.theme().muted());
        }
        int y = host.top() + Constants.Compass.LIST_TOP;
        int end = y + Constants.Compass.LIST_HEIGHT;
        for (CompassLineEntity line : lines.subList(state.scroll(), lines.size())) {
            int height = CompassViewCalculator.heightOf(line);
            if (y + height > end) break;
            if (line.row().isPresent()) {
                sign(host, g, line.row().get(), y);
            } else {
                heading(host, g, line, y);
            }
            y += height;
        }
    }

    /** A category's board with its icon, count and arrow. */
    private void heading(CodexHostScreen host, GuiGraphics g, CompassLineEntity line, int y) {
        int left = host.left() + 12;
        sprite(g, line.folded() ? "drawer" : "drawer_open", left, y, 156, 16);
        icon(
                g,
                Constants.Compass.CATEGORY_ICONS.getOrDefault(
                        line.category(), Constants.Compass.CATEGORY_ICON),
                left + 4,
                y + 2,
                0.75f);
        text(
                host,
                g,
                CompassWordsFormatter.category(line.category()),
                left + 20,
                y + 4,
                host.theme().title());
        String count = Integer.toString(line.places());
        g.drawString(
                host.font(),
                count,
                left + 140 - host.font().width(count),
                y + 4,
                host.theme().muted(),
                false);
        g.drawString(
                host.font(),
                line.folded() ? ">" : "v",
                left + 145,
                y + 4,
                host.theme().title(),
                false);
    }

    /** A place's sign: its name and what a click does. */
    private void sign(CodexHostScreen host, GuiGraphics g, CompassRowEntity row, int y) {
        int left = host.left() + 16;
        boolean owned = row.standing() != Enums.CompassStanding.FOR_SALE;
        sprite(g, owned ? "plank_owned" : "plank", left, y, 150, 11);
        Component action =
                switch (row.standing()) {
                    case STORED -> CompassWordsFormatter.words("take");
                    case CARRIED -> CompassWordsFormatter.words("return");
                    case FOR_SALE ->
                            state.asking(row.id())
                                    ? CompassWordsFormatter.words("buy")
                                    : CoinLabelsFormatter.component(row.price());
                };
        int actionWidth = host.font().width(action);
        String name =
                host.font()
                        .plainSubstrByWidth(
                                CompassWordsFormatter.place(row).getString(), 121 - actionWidth);
        g.drawString(host.font(), name, left + 5, y + 2, host.theme().text(), false);
        if (row.favourite()) star(g, left + 7 + host.font().width(name), y + 1);
        int color =
                owned || host.balance() >= row.price()
                        ? host.theme().balance()
                        : host.theme().disabled();
        text(host, g, action, left + 143 - actionWidth, y + 2, color);
    }

    /** The mark of a favourite, only on favourites. */
    private static void star(GuiGraphics g, int x, int y) {
        g.blitSprite(ModIdFormatter.id("codex/star"), x, y, 9, 9);
    }

    /** How many places there are, how many are the player's, and the balance. */
    private void footer(CodexHostScreen host, GuiGraphics g) {
        long yours =
                rows.get().stream()
                        .filter(row -> row.standing() != Enums.CompassStanding.FOR_SALE)
                        .count();
        text(
                host,
                g,
                CompassWordsFormatter.words("count", rows.get().size(), yours),
                host.left() + 13,
                host.top() + 199,
                host.theme().muted());
        Component balance = CoinLabelsFormatter.component(host.balance());
        text(
                host,
                g,
                balance,
                host.left() + 167 - host.font().width(balance),
                host.top() + 199,
                host.theme().balance());
    }

    /** The ribbons outside the window, and the full name of the one under the mouse. */
    private void ribbons(CodexHostScreen host, GuiGraphics g, int mouseX, int mouseY) {
        List<String> dimensions = dimensionRibbons();
        List<String> mods = mods();
        Optional<Component> hovered = Optional.empty();
        for (int i = 0; i < Constants.Compass.RIBBONS_SHOWN; i++) {
            int y = ribbonY(host, i);
            int left = i + ribbonScroll[0];
            if (left <= dimensions.size()) {
                boolean yours = left == 0;
                String id = yours ? "" : dimensions.get(left - 1);
                boolean lit =
                        yours ? state.yours() : state.dimension().map(id::equals).orElse(false);
                int x = host.left() - Constants.Compass.RIBBON_WIDTH;
                ribbon(g, x, y, lit, Constants.Compass.PLAIN_RIBBON_COLOR);
                String icon =
                        yours
                                ? Constants.Mod.MOD_ID + ":compass"
                                : Constants.Compass.DIMENSION_ICONS.getOrDefault(
                                        id, Constants.Compass.DIMENSION_ICON);
                icon(g, icon, x + 2, y + 2, 1f);
                if (over(mouseX, mouseY, x, y)) {
                    hovered =
                            Optional.of(
                                    yours
                                            ? CompassWordsFormatter.words("yours")
                                            : CompassWordsFormatter.dimension(id));
                }
            }
            int right = i + ribbonScroll[1];
            if (right < mods.size()) {
                String id = mods.get(right);
                int x = host.left() + host.width();
                boolean lit = state.mod().map(id::equals).orElse(false);
                ribbon(
                        g,
                        x,
                        y,
                        lit,
                        Constants.Compass.RIBBON_COLORS.get(
                                Math.floorMod(
                                        id.hashCode(), Constants.Compass.RIBBON_COLORS.size())));
                String name = CompassWordsFormatter.mod(id);
                String letters = name.substring(0, Math.min(2, name.length()));
                g.drawString(host.font(), letters, x + 4, y + 6, host.theme().balance(), false);
                if (over(mouseX, mouseY, x, y)) hovered = Optional.of(Component.literal(name));
            }
        }
        hovered.ifPresent(name -> g.renderTooltip(host.font(), name, mouseX, mouseY));
    }

    /** Lights or puts out the ribbon under a click. */
    private boolean clickRibbon(CodexHostScreen host, double mouseX, double mouseY) {
        List<String> dimensions = dimensionRibbons();
        List<String> mods = mods();
        for (int i = 0; i < Constants.Compass.RIBBONS_SHOWN; i++) {
            int y = ribbonY(host, i);
            int left = i + ribbonScroll[0];
            if (left <= dimensions.size()
                    && over(mouseX, mouseY, host.left() - Constants.Compass.RIBBON_WIDTH, y)) {
                if (left == 0) state.pickYours();
                else state.pickDimension(dimensions.get(left - 1));
                host.play(Constants.Codex.PAGE_SOUND);
                return true;
            }
            int right = i + ribbonScroll[1];
            if (right < mods.size() && over(mouseX, mouseY, host.left() + host.width(), y)) {
                state.pickMod(mods.get(right));
                host.play(Constants.Codex.PAGE_SOUND);
                return true;
            }
        }
        return false;
    }

    /** The sign or heading under the mouse. */
    private Optional<CompassLineEntity> lineAt(CodexHostScreen host, double mouseX, double mouseY) {
        if (mouseX < host.left() + 12 || mouseX >= host.left() + 168) return Optional.empty();
        List<CompassLineEntity> lines = lines();
        int y = host.top() + Constants.Compass.LIST_TOP;
        int end = y + Constants.Compass.LIST_HEIGHT;
        for (CompassLineEntity line :
                lines.subList(Math.min(state.scroll(), lines.size()), lines.size())) {
            int height = CompassViewCalculator.heightOf(line);
            if (y + height > end) break;
            if (mouseY >= y && mouseY < y + height) return Optional.of(line);
            y += height;
        }
        return Optional.empty();
    }

    /** The top of the ribbon in a place down the side. */
    private static int ribbonY(CodexHostScreen host, int index) {
        return host.top() + 24 + index * Constants.Compass.RIBBON_STEP;
    }

    /** Whether the mouse is over the ribbon at this corner. */
    private static boolean over(double mouseX, double mouseY, int x, int y) {
        return mouseX >= x
                && mouseX < x + Constants.Compass.RIBBON_WIDTH
                && mouseY >= y
                && mouseY < y + Constants.Compass.RIBBON_WIDTH;
    }

    /** A cloth ribbon in a colour, brighter when lit. */
    private static void ribbon(GuiGraphics g, int x, int y, boolean lit, int color) {
        float light = lit ? 1f : 0.65f;
        g.setColor(
                (color >> 16 & 255) / 255f * light,
                (color >> 8 & 255) / 255f * light,
                (color & 255) / 255f * light,
                1f);
        sprite(g, "ribbon", x, y, Constants.Compass.RIBBON_WIDTH, Constants.Compass.RIBBON_WIDTH);
        g.setColor(1f, 1f, 1f, 1f);
    }

    /** One of the page's pictures, which a resource pack may replace. */
    private static void sprite(GuiGraphics g, String name, int x, int y, int width, int height) {
        g.blitSprite(ModIdFormatter.id("compass/" + name), x, y, width, height);
    }

    /** An item's picture, drawn smaller when asked. */
    private static void icon(GuiGraphics g, String item, int x, int y, float scale) {
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(item)));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1f);
        g.renderItem(stack, 0, 0);
        g.pose().popPose();
    }

    /** Words without a shadow. */
    private static void text(
            CodexHostScreen host, GuiGraphics g, Component words, int x, int y, int color) {
        g.drawString(host.font(), words, x, y, color, false);
    }

    /** Words in the middle of the window. */
    private static void centered(
            CodexHostScreen host, GuiGraphics g, Component words, int y, int color) {
        text(host, g, words, host.left() + (host.width() - host.font().width(words)) / 2, y, color);
    }
}
