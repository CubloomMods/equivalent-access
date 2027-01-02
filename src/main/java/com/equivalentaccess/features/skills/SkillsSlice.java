package com.equivalentaccess.features.skills;

import com.equivalentaccess.app.TabSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.client.registries.HubTabsRegistry;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.features.economy.game.services.PlayerStatsService;
import com.equivalentaccess.features.skills.client.handlers.SkillsTabHandler;
import com.equivalentaccess.features.skills.data.parsers.SchoolParser;
import com.equivalentaccess.features.skills.data.repositories.JsonSchoolRepository;
import com.equivalentaccess.features.skills.game.payloads.SkillsButtonPayload;
import com.equivalentaccess.features.skills.game.payloads.SkillsBuyPayload;
import com.equivalentaccess.features.skills.game.payloads.SkillsRequestPayload;
import com.equivalentaccess.features.skills.game.payloads.SkillsStatePayload;
import com.equivalentaccess.features.skills.game.services.SkillService;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import com.equivalentaccess.shared.settings.states.SwitchState;
import com.equivalentaccess.shared.throttles.RequestThrottle;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Schools of skills, one file each in {@code config/equivalent_access/skills/}, sold rank by rank
 * from the Codex.
 */
public final class SkillsSlice implements TabSlice {
    /** What the player sees and buys. */
    private final SkillService service;

    /** Notices when the world switches the feature. */
    private final SwitchState switched;

    /** Keeps the schools from being asked for too often. */
    private final RequestThrottle requests = new RequestThrottle(Constants.Skills.REQUEST_TICKS);

    /** Keeps purchases apart in time. */
    private final RequestThrottle purchases = new RequestThrottle(Constants.Skills.ACTION_TICKS);

    /** What the client does with the schools, only there. */
    private Optional<Consumer<SkillsStatePayload>> client = Optional.empty();

    /** Skills paid from {@code accounts}, whose conditions may read {@code stats}. */
    public SkillsSlice(
            AccountsService accounts,
            PlayerStatsService stats,
            ConfigSourcesService sources,
            BooleanSupplier on) {
        this.switched = new SwitchState(on);
        this.service =
                new SkillService(
                        new JsonSchoolRepository(
                                sources.directory(Constants.Skills.FOLDER, SchoolParser::parse),
                                () -> System.nanoTime() / 1_000_000),
                        accounts,
                        stats,
                        on);
    }

    /** Returns "skills". */
    @Override
    public String name() {
        return "skills";
    }

    /** Adds the messages and listeners both sides need. */
    @Override
    public void registerCommon(IEventBus modBus) {
        modBus.addListener(RegisterPayloadHandlersEvent.class, this::registerMessages);
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, this::onJoined);
        NeoForge.EVENT_BUS.addListener(PlayerContainerEvent.Open.class, this::onCodexOpened);
        NeoForge.EVENT_BUS.addListener(
                ServerTickEvent.Post.class,
                e -> {
                    if (!switched.changed()) return;
                    e.getServer().getPlayerList().getPlayers().forEach(service::sendState);
                });
        NeoForge.EVENT_BUS.addListener(
                PlayerEvent.Clone.class,
                event -> {
                    if (!event.isWasDeath()
                            && event.getOriginal() instanceof ServerPlayer original) {
                        service.keepHealth(original);
                    }
                });
        NeoForge.EVENT_BUS.addListener(
                PlayerEvent.PlayerRespawnEvent.class,
                event -> {
                    if (event.getEntity() instanceof ServerPlayer player) service.reapply(player);
                });
        NeoForge.EVENT_BUS.addListener(
                PlayerEvent.PlayerLoggedOutEvent.class,
                event -> {
                    service.forget(event.getEntity().getUUID());
                    requests.forget(event.getEntity().getUUID());
                    purchases.forget(event.getEntity().getUUID());
                });
    }

    /** Adds the Skills tab, on a client. */
    @Override
    public void registerTabs(IEventBus modBus, HubTabsRegistry tabs) {
        SkillsTabHandler page = new SkillsTabHandler();
        page.register(tabs);
        client = Optional.of(page::handle);
    }

    /** Sends the schools on joining, so that the first Codex opens with its tab. */
    private void onJoined(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            service.sendState(player);
        }
    }

    /** Tells an opening Codex about the schools, so that it knows whether to offer the tab. */
    private void onCodexOpened(PlayerContainerEvent.Open event) {
        if (event.getContainer() instanceof CodexSessionState
                && event.getEntity() instanceof ServerPlayer player) {
            service.sendState(player);
        }
    }

    /** Registers what the client and server say to each other. */
    private void registerMessages(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(
                SkillsRequestPayload.TYPE,
                SkillsRequestPayload.CODEC,
                (payload, context) ->
                        GameThreadHandler.run(
                                context,
                                () -> {
                                    if (context.player() instanceof ServerPlayer player
                                            && CodexSessionState.isOpenFor(player)
                                            && requests.allows(
                                                    player.getUUID(),
                                                    player.server.getTickCount())) {
                                        service.sendState(player);
                                    }
                                }));
        registrar.playToServer(
                SkillsBuyPayload.TYPE,
                SkillsBuyPayload.CODEC,
                (payload, context) ->
                        GameThreadHandler.run(
                                context,
                                () -> {
                                    if (context.player() instanceof ServerPlayer player
                                            && CodexSessionState.isOpenFor(player)
                                            && purchases.allows(
                                                    player.getUUID(),
                                                    player.server.getTickCount())) {
                                        service.buy(player, payload.schoolId(), payload.target());
                                    }
                                }));
        registrar.playToServer(
                SkillsButtonPayload.TYPE,
                SkillsButtonPayload.CODEC,
                (payload, context) ->
                        GameThreadHandler.run(
                                context,
                                () -> {
                                    if (context.player() instanceof ServerPlayer player
                                            && CodexSessionState.isOpenFor(player)
                                            && purchases.allows(
                                                    player.getUUID(),
                                                    player.server.getTickCount())) {
                                        service.press(
                                                player, payload.schoolId(), payload.skillId());
                                    }
                                }));
        registrar.playToClient(
                SkillsStatePayload.TYPE,
                SkillsStatePayload.CODEC,
                (payload, context) ->
                        GameThreadHandler.run(
                                context, () -> client.ifPresent(c -> c.accept(payload))));
    }
}
