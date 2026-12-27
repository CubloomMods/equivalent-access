package com.equivalentaccess.features.surveyor.client.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.entities.HubTabEntity;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.surveyor.client.screens.CompassScreen;
import com.equivalentaccess.features.surveyor.client.states.CompassPageState;
import com.equivalentaccess.features.surveyor.domain.entities.CompassIconsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassMetalsEntity;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import com.equivalentaccess.features.surveyor.game.payloads.CompassStatePayload;
import java.util.List;
import net.minecraft.client.Minecraft;

/** The Compasses tab, and the list the server last sent for it. */
public final class CompassTabHandler {
    /** The places. */
    private List<CompassRowEntity> rows = List.of();

    /** The pack's icons, as the server last sent them. */
    private CompassIconsEntity icons = CompassIconsEntity.NONE;

    /** The pack's shares for the coins, as the server last sent them. */
    private CompassMetalsEntity metals = CompassMetalsEntity.DEFAULT;

    /** The player's choices, kept while the window is closed. */
    private final CompassPageState state = new CompassPageState();

    /** Adds the tab, which shows once the server has named a place. */
    public void register(HubTabsRegistry tabs) {
        tabs.register(
                new HubTabEntity(
                        Constants.Compass.TAB,
                        "tab.equivalent_access.compasses",
                        Constants.Mod.MOD_ID + ":compass",
                        Constants.Compass.TAB_ORDER,
                        host ->
                                new CompassScreen(
                                        () -> rows, () -> icons, () -> metals, state, tabs::faces),
                        () -> !rows.isEmpty()));
    }

    /** Takes the list, and shows or hides the tab when that changes. */
    public void handle(CompassStatePayload payload) {
        boolean offered = !rows.isEmpty();
        rows = payload.rows();
        icons = payload.icons();
        metals = payload.metals();
        if (Minecraft.getInstance().screen instanceof CodexHostScreen host
                && offered == rows.isEmpty()) {
            host.rebuild();
        }
    }
}
