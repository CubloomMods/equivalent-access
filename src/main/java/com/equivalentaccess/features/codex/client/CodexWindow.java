package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.domain.ClientFeedback;
import com.equivalentaccess.features.codex.domain.HubTab;
import com.equivalentaccess.features.codex.domain.HubTabs;
import com.equivalentaccess.features.codex.integration.ClientCodex;
import com.equivalentaccess.features.codex.integration.CodexMenu;
import com.equivalentaccess.features.codex.integration.CodexThemes;
import com.equivalentaccess.features.economy.account.domain.states.ClientAccountState;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** What a physical client adds for the Codex: the key, the collection tab, the screen and theme. */
public final class CodexWindow {
    /** Holds functions only: never made. */
    private CodexWindow() {}

    /** Registers them all. */
    public static void register(
            IEventBus modBus,
            HubTabs tabs,
            CodexThemes themes,
            Supplier<MenuType<CodexMenu>> menu,
            ClientAccountState account,
            ClientCodex codex,
            ClientFeedback feedback) {
        CodexSettings settings = new CodexSettings();
        CodexSounds sounds = new CodexSounds(settings);
        feedback.use(sounds::play, settings::notices);
        PriceTooltips tooltips = new PriceTooltips(codex, settings);
        ModContainer mod = ModLoadingContext.get().getActiveContainer();
        mod.registerConfig(ModConfig.Type.CLIENT, settings.spec());
        mod.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        tabs.register(
                new HubTab(
                        Constants.Codex.COLLECTION_TAB,
                        "tab.equivalent_access.collection",
                        "minecraft:book",
                        0,
                        host -> new CollectionPanel((CodexScreen) host, codex)));
        modBus.addListener(RegisterKeyMappingsEvent.class, e -> e.register(CodexKey.KEY));
        modBus.addListener(
                RegisterClientReloadListenersEvent.class, e -> e.registerReloadListener(themes));
        modBus.addListener(
                RegisterMenuScreensEvent.class,
                e ->
                        e.register(
                                menu.get(),
                                (CodexMenu opened, Inventory inventory, Component title) ->
                                        new CodexScreen(
                                                tabs, themes, account, codex, sounds, opened,
                                                inventory, title)));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, e -> CodexKey.onTick());
        NeoForge.EVENT_BUS.addListener(ItemTooltipEvent.class, tooltips::add);
    }
}
