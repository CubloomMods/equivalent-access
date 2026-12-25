package com.equivalentaccess.features.transmutation;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.features.account.ClientAccount;
import com.equivalentaccess.shared.codex.HubTabs;
import com.equivalentaccess.shared.platform.GameThread;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Slice: open the Transmutation interface from a rebindable key. */
public final class TransmutationSlice implements FeatureSlice {
    private final TransmutationOpener opener = new TransmutationOpener();
    private final ClientAccount account;

    /** A Codex that shows the balance of {@code account}. */
    public TransmutationSlice(ClientAccount account) {
        this.account = account;
    }

    /** Returns "transmutation". */
    @Override
    public String name() {
        return "transmutation";
    }

    /** Adds the registrations, listeners and messages both sides need. */
    @Override
    public void registerCommon(IEventBus modBus) {
        modBus.addListener(
                RegisterPayloadHandlersEvent.class,
                event ->
                        event.registrar("1")
                                .playToServer(
                                        OpenTransmutationPayload.TYPE,
                                        OpenTransmutationPayload.CODEC,
                                        (payload, ctx) ->
                                                GameThread.run(
                                                        ctx,
                                                        () -> {
                                                            if (ctx.player()
                                                                    instanceof
                                                                    net.minecraft.server.level
                                                                                    .ServerPlayer
                                                                            sp) {
                                                                opener.open(sp);
                                                            }
                                                        })));
    }

    /** Adds what only a physical client has. */
    @Override
    public void registerClient(IEventBus modBus, HubTabs tabs) {
        new TransmutationKeyClient(tabs, account).register(modBus);
    }
}
