package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.platform.codecs.CountCodec;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** What the Bestiary keeps in a player's saved data. */
final class BestiaryData {
    /** Where the Bestiary's saved player data is registered. */
    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.Mod.MOD_ID);

    /** Kills of creatures nobody summoned, by creature id. */
    static final Supplier<AttachmentType<Map<String, Integer>>> KILLS = counts("kills");

    /** Kills of summoned creatures, by creature id. */
    static final Supplier<AttachmentType<Map<String, Integer>>> SIGIL_KILLS = counts("sigil_kills");

    /** The items each creature has dropped for the player, by creature id. */
    static final Supplier<AttachmentType<Map<String, List<String>>>> DROPS =
            ATTACHMENTS.register(
                    "drops_seen",
                    () ->
                            AttachmentType.<Map<String, List<String>>>builder(
                                            () -> new HashMap<String, List<String>>())
                                    .serialize(
                                            Codec.unboundedMap(Codec.STRING, Codec.STRING.listOf())
                                                    .xmap(
                                                            m ->
                                                                    (Map<String, List<String>>)
                                                                            new HashMap<>(m),
                                                            m -> m))
                                    .copyOnDeath()
                                    .build());

    /** The creatures the player pinned, by id. */
    static final Supplier<AttachmentType<List<String>>> FAVOURITES =
            ATTACHMENTS.register(
                    "favourite_creatures",
                    () ->
                            AttachmentType.<List<String>>builder(() -> new ArrayList<String>())
                                    .serialize(Codec.STRING.listOf())
                                    .copyOnDeath()
                                    .build());

    /** Milestone rewards given, as creature id, {@code #} and kills. */
    static final Supplier<AttachmentType<List<String>>> CLAIMED =
            ATTACHMENTS.register(
                    "milestones_claimed",
                    () ->
                            AttachmentType.<List<String>>builder(() -> new ArrayList<String>())
                                    .serialize(Codec.STRING.listOf())
                                    .copyOnDeath()
                                    .build());

    /** Registers saved kill counts by creature id, kept after death. */
    private static Supplier<AttachmentType<Map<String, Integer>>> counts(String name) {
        return ATTACHMENTS.register(
                name,
                () ->
                        AttachmentType.<Map<String, Integer>>builder(
                                        () -> new HashMap<String, Integer>())
                                .serialize(CountCodec.INSTANCE)
                                .copyOnDeath()
                                .build());
    }

    /** Holds functions only: never made. */
    private BestiaryData() {}
}
