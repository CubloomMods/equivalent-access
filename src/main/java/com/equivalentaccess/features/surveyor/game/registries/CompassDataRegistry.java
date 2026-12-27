package com.equivalentaccess.features.surveyor.game.registries;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.game.codecs.FoundSpotCodec;
import com.equivalentaccess.shared.platform.codecs.CountCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** The compasses of a player, saved with the player. */
public final class CompassDataRegistry {
    /** Where the saved data is registered. */
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.Mod.MOD_ID);

    /** The places whose compass was bought; each counts 1. */
    public static final Supplier<AttachmentType<Map<String, Integer>>> OWNED =
            ATTACHMENTS.register(
                    "compasses_owned",
                    () ->
                            AttachmentType.<Map<String, Integer>>builder(
                                            () -> new HashMap<String, Integer>())
                                    .serialize(CountCodec.INSTANCE)
                                    .copyOnDeath()
                                    .build());

    /** What each compass found last. */
    public static final Supplier<AttachmentType<Map<String, FoundSpotEntity>>> FOUND =
            ATTACHMENTS.register(
                    "compasses_found",
                    () ->
                            AttachmentType.<Map<String, FoundSpotEntity>>builder(
                                            () -> new HashMap<String, FoundSpotEntity>())
                                    .serialize(FoundSpotCodec.BY_PLACE)
                                    .copyOnDeath()
                                    .build());

    /** The places marked as favourites; each counts 1. */
    public static final Supplier<AttachmentType<Map<String, Integer>>> FAVOURITES =
            ATTACHMENTS.register(
                    "compasses_favourite",
                    () ->
                            AttachmentType.<Map<String, Integer>>builder(
                                            () -> new HashMap<String, Integer>())
                                    .serialize(CountCodec.INSTANCE)
                                    .copyOnDeath()
                                    .build());

    /** Holds registrations only: never made. */
    private CompassDataRegistry() {}
}
