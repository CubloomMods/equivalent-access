package com.equivalentaccess.features.account;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.shared.platform.GameThread;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Every player's balance and learned items: saved with the player and kept after death. */
public final class AccountSlice implements FeatureSlice {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ModConstants.MOD_ID);

    static final Supplier<AttachmentType<Long>> BALANCE =
            ATTACHMENTS.register(
                    "balance",
                    () ->
                            AttachmentType.builder(() -> 0L)
                                    .serialize(Codec.LONG)
                                    .copyOnDeath()
                                    .build());

    static final Supplier<AttachmentType<Set<String>>> LEARNED =
            ATTACHMENTS.register(
                    "learned_items",
                    () ->
                            AttachmentType.<Set<String>>builder(
                                            () -> (Set<String>) new HashSet<String>())
                                    .serialize(
                                            Codec.STRING
                                                    .listOf()
                                                    .xmap(
                                                            l -> (Set<String>) new HashSet<>(l),
                                                            ArrayList::new))
                                    .copyOnDeath()
                                    .build());

    private final Accounts accounts = new Accounts();
    private final ClientAccount client = new ClientAccount();

    /** The accounts on the server. */
    public Accounts accounts() {
        return accounts;
    }

    /** What this client knows of its own account. */
    public ClientAccount client() {
        return client;
    }

    /** Returns "account". */
    @Override
    public String name() {
        return "account";
    }

    /** Registers the saved data, the messages and the sync when a player joins. */
    @Override
    public void registerCommon(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        modBus.addListener(
                RegisterPayloadHandlersEvent.class,
                event -> {
                    var registrar = event.registrar("1");
                    registrar.playToClient(
                            BalancePayload.TYPE,
                            BalancePayload.CODEC,
                            (p, ctx) -> GameThread.run(ctx, () -> client.setBalance(p.balance())));
                    registrar.playToClient(
                            LearnedPayload.TYPE,
                            LearnedPayload.CODEC,
                            (p, ctx) -> GameThread.run(ctx, () -> client.setLearned(p.itemIds())));
                });
        NeoForge.EVENT_BUS.addListener(
                PlayerEvent.PlayerLoggedInEvent.class,
                event -> {
                    if (!(event.getEntity() instanceof ServerPlayer player)) return;
                    Account account = accounts.of(player);
                    PacketDistributor.sendToPlayer(player, new BalancePayload(account.balance()));
                    PacketDistributor.sendToPlayer(
                            player, new LearnedPayload(List.copyOf(player.getData(LEARNED.get()))));
                });
    }
}
