package com.equivalentaccess.features.surveyor.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.gateways.CreatureFacesGateway;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.client.screens.CodexPanelScreen;
import com.equivalentaccess.features.codex.client.widgets.SearchBoxWidget;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.surveyor.client.calculators.CompassIconCalculator;
import com.equivalentaccess.features.surveyor.client.calculators.CompassViewCalculator;
import com.equivalentaccess.features.surveyor.client.entities.CompassChoiceEntity;
import com.equivalentaccess.features.surveyor.client.entities.CompassLineEntity;
import com.equivalentaccess.features.surveyor.client.formatters.CompassWordsFormatter;
import com.equivalentaccess.features.surveyor.client.renderers.MetalRenderer;
import com.equivalentaccess.features.surveyor.client.renderers.PickerRenderer;
import com.equivalentaccess.features.surveyor.client.renderers.PlacePageRenderer;
import com.equivalentaccess.features.surveyor.client.states.CompassPageState;
import com.equivalentaccess.features.surveyor.client.states.CompassViewState;
import com.equivalentaccess.features.surveyor.domain.entities.CompassIconsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassMetalsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import com.equivalentaccess.features.surveyor.domain.entities.MetalStandingEntity;
import com.equivalentaccess.features.surveyor.game.payloads.CompassActionPayload;
import com.equivalentaccess.features.surveyor.game.payloads.CompassRequestPayload;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The compass page: a carved board with a picker for the source and one for the dimension, folding
 * categories and a sign for each place.
 */
public final class CompassScreen implements CodexPanelScreen {
    /** The places, as the server last sent them. */
    private final Supplier<List<CompassRowEntity>> rows;

    /** What the player chose. */
    private final CompassPageState state;

    /** Who draws creatures' faces, when a feature does. */
    private final Supplier<Optional<CreatureFacesGateway>> faces;

    /** The pack's icons, as the server last sent them. */
    private final Supplier<CompassIconsEntity> icons;

    /** The pack's shares for the coins, as the server last sent them. */
    private final Supplier<CompassMetalsEntity> metals;

    /** What was worked out from the rows, kept between frames. */
    private final CompassViewState view = new CompassViewState();

    /** The window, kept for clicks. */
    private Optional<CodexHostScreen> window = Optional.empty();

    /** A page over {@code rows}, keeping its choices in {@code state}. */
    public CompassScreen(
            Supplier<List<CompassRowEntity>> rows,
            Supplier<CompassIconsEntity> icons,
            Supplier<CompassMetalsEntity> metals,
            CompassPageState state,
            Supplier<Optional<CreatureFacesGateway>> faces) {
        this.faces = faces;
        this.rows = rows;
        this.icons = icons;
        this.metals = metals;
        this.state = state;
    }

    /** The box that searches every place. */
    private Optional<SearchBoxWidget> searchBox = Optional.empty();

    /** The box that narrows the open picker. */
    private Optional<SearchBoxWidget> pickerBox = Optional.empty();

    /** Adds the search boxes, keeping what was typed. */
    @Override
    public void init(CodexHostScreen host) {
        window = Optional.of(host);
        SearchBoxWidget box = box(host, 17, 33, 128, CompassWordsFormatter.words("search"));
        box.setValue(state.query());
        box.setResponder(state::search);
        box.visible = opened().isEmpty();
        searchBox = Optional.of(box);
        pickerBox = Optional.empty();
        state.picker()
                .ifPresent(picker -> {
                    SearchBoxWidget find =
                            box(
                                    host,
                                    21,
                                    71,
                                    138,
                                    CompassWordsFormatter.words(
                                            picker == Enums.Picker.SOURCE
                                                    ? "find"
                                                    : "find_dimension"));
                    find.setValue(state.pickerQuery());
                    find.setResponder(state::findChoice);
                    host.focus(find);
                    pickerBox = Optional.of(find);
                });
    }

    /** A search box at this spot of the window. */
    private static SearchBoxWidget box(
            CodexHostScreen host, int x, int y, int width, Component words) {
        return host.add(
                new SearchBoxWidget(
                        host.font(),
                        host.left() + x,
                        host.top() + y,
                        width,
                        10,
                        words,
                        host.theme().text(),
                        host.theme().disabled()));
    }

    /** Asks for the list as it may have changed while another tab showed. */
    @Override
    public void onShow() {
        PacketDistributor.sendToServer(new CompassRequestPayload());
    }

    /** The board, the header, the pickers and the list or an open picker's choices. */
    @Override
    public void render(
            CodexHostScreen host, GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int left = host.left();
        int top = host.top();
        sprite(g, "board", left + 7, top + 7, 166, 202);
        Optional<CompassRowEntity> page = opened();
        if (page.isPresent()) {
            PlacePageRenderer.render(host, g, page.get(), state, faces.get(), mouseX, mouseY);
            return;
        }
        header(host, g);
        sprite(g, "search", left + 13, top + 30, 136, 14);
        // the window draws its widgets before the tab, so the board would hide what is typed
        searchBox.ifPresent(box -> box.render(g, mouseX, mouseY, partialTick));
        yoursButton(host, g);
        PickerRenderer.button(
                host,
                g,
                Constants.Compass.SOURCE_X,
                choice(Enums.Picker.SOURCE, state.mod()),
                state.picker().equals(Optional.of(Enums.Picker.SOURCE)));
        PickerRenderer.button(
                host,
                g,
                Constants.Compass.DIMENSION_X,
                choice(Enums.Picker.DIMENSION, state.dimension()),
                state.picker().equals(Optional.of(Enums.Picker.DIMENSION)));
        if (state.picker().isPresent()) {
            picker(host, g, state.picker().get(), mouseX, mouseY, partialTick);
        } else {
            list(host, g);
            footer(host, g);
            headingTooltip(host, g, mouseX, mouseY);
        }
        if (overYours(host, mouseX, mouseY)) {
            g.renderTooltip(host.font(), CompassWordsFormatter.words("yours"), mouseX, mouseY);
        }
    }

    /** A picker, the compass button, a heading or a sign. */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || window.isEmpty()) return false;
        CodexHostScreen host = window.get();
        Optional<CompassRowEntity> page = opened();
        if (page.isPresent()) return clickPage(host, page.get(), mouseX, mouseY);
        for (Enums.Picker picker : Enums.Picker.values()) {
            int x =
                    picker == Enums.Picker.SOURCE
                            ? Constants.Compass.SOURCE_X
                            : Constants.Compass.DIMENSION_X;
            if (PickerRenderer.onButton(host, x, mouseX, mouseY)) {
                state.togglePicker(picker);
                return rebuilt(host, Constants.Codex.PAGE_SOUND);
            }
        }
        if (overYours(host, mouseX, mouseY)) {
            state.toggleYours();
            return rebuilt(host, Constants.Codex.CLICK_SOUND);
        }
        if (state.picker().isPresent()) {
            return clickChoice(host, state.picker().get(), mouseX, mouseY);
        }
        Optional<CompassLineEntity> line = lineAt(host, mouseX, mouseY);
        if (line.isEmpty()) return false;
        Optional<CompassRowEntity> row = line.get().row();
        if (row.isEmpty()) {
            state.toggleGroup(line.get().category());
            host.play(Constants.Codex.PAGE_SOUND);
            return true;
        }
        if (!Screen.hasAltDown() && mouseX < actionLeft(host, row.get())) {
            state.open(row.get().id());
            return rebuilt(host, Constants.Codex.PAGE_SOUND);
        }
        Optional<Enums.CompassAction> action =
                Screen.hasAltDown()
                        ? Optional.of(Enums.CompassAction.FAVOURITE)
                        : state.click(row.get(), PlacePageRenderer.room(host));
        host.play(Constants.Codex.CLICK_SOUND);
        action.ifPresent(asked -> send(row.get().id(), asked));
        return true;
    }

    /** Plays a sound and builds the window again. */
    private static boolean rebuilt(CodexHostScreen host, String sound) {
        host.play(sound);
        host.rebuild();
        return true;
    }

    /**
     * Picks the choice under the mouse; a click outside the list closes it. One on its search box
     * is left to the box.
     */
    private boolean clickChoice(
            CodexHostScreen host, Enums.Picker picker, double mouseX, double mouseY) {
        if (pickerBox.map(box -> box.isMouseOver(mouseX, mouseY)).orElse(false)) return false;
        List<Optional<String>> choices = choices(picker);
        OptionalInt at =
                PickerRenderer.choiceAt(host, mouseX, mouseY, state.pickerScroll(), choices.size());
        if (at.isEmpty()) {
            boolean inside =
                    mouseX >= host.left() + 11
                            && mouseX < host.left() + 169
                            && mouseY >= host.top() + Constants.Compass.PICKER_TOP
                            && mouseY < host.top() + 206;
            if (inside) return true;
            state.closePicker();
            return rebuilt(host, Constants.Codex.PAGE_SOUND);
        }
        Optional<String> picked = choices.get(at.getAsInt());
        if (picker == Enums.Picker.SOURCE) {
            state.pickMod(picked, CompassViewCalculator.dimensions(rows.get(), picked));
        } else {
            state.pickDimension(picked);
        }
        return rebuilt(host, Constants.Codex.CLICK_SOUND);
    }

    /** What a picker offers now. */
    private List<Optional<String>> choices(Enums.Picker picker) {
        boolean source = picker == Enums.Picker.SOURCE;
        return view.choices(
                rows.get(),
                picker,
                state.pickerQuery(),
                state.mod(),
                () ->
                        CompassViewCalculator.choices(
                                source
                                        ? CompassViewCalculator.mods(rows.get())
                                        : CompassViewCalculator.dimensions(rows.get(), state.mod()),
                                state.pickerQuery(),
                                id -> name(picker, Optional.of(id)).getString(),
                                source
                                        ? Constants.Compass.FIRST_SOURCES
                                        : Constants.Compass.FIRST_DIMENSIONS));
    }

    /** A picker's choice with its icon. */
    private CompassChoiceEntity choice(Enums.Picker picker, Optional<String> id) {
        Predicate<String> item =
                each -> BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(each));
        Optional<String> icon =
                picker == Enums.Picker.SOURCE
                        ? CompassIconCalculator.source(id, icons.get(), item)
                        : Optional.of(CompassIconCalculator.dimension(id, icons.get(), item));
        return new CompassChoiceEntity(
                name(picker, id),
                icon,
                picker == Enums.Picker.SOURCE
                        ? id.map(source -> standing(Optional.of(source), Optional.empty()).metal())
                        : Optional.empty());
    }

    /** The name of a picker's choice. */
    private static Component name(Enums.Picker picker, Optional<String> choice) {
        if (picker == Enums.Picker.SOURCE) {
            return choice.<Component>map(id -> Component.literal(CompassWordsFormatter.mod(id)))
                    .orElseGet(() -> CompassWordsFormatter.words("everything"));
        }
        return choice.<Component>map(CompassWordsFormatter::dimension)
                .orElseGet(() -> CompassWordsFormatter.words("anywhere"));
    }

    /** The open picker's choices and its search field. */
    private void picker(
            CodexHostScreen host,
            GuiGraphics g,
            Enums.Picker picker,
            int mouseX,
            int mouseY,
            float partialTick) {
        List<Optional<String>> choices = choices(picker);
        state.scrollPickerBy(0, Math.max(0, choices.size() - Constants.Compass.CHOICES_SHOWN));
        Optional<String> picked = picker == Enums.Picker.SOURCE ? state.mod() : state.dimension();
        PickerRenderer.list(
                host,
                g,
                choices.stream().map(each -> choice(picker, each)).toList(),
                choices.indexOf(picked),
                state.pickerScroll());
        sprite(g, "search", host.left() + 17, host.top() + 68, 146, 14);
        pickerBox.ifPresent(box -> box.render(g, mouseX, mouseY, partialTick));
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
                state.click(row, PlacePageRenderer.room(host))
                        .ifPresent(asked -> send(row.id(), asked));
            }
        }
        return true;
    }

    /** Asks the server to act on a place. */
    private static void send(String id, Enums.CompassAction action) {
        PacketDistributor.sendToServer(new CompassActionPayload(id, action));
    }

    /** Where the part of a sign that acts starts; left of it opens the page. */
    private int actionLeft(CodexHostScreen host, CompassRowEntity row) {
        int width = host.font().width(action(host, row));
        if (row.standing() == Enums.CompassStanding.FOR_SALE) {
            // the price and "buy?" take each other's place, so the wider one counts
            width =
                    Math.max(
                            host.font().width(CompassWordsFormatter.words("buy")),
                            host.font().width(CoinLabelsFormatter.component(row.price())));
        }
        return host.left() + 18 + 138 - width - 4;
    }

    /** What a sign says a click does, or why it cannot take. */
    private Component action(CodexHostScreen host, CompassRowEntity row) {
        return switch (row.standing()) {
            case STORED ->
                    CompassWordsFormatter.words(PlacePageRenderer.room(host) ? "take" : "no_room");
            case CARRIED -> CompassWordsFormatter.words("return");
            case FOR_SALE ->
                    state.asking(row.id())
                            ? CompassWordsFormatter.words("buy")
                            : CoinLabelsFormatter.component(row.price());
        };
    }

    /** Moves the list, or the open picker's choices. */
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (window.isEmpty()) return false;
        if (opened().isPresent()) return true;
        int step = amount > 0 ? -1 : 1;
        if (state.picker().isPresent()) {
            int count = choices(state.picker().get()).size();
            state.scrollPickerBy(step, Math.max(0, count - Constants.Compass.CHOICES_SHOWN));
            return true;
        }
        state.scrollBy(
                step, CompassViewCalculator.lastScroll(lines(), Constants.Compass.LIST_HEIGHT));
        return true;
    }

    /** The lines for what the player chose. */
    private List<CompassLineEntity> lines() {
        return view.lines(rows.get(), state, row -> CompassWordsFormatter.place(row).getString());
    }

    /** The balance, and the page's name while the balance leaves it room. */
    private void header(CodexHostScreen host, GuiGraphics g) {
        Component balance = CoinLabelsFormatter.component(host.balance());
        Component title = CompassWordsFormatter.words("title");
        // the title gives way, as the money matters more
        if (host.font().width(title) + 4 + host.font().width(balance) <= 154) {
            text(host, g, title, host.left() + 13, host.top() + 13, host.theme().title());
        }
        text(
                host,
                g,
                balance,
                host.left() + 167 - host.font().width(balance),
                host.top() + 13,
                host.theme().balance());
    }

    /** The button that lists only the player's compasses, lit while it does. */
    private void yoursButton(CodexHostScreen host, GuiGraphics g) {
        int x = host.left() + 151;
        int y = host.top() + 27;
        g.fill(x, y, x + 18, y + 18, state.yours() ? host.theme().title() : host.theme().line());
        g.renderOutline(x, y, 18, 18, host.theme().title());
        icon(g, Constants.Mod.MOD_ID + ":compass", x + 1, y + 1, 1f);
    }

    /** Whether the mouse is over the compass button. */
    private static boolean overYours(CodexHostScreen host, double mouseX, double mouseY) {
        int x = host.left() + 151;
        int y = host.top() + 27;
        return mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18;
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
        // the last line shows as far as it fits, cut at the bottom edge of the list
        g.enableScissor(host.left(), y, host.left() + host.width(), host.top() + listBottom());
        for (CompassLineEntity line : lines.subList(state.scroll(), lines.size())) {
            if (y >= end) break;
            if (line.row().isPresent()) {
                sign(host, g, line.row().get(), y);
            } else {
                heading(host, g, line, y);
            }
            y += CompassViewCalculator.heightOf(line);
        }
        g.disableScissor();
        scrollbar(host, g, lines);
    }

    /** How far down the list is, when it does not all fit. */
    private void scrollbar(CodexHostScreen host, GuiGraphics g, List<CompassLineEntity> lines) {
        int last = CompassViewCalculator.lastScroll(lines, Constants.Compass.LIST_HEIGHT);
        if (last == 0) return;
        int x = host.left() + 165;
        int top = host.top() + Constants.Compass.LIST_TOP;
        int height = Constants.Compass.LIST_HEIGHT;
        int thumb = Math.max(8, height * (lines.size() - last) / lines.size());
        g.fill(x, top, x + 3, top + height, host.theme().line());
        int at = top + (height - thumb) * state.scroll() / last;
        g.fill(x, at, x + 3, at + thumb, host.theme().title());
    }

    /** A category's board with its icon, count and arrow. */
    private void heading(CodexHostScreen host, GuiGraphics g, CompassLineEntity line, int y) {
        int left = host.left() + 12;
        sprite(g, line.folded() ? "drawer" : "drawer_open", left, y, 150, 16);
        icon(
                g,
                CompassIconCalculator.category(
                        line.category(),
                        icons.get(),
                        each -> BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(each))),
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
        if (!line.category().equals(Constants.Compass.FAVOURITES)) {
            Enums.Metal metal = standing(state.mod(), Optional.of(line.category())).metal();
            MetalRenderer.draw(host, g, metal, left + 126, y + 4);
        }
        g.drawString(
                host.font(),
                line.folded() ? ">" : "v",
                left + 139,
                y + 4,
                host.theme().title(),
                false);
    }

    /** The coin of a source's places, or of one category of them. */
    private MetalStandingEntity standing(Optional<String> source, Optional<String> category) {
        return view.standing(rows.get(), metals.get(), source, category);
    }

    /** The coin of the picked source, else of every place, and how many more the next one takes. */
    private void footer(CodexHostScreen host, GuiGraphics g) {
        MetalStandingEntity standing = standing(state.mod(), Optional.empty());
        int y = host.top() + 196;
        MetalRenderer.draw(host, g, standing.metal(), host.left() + 14, y);
        if (standing.metal() != Enums.Metal.NONE) {
            text(
                    host,
                    g,
                    CompassWordsFormatter.metal("metal", standing.metal()),
                    host.left() + 26,
                    y,
                    host.theme().balance());
        }
        if (standing.next() != Enums.Metal.NONE) {
            Component to = CompassWordsFormatter.metal("to", standing.next(), standing.needed());
            text(host, g, to, host.left() + 167 - host.font().width(to), y, host.theme().muted());
        }
    }

    /** What the next coin of the category under the mouse takes. */
    private void headingTooltip(CodexHostScreen host, GuiGraphics g, int mouseX, int mouseY) {
        lineAt(host, mouseX, mouseY)
                .filter(line -> line.row().isEmpty())
                .filter(line -> !line.category().equals(Constants.Compass.FAVOURITES))
                .ifPresent(line -> {
                    MetalStandingEntity standing =
                            standing(state.mod(), Optional.of(line.category()));
                    Component next =
                            standing.next() == Enums.Metal.NONE
                                    ? CompassWordsFormatter.words("all_yours")
                                    : CompassWordsFormatter.metal(
                                            "more_for", standing.next(), standing.needed());
                    g.renderComponentTooltip(
                            host.font(),
                            List.of(CompassWordsFormatter.category(line.category()), next),
                            mouseX,
                            mouseY);
                });
    }

    /** A place's sign: its name and what a click does. */
    private void sign(CodexHostScreen host, GuiGraphics g, CompassRowEntity row, int y) {
        int left = host.left() + 18;
        boolean owned = row.standing() != Enums.CompassStanding.FOR_SALE;
        sprite(g, owned ? "plank_owned" : "plank", left, y, 144, 11);
        Component action = action(host, row);
        int actionWidth = host.font().width(action);
        String name =
                host.font()
                        .plainSubstrByWidth(
                                CompassWordsFormatter.place(row).getString(), 115 - actionWidth);
        g.drawString(host.font(), name, left + 5, y + 2, host.theme().text(), false);
        if (row.favourite()) star(g, left + 7 + host.font().width(name), y + 1);
        boolean full =
                row.standing() == Enums.CompassStanding.STORED && !PlacePageRenderer.room(host);
        int color =
                !full && (owned || host.balance() >= row.price())
                        ? host.theme().balance()
                        : host.theme().disabled();
        text(host, g, action, left + 138 - actionWidth, y + 2, color);
    }

    /** The mark of a favourite, only on favourites. */
    private static void star(GuiGraphics g, int x, int y) {
        g.blitSprite(ModIdFormatter.id("codex/star"), x, y, 9, 9);
    }

    /** The sign or heading under the mouse. */
    private Optional<CompassLineEntity> lineAt(CodexHostScreen host, double mouseX, double mouseY) {
        if (mouseX < host.left() + 12 || mouseX >= host.left() + 162) return Optional.empty();
        return CompassViewCalculator.lineAt(
                lines(),
                state.scroll(),
                mouseY - host.top() - Constants.Compass.LIST_TOP,
                Constants.Compass.LIST_HEIGHT);
    }

    /** Where the list ends, from the top of the window. */
    private static int listBottom() {
        return Constants.Compass.LIST_TOP + Constants.Compass.LIST_HEIGHT;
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
