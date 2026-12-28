package com.equivalentaccess.shared.chat;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.chat.client.handlers.ChatClientHandler;
import com.equivalentaccess.shared.chat.client.states.SentChatFiltersState;
import com.equivalentaccess.shared.chat.data.models.ChatFilterModel;
import com.equivalentaccess.shared.chat.data.repositories.JsonChatFilterRepository;
import com.equivalentaccess.shared.chat.domain.repositories.ChatFilterRepository;
import com.equivalentaccess.shared.chat.game.payloads.ChatFiltersPayload;
import com.equivalentaccess.shared.config.datasources.JsonFileDataSource;
import com.equivalentaccess.shared.config.services.ConfigSourcesService;
import com.equivalentaccess.shared.platform.calculators.ModPathCalculator;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** A client-side filter that hides chat lines the pack does not want. */
public final class ChatSlice implements FeatureSlice {
    /** Where the datapacks' filters are read. */
    private final ConfigSourcesService sources;

    /** What takes the server's filters, only on a client. */
    private Optional<Consumer<List<String>>> client = Optional.empty();

    /** A filter whose datapack entries come from {@code sources}. */
    public ChatSlice(ConfigSourcesService sources) {
        this.sources = sources;
    }

    /** Returns "chat". */
    @Override
    public String name() {
        return "chat";
    }

    /** Sends each player the datapacks' filters on joining and after a reload. */
    @Override
    public void registerCommon(IEventBus modBus) {
        modBus.addListener(
                RegisterPayloadHandlersEvent.class,
                event ->
                        event.registrar("1")
                                .playToClient(
                                        ChatFiltersPayload.TYPE,
                                        ChatFiltersPayload.CODEC,
                                        (payload, context) ->
                                                GameThreadHandler.run(
                                                        context,
                                                        () ->
                                                                client.ifPresent(c ->
                                                                        c.accept(
                                                                                payload.hide())))));
        NeoForge.EVENT_BUS.addListener(
                OnDatapackSyncEvent.class,
                event -> {
                    ChatFiltersPayload payload = fromDatapacks();
                    event.getRelevantPlayers()
                            .forEach(p -> PacketDistributor.sendToPlayer(p, payload));
                });
    }

    /** The datapacks' filters; none when they cannot be read. */
    private ChatFiltersPayload fromDatapacks() {
        try {
            return new ChatFiltersPayload(
                    ChatFilterModel.fromLayers(sources.datapackLayers(Constants.Chat.FILE)).hide());
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.error("Could not read the chat filters of the datapacks", ex);
            return new ChatFiltersPayload(List.of());
        }
    }

    /** Loads the filter and listens to the chat. */
    @Override
    public void registerClient(IEventBus modBus) {
        ChatFilterRepository filters =
                new JsonChatFilterRepository(
                        new JsonFileDataSource<>(
                                ModPathCalculator.config(Constants.Chat.FILE),
                                ChatFilterModel::fromJson),
                        () -> System.nanoTime() / 1_000_000);
        SentChatFiltersState sent = new SentChatFiltersState();
        client = Optional.of(sent::replace);
        new ChatClientHandler(filters, sent).register();
    }
}
