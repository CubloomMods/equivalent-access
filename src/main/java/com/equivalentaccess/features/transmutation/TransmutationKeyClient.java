package com.equivalentaccess.features.transmutation;

import com.equivalentaccess.core.constants.CodexConstants;
import com.equivalentaccess.features.account.ClientAccount;
import com.equivalentaccess.shared.codex.HubTab;
import com.equivalentaccess.shared.codex.HubTabs;
import com.mojang.blaze3d.platform.InputConstants;
import moze_intel.projecte.gameObjs.gui.GUITransmutation;
import net.minecraft.Util;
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
 * Client-only: the one Codex key, the Exchange tab, and the swap that shows our Codex window
 * instead of ProjectE's Transmutation screen when the key asked for it. A Transmutation Table or
 * tablet keeps ProjectE's own screen. ProjectE still opens, owns and syncs its menu; only the
 * screen on top of it is ours.
 */
final class TransmutationKeyClient {
    /** The key that opens the Codex. */
    static final KeyMapping KEY =
            new KeyMapping(
                    "key.equivalent_access.open_codex",
                    KeyConflictContext.IN_GAME,
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_APOSTROPHE,
                    "key.categories.equivalent_access");

    private final CodexRequest request = new CodexRequest();
    private final HubTabs tabs;
    private final ClientAccount account;

    /** Adds its tab to {@code tabs}. */
    TransmutationKeyClient(HubTabs tabs, ClientAccount account) {
        this.tabs = tabs;
        this.account = account;
    }

    /** Registers the key, the tab and the screen swap. */
    void register(IEventBus modBus) {
        modBus.addListener(RegisterKeyMappingsEvent.class, e -> e.register(KEY));
        tabs.register(
                new HubTab(
                        CodexConstants.TRANSMUTATION_TAB,
                        "tab.equivalent_access.transmutation",
                        "projecte:transmutation_table",
                        0,
                        host -> new ExchangePanel((CodexScreen) host)));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, e -> onTick());
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, this::onOpening);
    }

    private void onTick() {
        Minecraft mc = Minecraft.getInstance();
        while (KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                request.make(Util.getMillis());
                PacketDistributor.sendToServer(new OpenTransmutationPayload());
            }
        }
    }

    /**
     * ProjectE built its own screen for the menu the key asked for: hand the same menu to the Codex
     * window instead.
     */
    private void onOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof GUITransmutation original
                && request.take(Util.getMillis())) {
            Minecraft mc = Minecraft.getInstance();
            event.setNewScreen(
                    new CodexScreen(
                            tabs,
                            account,
                            original.getMenu(),
                            mc.player.getInventory(),
                            original.getTitle()));
        }
    }
}
