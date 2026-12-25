package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.features.codex.integration.ClientCodex;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Adds the price lines to the tooltip of every item. */
final class PriceTooltips {
    private final ClientCodex codex;
    private final CodexSettings settings;

    PriceTooltips(ClientCodex codex, CodexSettings settings) {
        this.codex = codex;
        this.settings = settings;
    }

    void add(ItemTooltipEvent event) {
        Minecraft game = Minecraft.getInstance();
        var level = game.level;
        // tooltips are also built while the game loads, before there is a world or a price
        if (level == null || event.getItemStack().isEmpty()) return;
        // without a player the game is indexing tooltips for the creative search, off this thread
        if (event.getEntity() == null) return;
        boolean inCodex = game.screen instanceof CodexScreen;
        if (!inCodex && !settings.priceTooltips()) return;
        codex.prices()
                .ifPresent(prices ->
                        event.getToolTip()
                                .addAll(
                                        SaleHint.lines(
                                                prices,
                                                codex::isLocked,
                                                event.getItemStack(),
                                                level.registryAccess(),
                                                inCodex,
                                                Screen.hasShiftDown())));
    }
}
