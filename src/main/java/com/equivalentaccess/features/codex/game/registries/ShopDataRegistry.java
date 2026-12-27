package com.equivalentaccess.features.codex.game.registries;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.platform.codecs.CountCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** How often a player bought each limited shop entry, saved with the player. */
public final class ShopDataRegistry {
    /** Where the saved purchase counts are registered. */
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.Mod.MOD_ID);

    /** "shop/entry" to times bought, kept only for entries that have a limit. */
    public static final Supplier<AttachmentType<Map<String, Integer>>> PURCHASES =
            ATTACHMENTS.register(
                    "shop_purchases",
                    () ->
                            AttachmentType.<Map<String, Integer>>builder(
                                            () -> new HashMap<String, Integer>())
                                    .serialize(CountCodec.INSTANCE)
                                    .copyOnDeath()
                                    .build());

    /** Holds registrations only: never made. */
    private ShopDataRegistry() {}
}
