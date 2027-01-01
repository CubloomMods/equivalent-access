package com.equivalentaccess.features.chronicle.client.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

/**
 * A button over something the page draws itself. It shows nothing of its own, and gives that place
 * the mouse, Tab, Enter and the narrator.
 */
public final class HitButtonWidget extends AbstractButton {
    /** What pressing it does. */
    private final Runnable action;

    /** A button at a place on the screen. */
    HitButtonWidget(int x, int y, int width, int height, Runnable action) {
        super(x, y, width, height, Component.empty());
        this.action = action;
        this.visible = false;
    }

    /** Shows it with what the narrator says, or hides it. */
    public void offer(boolean shown, Component spoken) {
        visible = shown;
        setMessage(spoken);
    }

    /** Does what it is for. */
    @Override
    public void onPress() {
        action.run();
    }

    /** The page draws what is under it. */
    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {}

    /** The Chronicle plays its own sounds. */
    @Override
    public void playDownSound(SoundManager sounds) {}

    /** Reads it as a button. */
    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        defaultButtonNarrationText(out);
    }
}
