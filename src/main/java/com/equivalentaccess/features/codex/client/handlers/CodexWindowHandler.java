package com.equivalentaccess.features.codex.client.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.entities.HubTabEntity;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.client.screens.CodexScreen;
import com.equivalentaccess.features.codex.client.screens.CollectionScreen;
import com.equivalentaccess.features.codex.client.services.CodexSoundsService;
import com.equivalentaccess.features.codex.domain.services.ClientFeedbackService;
import com.equivalentaccess.features.codex.game.menus.CodexMenu;
import com.equivalentaccess.features.codex.game.services.CodexThemesService;
import com.equivalentaccess.features.codex.game.states.ClientCodexState;
import com.equivalentaccess.features.economy.domain.states.ClientAccountState;
import com.equivalentaccess.shared.settings.repositories.PlayerSettingsRepository;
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
public final class CodexWindowHandler {
    /** Holds functions only: never made. */
    private CodexWindowHandler() {}

    /** Registers them all. */
    public static void register(
            IEventBus modBus,
            HubTabsRegistry tabs,
            CodexThemesService themes,
            Supplier<MenuType<CodexMenu>> menu,
            ClientAccountState account,
            ClientCodexState codex,
            ClientFeedbackService feedback) {
        PlayerSettingsRepository settings = new PlayerSettingsRepository();
        CodexSoundsService sounds = new CodexSoundsService(settings);
        feedback.use(sounds::play, settings::notices, settings::flyingCoins);
        PriceTooltipsHandler tooltips = new PriceTooltipsHandler(codex, settings);
        ModContainer mod = ModLoadingContext.get().getActiveContainer();
        mod.registerConfig(ModConfig.Type.CLIENT, settings.spec());
        mod.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        tabs.register(
                new HubTabEntity(
                        Constants.Codex.COLLECTION_TAB,
                        "tab.equivalent_access.collection",
                        "equivalent_access:codex_tablet",
                        0,
                        host -> new CollectionScreen((CodexScreen) host, codex, feedback)));
        modBus.addListener(RegisterKeyMappingsEvent.class, e -> e.register(CodexKeyHandler.KEY));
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
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, e -> CodexKeyHandler.onTick());
        NeoForge.EVENT_BUS.addListener(ItemTooltipEvent.class, tooltips::add);
    }
}
