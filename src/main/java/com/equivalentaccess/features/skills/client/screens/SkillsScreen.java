package com.equivalentaccess.features.skills.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.client.screens.CodexPanelScreen;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.skills.client.calculators.SkillCardCalculator;
import com.equivalentaccess.features.skills.client.calculators.SkillFocusCalculator;
import com.equivalentaccess.features.skills.client.calculators.SkillsLayoutCalculator;
import com.equivalentaccess.features.skills.client.entities.SkillCardEntity;
import com.equivalentaccess.features.skills.client.entities.SkillTargetEntity;
import com.equivalentaccess.features.skills.client.renderers.SkillsRenderer;
import com.equivalentaccess.features.skills.client.states.SkillsPageState;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.game.payloads.SkillsBuyPayload;
import com.equivalentaccess.features.skills.game.payloads.SkillsRequestPayload;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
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

    /** The window, kept for clicks. */
    private Optional<CodexHostScreen> window = Optional.empty();

    /** A page over {@code schools}, keeping its place in {@code state}. */
    public SkillsScreen(Supplier<List<SchoolViewEntity>> schools, SkillsPageState state) {
        this.schools = schools;
        this.state = state;
    }

    /** Remembers the window; the page has no widgets of its own. */
    @Override
    public void init(CodexHostScreen host) {
        window = Optional.of(host);
    }

    /** Asks for the schools, as what the player has may have changed. */
    @Override
    public void onShow() {
        PacketDistributor.sendToServer(new SkillsRequestPayload());
    }

    /** The wheel, or a ring with its card, and the name under the mouse. */
    @Override
    public void render(
            CodexHostScreen host, GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        List<SchoolViewEntity> all = schools.get();
        if (all.isEmpty()) return;
        List<SkillTargetEntity> targets = SkillsLayoutCalculator.targets(all, state);
        Optional<SkillTargetEntity> under =
                targets.stream()
                        .filter(t -> t.holds(mouseX - host.left(), mouseY - host.top()))
                        .findFirst();
        Optional<SchoolViewEntity> school = state.school(all);
        if (school.isEmpty()) {
            under.ifPresent(t -> state.point(t.key()));
            renderer.wheel(host, g, all, state.pointed(all).orElseThrow(), targets);
            focused().ifPresent(t -> renderer.focus(host, g, t));
            return;
        }
        SchoolViewEntity shown = school.get();
        Optional<SkillCardEntity> card = card(host, shown);
        renderer.ring(host, g, shown, state.rank(shown), card.isPresent(), all, targets);
        card.ifPresent(c -> renderer.card(host, g, c));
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
                SkillsLayoutCalculator.targets(schools.get(), state).stream()
                        .filter(t -> t.holds(mouseX - host.left(), mouseY - host.top()))
                        .findFirst();
        state.focus(Optional.empty());
        hit.ifPresent(t -> press(host, t));
        return hit.isPresent();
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
        if (on.isEmpty()) return false;
        SkillTargetEntity target = on.get();
        press(host, target);
        switch (target.kind()) {
            case SCHOOL, PREVIOUS, NEXT -> {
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
            case BACK, RANK, BUTTON -> {}
        }
        return true;
    }

    /** One step back, with the keyboard on what was left. */
    private boolean back(CodexHostScreen host) {
        Optional<String> card = state.card();
        Optional<SchoolViewEntity> school = state.school(schools.get());
        if (!state.back()) return false;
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
                                            c.button().name().toLowerCase(Locale.ROOT))))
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
        List<SchoolViewEntity> all = schools.get();
        switch (target.kind()) {
            case SCHOOL, PREVIOUS, NEXT ->
                    all.stream()
                            .filter(s -> s.id().equals(target.key()))
                            .findFirst()
                            .ifPresent(state::open);
            case BACK -> state.back();
            case SEAL, SKILL -> state.toggle(target.key());
            case RANK -> state.show(Integer.parseInt(target.key()));
            case BUTTON -> buy(host);
        }
        host.play(
                target.kind() == Enums.SkillTarget.BUTTON
                        ? Constants.Codex.CLICK_SOUND
                        : Constants.Codex.PAGE_SOUND);
    }

    /** Asks the server for what the open card offers, when it offers to be bought. */
    private void buy(CodexHostScreen host) {
        state.school(schools.get())
                .ifPresent(school ->
                        card(host, school)
                                .filter(c -> c.button() == Enums.CardButton.BUY)
                                .ifPresent(c ->
                                        PacketDistributor.sendToServer(
                                                new SkillsBuyPayload(school.id(), c.target()))));
    }

    /** The open card of this school, if any. */
    private Optional<SkillCardEntity> card(CodexHostScreen host, SchoolViewEntity school) {
        return state.card()
                .flatMap(target ->
                        SkillCardCalculator.card(
                                school, state.rank(school), target, host.balance()));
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
            case BACK -> Optional.of(SkillsRenderer.words("back"));
            case SCHOOL, BUTTON -> Optional.empty();
        };
    }
}
