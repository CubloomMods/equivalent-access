package com.equivalentaccess.features.skills.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.client.screens.CodexPanelScreen;
import com.equivalentaccess.features.skills.client.calculators.SkillCardCalculator;
import com.equivalentaccess.features.skills.client.calculators.SkillsLayoutCalculator;
import com.equivalentaccess.features.skills.client.entities.SkillCardEntity;
import com.equivalentaccess.features.skills.client.entities.SkillTargetEntity;
import com.equivalentaccess.features.skills.client.renderers.SkillsRenderer;
import com.equivalentaccess.features.skills.client.states.SkillsPageState;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.game.payloads.SkillsBuyPayload;
import com.equivalentaccess.features.skills.game.payloads.SkillsRequestPayload;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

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
            return;
        }
        SchoolViewEntity shown = school.get();
        Optional<SkillCardEntity> card = card(host, shown);
        renderer.ring(host, g, shown, state.rank(shown), card.isPresent(), all, targets);
        card.ifPresent(c -> renderer.card(host, g, c));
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
        hit.ifPresent(t -> press(host, t));
        return hit.isPresent();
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
