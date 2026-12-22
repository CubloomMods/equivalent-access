package com.equivalentaccess.transmutation;

import com.equivalentaccess.core.hub.HubTab;
import com.equivalentaccess.core.hub.HubTabs;
import com.mojang.blaze3d.platform.InputConstants;
import moze_intel.projecte.gameObjs.gui.GUITransmutation;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Client-only: the one Codex key, the Exchange tab, and the swap that shows our Codex window instead of ProjectE's
 * Transmutation screen. ProjectE still opens, owns and syncs its menu; only the screen on top of it is ours.
 */
final class TransmutationKeyClient {
    static final String TAB_ID = "transmutation";

    static final KeyMapping KEY = new KeyMapping(
            "key.equivalent_access.open_codex",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_APOSTROPHE,
            "key.categories.equivalent_access");

    void register(IEventBus modBus) {
        modBus.addListener(RegisterKeyMappingsEvent.class, e -> e.register(KEY));
        HubTabs.register(new HubTab(TAB_ID, "tab.equivalent_access.transmutation", "projecte:transmutation_table", 0,
                host -> new ExchangePanel((CodexScreen) host)));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, e -> onTick());
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, TransmutationKeyClient::onOpening);
    }

    private void onTick() {
        Minecraft mc = Minecraft.getInstance();
        while (KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                PacketDistributor.sendToServer(new OpenTransmutationPayload());
            }
        }
    }

    /** ProjectE built its own screen for the menu the server opened: hand the same menu to the Codex window instead. */
    private static void onOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof GUITransmutation original) {
            Minecraft mc = Minecraft.getInstance();
            event.setNewScreen(new CodexScreen(original.getMenu(), mc.player.getInventory(), original.getTitle()));
        }
    }
}
