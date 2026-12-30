package com.equivalentaccess.features.codex.client.handlers;

import com.equivalentaccess.features.codex.client.formatters.SaleHintFormatter;
import com.equivalentaccess.features.codex.client.screens.CodexScreen;
import com.equivalentaccess.features.codex.game.states.ClientCodexState;
import com.equivalentaccess.shared.settings.repositories.PlayerSettingsRepository;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Adds the price lines to the tooltip of every item. */
final class PriceTooltipsHandler {
    /** What this client knows of values and marks. */
    private final ClientCodexState codex;

    /** Whether the player wants these lines. */
    private final PlayerSettingsRepository settings;

    /** Adds prices from this data. */
    PriceTooltipsHandler(ClientCodexState codex, PlayerSettingsRepository settings) {
        this.codex = codex;
        this.settings = settings;
    }

    /** Adds the price lines to an item's tooltip. */
    public void add(ItemTooltipEvent event) {
        Minecraft game = Minecraft.getInstance();
        var level = game.level;
        // tooltips are also built while the game loads, before there is a world or a price
        if (level == null || event.getItemStack().isEmpty()) return;
        // without a player the game is indexing tooltips for the creative search, off this thread
        if (event.getEntity() == null) return;
        boolean inCodex = game.screen instanceof CodexScreen;
        if (!settings.priceTooltips().shows(inCodex, Screen.hasShiftDown())) return;
        codex.prices()
                .ifPresent(prices ->
                        event.getToolTip()
                                .addAll(
                                        SaleHintFormatter.lines(
                                                prices,
                                                codex::isLocked,
                                                event.getItemStack(),
                                                level.registryAccess(),
                                                inCodex,
                                                Screen.hasShiftDown())));
    }
}
