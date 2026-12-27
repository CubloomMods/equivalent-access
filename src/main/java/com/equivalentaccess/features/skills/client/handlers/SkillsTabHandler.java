package com.equivalentaccess.features.skills.client.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.entities.HubTabEntity;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.skills.client.screens.SkillsScreen;
import com.equivalentaccess.features.skills.client.states.SkillsPageState;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.game.payloads.SkillsStatePayload;
import java.util.List;
import net.minecraft.client.Minecraft;

/** The Skills tab, and the schools the server last sent for it. */
public final class SkillsTabHandler {
    /** The schools. */
    private List<SchoolViewEntity> schools = List.of();

    /** The player's place, kept while the window is closed. */
    private final SkillsPageState state = new SkillsPageState();

    /** Adds the tab, which shows once the server has named a school. */
    public void register(HubTabsRegistry tabs) {
        tabs.register(
                new HubTabEntity(
                        Constants.Skills.TAB,
                        "tab.equivalent_access.skills",
                        "minecraft:experience_bottle",
                        Constants.Skills.TAB_ORDER,
                        host -> new SkillsScreen(() -> schools, state),
                        () -> !schools.isEmpty()));
    }

    /** Takes the schools, and shows or hides the tab when that changes. */
    public void handle(SkillsStatePayload payload) {
        boolean offered = !schools.isEmpty();
        schools = payload.schools();
        if (Minecraft.getInstance().screen instanceof CodexHostScreen host
                && offered == schools.isEmpty()) {
            host.rebuild();
        }
    }
}
