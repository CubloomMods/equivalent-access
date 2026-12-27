package com.equivalentaccess.features.economy.game.registries;

import com.equivalentaccess.core.constants.Constants;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Every player's balance, learned, favourite and locked items: saved with the player and kept after
 * death.
 */
public final class AccountDataRegistry {
    /** Where the account's saved player data is registered. */
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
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

    /** Holds registrations only: never made. */
    private AccountDataRegistry() {}
}
