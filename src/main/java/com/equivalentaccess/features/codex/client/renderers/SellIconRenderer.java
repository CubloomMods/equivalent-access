package com.equivalentaccess.features.codex.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.features.codex.game.services.IconsService;
import com.equivalentaccess.features.economy.domain.entities.CoinEntity;
import com.equivalentaccess.features.economy.domain.states.MoneyState;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;

/** Draws the faded picture that says what the empty sell slot is for. */
public final class SellIconRenderer {
    /** No instances: only static members. */
    private SellIconRenderer() {}

    /** The theme's {@code sell} item, else the lowest coin, in the 16 by 16 slot at this corner. */
    public static void draw(GuiGraphics g, Font font, CodexThemeEntity theme, int x, int y) {
        Optional<ItemStack> item =
                IconsService.of(theme.icon(Constants.Codex.SELL_ICON, ""))
                        .filter(stack -> !stack.isEmpty());
        if (item.isPresent()) {
            g.renderFakeItem(item.get(), x, y);
            // vanilla's wash over a ghost ingredient, stronger so it does not pass for an item
            g.fill(RenderType.guiGhostRecipeOverlay(), x, y, x + 16, y + 16, 0x80FFFFFF);
            return;
        }
        CoinEntity coin = MoneyState.current().coins().get(0);
        // without blending the faint colour would be ignored
        RenderSystem.enableBlend();
        g.setColor(1f, 1f, 1f, 0.35f);
        if (coin.icon().isPresent()) {
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().scale(2f, 2f, 1f);
            CoinFlightRenderer.still(g, coin.icon().get(), 0, 0);
            g.pose().popPose();
        } else {
            g.drawCenteredString(font, coin.symbol(), x + 8, y + 4, theme.balance());
        }
        g.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }
}
