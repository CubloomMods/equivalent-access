package com.equivalentaccess.features.skills.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.client.screens.CodexPanelScreen;
import com.equivalentaccess.features.codex.client.widgets.SearchBoxWidget;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.skills.client.calculators.SkillCardCalculator;
import com.equivalentaccess.features.skills.client.calculators.SkillFocusCalculator;
import com.equivalentaccess.features.skills.client.calculators.SkillSearchCalculator;
import com.equivalentaccess.features.skills.client.calculators.SkillsLayoutCalculator;
import com.equivalentaccess.features.skills.client.entities.SearchResultEntity;
import com.equivalentaccess.features.skills.client.entities.SkillCardEntity;
import com.equivalentaccess.features.skills.client.entities.SkillTargetEntity;
import com.equivalentaccess.features.skills.client.renderers.SkillsRenderer;
import com.equivalentaccess.features.skills.client.states.SkillsPageState;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.game.payloads.SkillsButtonPayload;
import com.equivalentaccess.features.skills.game.payloads.SkillsBuyPayload;
import com.equivalentaccess.features.skills.game.payloads.SkillsRequestPayload;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The Skills tab: a wheel of schools, and each school as one ring a rank. */
public final class SkillsScreen implements CodexPanelScreen {
    /** The schools, as the server last sent them. */
    private final Supplier<List<SchoolViewEntity>> schools;

    /** What the player looks at. */
    private final SkillsPageState state;

    /** Draws the page. */
    private final SkillsRenderer renderer = new SkillsRenderer();

    /** Ticks since the schools were last asked for. */
    private int waited;

    /** The box of the open search. */
    private Optional<SearchBoxWidget> searchBox = Optional.empty();

    /** The window, kept for clicks. */
    private Optional<CodexHostScreen> window = Optional.empty();

    /** A page over {@code schools}, keeping its place in {@code state}. */
    public SkillsScreen(Supplier<List<SchoolViewEntity>> schools, SkillsPageState state) {
        this.schools = schools;
        this.state = state;
    }

    /** Remembers the window, and adds the search box while the search is open. */
    @Override
    public void init(CodexHostScreen host) {
        window = Optional.of(host);
        state.query()
                .ifPresent(words -> {
                    SearchBoxWidget box =
                            host.add(
                                    new SearchBoxWidget(
                                            host.font(),
                                            host.left() + 14,
                                            host.top() + 12,
                                            132,
                                            10,
                                            SkillsRenderer.words("search"),
                                            host.theme().ink(),
                                            host.theme().inkMuted()));
                    box.setMaxLength(Constants.Skills.LONGEST_QUERY);
                    box.setValue(words);
                    box.setResponder(state::search);
                    host.focus(box);
                    searchBox = Optional.of(box);
                });
    }

    /** The wheel turns through the results. */
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (state.query().isEmpty()) return false;
        state.scrollBy(amount > 0 ? -1 : 1);
        return true;
    }

    /** Asks for the schools, as what the player has may have changed. */
    @Override
    public void onShow() {
        PacketDistributor.sendToServer(new SkillsRequestPayload());
    }

    /** Asks again now and then, as progress changes while the page is open. */
    @Override
    public void tick() {
        if (++waited < Constants.Skills.REFRESH_TICKS) return;
        waited = 0;
        PacketDistributor.sendToServer(new SkillsRequestPayload());
    }

    /** The wheel, or a ring with its card, and the name under the mouse. */
    @Override
    public void render(
            CodexHostScreen host, GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        List<SchoolViewEntity> all = schools.get();
        if (all.isEmpty()) return;
        List<SkillTargetEntity> targets = targets();
        Optional<SkillTargetEntity> under =
                targets.stream()
                        .filter(t -> t.holds(mouseX - host.left(), mouseY - host.top()))
                        .findFirst();
        if (state.query().isPresent()) {
            renderer.search(host, g, found(), targets);
            // the window draws its widgets before the tab, so the board would hide what is typed
            searchBox.ifPresent(box -> box.render(g, mouseX, mouseY, partialTick));
            focused().ifPresent(t -> renderer.focus(host, g, t));
            return;
        }
        Optional<SchoolViewEntity> school = state.school(all);
        if (school.isEmpty()) {
            under.filter(t -> t.kind() == Enums.SkillTarget.SCHOOL)
                    .ifPresent(t -> state.point(t.key()));
            renderer.wheel(host, g, all, state.pointed(all).orElseThrow(), targets);
            focused().ifPresent(t -> renderer.focus(host, g, t));
            return;
        }
        SchoolViewEntity shown = school.get();
        Optional<SkillCardEntity> card = card(host, shown);
        renderer.ring(
                host, g, shown, state.rank(shown), all, SkillsLayoutCalculator.drawn(all, state));
        card.ifPresent(c -> renderer.card(host, g, c, schoolName(c.other())));
        if (card.isEmpty()) {
            state.opened(Util.getMillis()).ifPresent(rank -> renderer.banner(host, g, rank));
        }
        focused().ifPresent(t -> renderer.focus(host, g, t));
        under.flatMap(t -> name(all, shown, t))
                .ifPresent(name -> g.renderTooltip(host.font(), name, mouseX, mouseY));
    }

    /** Presses whatever lies under the mouse. */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || window.isEmpty()) return false;
        CodexHostScreen host = window.get();
        Optional<SkillTargetEntity> hit =
                targets().stream()
                        .filter(t -> t.holds(mouseX - host.left(), mouseY - host.top()))
                        .findFirst();
        state.focus(Optional.empty());
        if (hit.isPresent()) {
            press(host, hit.get());
            return true;
        }
        // a click beside everything, above an open sheet, puts the sheet away
        boolean away =
                state.query().isEmpty()
                        && state.school(schools.get()).isPresent()
                        && state.card().isPresent()
                        && SkillsLayoutCalculator.aboveCard(
                                mouseX - host.left(), mouseY - host.top(), state.cardLines());
        if (away) {
            state.closeCard();
            host.play(Constants.Codex.PAGE_SOUND);
        }
        return away;
    }

    /** Arrows walk, Enter presses, Tab changes part and Backspace goes back. */
    @Override
    public boolean keyPressed(int key) {
        if (window.isEmpty() || schools.get().isEmpty()) return false;
        CodexHostScreen host = window.get();
        return switch (key) {
            case GLFW.GLFW_KEY_LEFT -> walk(host, Enums.FocusMove.LEFT);
            case GLFW.GLFW_KEY_RIGHT -> walk(host, Enums.FocusMove.RIGHT);
            case GLFW.GLFW_KEY_TAB ->
                    walk(
                            host,
                            Screen.hasShiftDown()
                                    ? Enums.FocusMove.BACKWARD
                                    : Enums.FocusMove.ONWARD);
            case GLFW.GLFW_KEY_UP -> turn(host, -1);
            case GLFW.GLFW_KEY_DOWN -> turn(host, 1);
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> enter(host);
            case GLFW.GLFW_KEY_BACKSPACE -> back(host);
            default -> false;
        };
    }

    /** Moves the keyboard; false when Tab leaves the page, so that the window takes over. */
    private boolean walk(CodexHostScreen host, Enums.FocusMove move) {
        Optional<SkillTargetEntity> next = SkillFocusCalculator.move(targets(), focused(), move);
        next.ifPresentOrElse(t -> focus(host, t), () -> state.focus(Optional.empty()));
        return next.isPresent();
    }

    /** Shows the rank above or below, with the keyboard on its first place. */
    private boolean turn(CodexHostScreen host, int step) {
        Optional<SchoolViewEntity> school = state.school(schools.get());
        if (state.query().isPresent()) {
            state.scrollBy(step);
            return true;
        }
        if (school.isEmpty()) return false;
        int next = state.rank(school.get()) + step;
        if (next < 0 || next >= school.get().ranks().size()) return true;
        state.show(next);
        host.play(Constants.Codex.PAGE_SOUND);
        state.focus(Optional.empty());
        walk(host, Enums.FocusMove.RIGHT);
        return true;
    }

    /** Presses what the keyboard is on, and puts it where the next press is wanted. */
    private boolean enter(CodexHostScreen host) {
        Optional<SkillTargetEntity> on = focused();
        if (on.isEmpty() && state.query().isPresent()) {
            return walk(host, Enums.FocusMove.RIGHT);
        }
        if (on.isEmpty()) return false;
        SkillTargetEntity target = on.get();
        press(host, target);
        switch (target.kind()) {
            case SCHOOL -> {
                state.focus(Optional.empty());
                walk(host, Enums.FocusMove.RIGHT);
            }
            case SEAL, SKILL ->
                    targets().stream()
                            .filter(t ->
                                    t.kind() == Enums.SkillTarget.BUTTON
                                            && state.card().isPresent())
                            .findFirst()
                            .ifPresent(t -> focus(host, t));
            case RESULT, BUTTON ->
                    targets().stream()
                            .filter(t -> t.kind() == Enums.SkillTarget.BUTTON)
                            .findFirst()
                            .ifPresentOrElse(
                                    t -> focus(host, t), () -> state.focus(Optional.empty()));
            case CLOSE -> state.focus(Optional.empty());
            case BACK, RANK, PREVIOUS, NEXT, HOME, SEARCH, OTHER_SCHOOL, EXTRA -> {}
        }
        return true;
    }

    /** One step back, with the keyboard on what was left. */
    private boolean back(CodexHostScreen host) {
        Optional<String> card = state.card();
        Optional<SchoolViewEntity> school = state.school(schools.get());
        if (!state.back()) return false;
        host.rebuild();
        host.play(Constants.Codex.PAGE_SOUND);
        String left = card.orElseGet(() -> school.map(SchoolViewEntity::id).orElse(""));
        targets().stream()
                .filter(t -> t.key().equals(left) && SkillFocusCalculator.part(t.kind()) == 0)
                .findFirst()
                .ifPresent(t -> focus(host, t));
        return true;
    }

    /** What can be pointed at now. */
    private List<SkillTargetEntity> targets() {
        // the card's height, and so what lies where, depends on how its lines wrap
        window.ifPresent(host ->
                state.cardLines(
                        state.school(schools.get())
                                .flatMap(school -> card(host, school))
                                .map(card -> card.lines().size())
                                .orElse(0)));
        return SkillsLayoutCalculator.targets(schools.get(), state);
    }

    /** The target the keyboard is on, while it is still there. */
    private Optional<SkillTargetEntity> focused() {
        return state.focus()
                .flatMap(at -> targets().stream().filter(t -> mark(t).equals(at)).findFirst());
    }

    /** Puts the keyboard on a target and has the narrator say what it is. */
    private void focus(CodexHostScreen host, SkillTargetEntity target) {
        state.focus(Optional.of(mark(target)));
        if (target.kind() == Enums.SkillTarget.SCHOOL) state.point(target.key());
        host.minecraft().getNarrator().sayNow(spoken(host, target));
    }

    /** How a target is remembered between layouts. */
    private static String mark(SkillTargetEntity target) {
        return target.kind() + ":" + target.key();
    }

    /** What the narrator says of a target. */
    private Component spoken(CodexHostScreen host, SkillTargetEntity target) {
        List<SchoolViewEntity> all = schools.get();
        Optional<SchoolViewEntity> school = state.school(all);
        if (target.kind() == Enums.SkillTarget.SEARCH) return SkillsRenderer.words("search");
        if (target.kind() == Enums.SkillTarget.RESULT) {
            return found().stream()
                    .filter(r -> r.key().equals(target.key()))
                    .findFirst()
                    .map(r ->
                            (Component)
                                    SkillsRenderer.words(
                                            "narrate.skill", r.skill().name(), r.school().name()))
                    .orElse(Component.empty());
        }
        if (school.isEmpty()) {
            return all.stream()
                    .filter(s -> s.id().equals(target.key()))
                    .findFirst()
                    .map(s -> (Component) Component.literal(s.name()))
                    .orElse(Component.empty());
        }
        SchoolViewEntity shown = school.get();
        if (target.kind() == Enums.SkillTarget.BUTTON) {
            return card(host, shown)
                    .map(c ->
                            SkillsRenderer.words(
                                    "narrate.button",
                                    c.title(),
                                    CoinLabelsFormatter.component(c.price()),
                                    SkillsRenderer.words(
                                            "state." + c.button().name().toLowerCase(Locale.ROOT))))
                    .orElse(Component.empty());
        }
        Component name = name(all, shown, target).orElse(Component.empty());
        return shown.ranks().get(state.rank(shown)).skills().stream()
                .filter(s ->
                        target.kind() == Enums.SkillTarget.SKILL && s.id().equals(target.key()))
                .findFirst()
                .map(s ->
                        SkillsRenderer.words(
                                "narrate.skill",
                                name,
                                SkillsRenderer.words(
                                        "state." + s.state().name().toLowerCase(Locale.ROOT))))
                .map(c -> (Component) c)
                .orElse(name);
    }

    /** Does what a target is for. */
    private void press(CodexHostScreen host, SkillTargetEntity target) {
        switch (target.kind()) {
            case SCHOOL, PREVIOUS, NEXT -> open(target.key());
            case HOME -> state.home();
            case OTHER_SCHOOL ->
                    state.school(schools.get())
                            .flatMap(school -> card(host, school))
                            .ifPresent(c -> open(c.other()));
            case EXTRA ->
                    state.school(schools.get())
                            .ifPresent(school ->
                                    card(host, school).ifPresent(c -> extra(school.id(), c)));
            case SEARCH -> {
                // the magnifier and the close button are one target: the keyboard must not stay
                state.focus(Optional.empty());
                if (state.query().isPresent()) {
                    state.closeSearch();
                } else {
                    state.search("");
                }
                host.rebuild();
            }
            case RESULT ->
                    found().stream()
                            .filter(r -> r.key().equals(target.key()))
                            .findFirst()
                            .ifPresent(r -> {
                                state.show(r.school(), r.rank(), r.skill().id());
                                host.rebuild();
                            });
            case BACK -> state.back();
            case CLOSE -> state.closeCard();
            case SEAL, SKILL -> state.toggle(target.key());
            case RANK -> state.show(Integer.parseInt(target.key()));
            case BUTTON -> button(host);
        }
        host.play(
                target.kind() == Enums.SkillTarget.BUTTON
                        ? Constants.Codex.CLICK_SOUND
                        : Constants.Codex.PAGE_SOUND);
    }

    /** Does what the open card offers: buys, or leads where the way goes on. */
    private void button(CodexHostScreen host) {
        state.school(schools.get())
                .ifPresent(school ->
                        card(host, school)
                                .ifPresent(c -> {
                                    switch (c.button()) {
                                        case BUY ->
                                                PacketDistributor.sendToServer(
                                                        new SkillsBuyPayload(
                                                                school.id(), c.target()));
                                        case GO_SEAL -> {
                                            state.show(Integer.parseInt(c.jump()));
                                            state.toggle("#" + c.jump());
                                        }
                                        case LOCKED, OWNED, EARN -> {}
                                    }
                                }));
    }

    /** Does what the pack's button says: opens its school, or has the server run it. */
    private void extra(String schoolId, SkillCardEntity card) {
        if (card.extraSchool().isEmpty()) {
            PacketDistributor.sendToServer(new SkillsButtonPayload(schoolId, card.target()));
        } else {
            open(card.extraSchool());
        }
    }

    /** Turns to the school with this id. */
    private void open(String id) {
        schools.get().stream().filter(s -> s.id().equals(id)).findFirst().ifPresent(state::open);
    }

    /** What the open search has found. */
    private List<SearchResultEntity> found() {
        return SkillSearchCalculator.search(schools.get(), state.query().orElse(""));
    }

    /** The name of the school with this id, empty when there is none. */
    private String schoolName(String id) {
        return schools.get().stream()
                .filter(s -> s.id().equals(id))
                .map(SchoolViewEntity::name)
                .findFirst()
                .orElse("");
    }

    /** The open card of this school, if any. */
    private Optional<SkillCardEntity> card(CodexHostScreen host, SchoolViewEntity school) {
        return state.card()
                .flatMap(target ->
                        SkillCardCalculator.card(
                                schools.get(), school, state.rank(school), target, host.balance()));
    }

    /** The name of what lies under the mouse. */
    private Optional<Component> name(
            List<SchoolViewEntity> all, SchoolViewEntity school, SkillTargetEntity target) {
        return switch (target.kind()) {
            case SKILL ->
                    school.ranks().get(state.rank(school)).skills().stream()
                            .filter(s -> s.id().equals(target.key()))
                            .findFirst()
                            .map(s -> Component.literal(s.name()));
            case SEAL -> Optional.of(SkillsRenderer.words("seal"));
            case RANK ->
                    Optional.of(
                            Component.literal(
                                    school.ranks().get(Integer.parseInt(target.key())).name()));
            case PREVIOUS, NEXT ->
                    all.stream()
                            .filter(s -> s.id().equals(target.key()))
                            .findFirst()
                            .map(s -> Component.literal(s.name()));
            case BACK, HOME -> Optional.of(SkillsRenderer.words("back"));
            case SEARCH -> Optional.of(SkillsRenderer.words("search"));
            case CLOSE -> Optional.of(SkillsRenderer.words("close"));
            case OTHER_SCHOOL ->
                    all.stream()
                            .filter(s -> s.id().equals(target.key()))
                            .findFirst()
                            .map(s -> Component.literal(s.name()));
            case EXTRA ->
                    school.ranks().get(state.rank(school)).skills().stream()
                            .filter(s -> s.id().equals(target.key()))
                            .findFirst()
                            .map(s -> Component.literal(s.buttonLabel()));
            case SCHOOL, BUTTON, RESULT -> Optional.empty();
        };
    }
}
