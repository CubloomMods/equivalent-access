package com.equivalentaccess.features.surveyor.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import net.minecraft.client.gui.GuiGraphics;

/** Draws a group's coin with the economy's coin font. */
public final class MetalRenderer {
    /** No instances: only static members. */
    private MetalRenderer() {}

    /** The coin of a metal, dull when none is earned. */
    public static void draw(CodexHostScreen host, GuiGraphics g, Enums.Metal metal, int x, int y) {
        g.drawString(
                host.font(),
                Constants.Compass.METAL_GLYPHS.get(metal),
                x,
                y,
                metal == Enums.Metal.NONE
                        ? Constants.Compass.NO_METAL_TINT
                        : Constants.Compass.METAL_TINT,
                false);
    }
}
