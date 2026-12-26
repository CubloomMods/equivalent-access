package com.equivalentaccess.features.economy.account;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.account.domain.states.ClientAccountState;
import com.equivalentaccess.features.economy.account.game.payloads.BalancePayload;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import com.equivalentaccess.shared.platform.handlers.GameThreadHandler;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashSet;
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

/**
 * Every player's balance, learned, favourite and locked items: saved with the player and kept after
 * death.
 */
public final class AccountSlice implements FeatureSlice {
    /** Where the account's saved player data is registered. */
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.Mod.MOD_ID);

    /** A player's copper. */
    public static final Supplier<AttachmentType<Long>> BALANCE =
            ATTACHMENTS.register(
                    "balance",
                    () ->
                            AttachmentType.builder(() -> 0L)
                                    .serialize(Codec.LONG)
                                    .copyOnDeath()
                                    .build());

    /** The ids of the items a player has sold at least once. */
    public static final Supplier<AttachmentType<Set<String>>> LEARNED = itemIds("learned_items");

    /** The ids of the items a player pinned. */
    public static final Supplier<AttachmentType<Set<String>>> FAVOURITES =
            itemIds("favourite_items");

    /** The ids of the item kinds a player locked against selling. */
    public static final Supplier<AttachmentType<Set<String>>> LOCKED = itemIds("locked_items");

    /** A saved set of item ids that stays with the player after death. */
    private static Supplier<AttachmentType<Set<String>>> itemIds(String name) {
        return ATTACHMENTS.register(
                name,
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
    }

    /** Every player's account, handed to the features that charge or pay. */
    private final AccountsService accounts = new AccountsService();

    /** What this client was last told about its own account. */
    private final ClientAccountState client = new ClientAccountState();

    /** The accounts on the server. */
    public AccountsService accounts() {
        return accounts;
    }

    /** What this client knows of its own account. */
    public ClientAccountState client() {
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
                            (p, ctx) ->
                                    GameThreadHandler.run(
                                            ctx, () -> client.setBalance(p.balance())));
                });
        NeoForge.EVENT_BUS.addListener(
                PlayerEvent.PlayerLoggedInEvent.class,
                event -> {
                    if (!(event.getEntity() instanceof ServerPlayer player)) return;
                    long balance = accounts.of(player).balance();
                    PacketDistributor.sendToPlayer(player, new BalancePayload(balance));
                });
    }
}
