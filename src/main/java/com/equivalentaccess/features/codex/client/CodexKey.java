package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.features.codex.integration.OpenCodexPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The key that asks the server for the Codex. */
final class CodexKey {
    /** The key that opens the Codex, only while playing. */
    static final KeyMapping KEY =
            new KeyMapping(
                    "key.equivalent_access.open_codex",
                    KeyConflictContext.IN_GAME,
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_APOSTROPHE,
                    "key.categories.equivalent_access");

    /** Holds functions only: never made. */
    private CodexKey() {}

    /** Sends the request for every press while no screen is open. */
    static void onTick() {
        Minecraft mc = Minecraft.getInstance();
        while (KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                PacketDistributor.sendToServer(new OpenCodexPayload());
            }
        }
    }
}
