package com.equivalentaccess.features.codex.integration;

import com.equivalentaccess.shared.platform.ModIds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: flip the player's mark on an item.
 *
 * @param containerId the open menu
 * @param itemId the item
 * @param lock the lock against selling, or else the favourite mark
 */
public record ToggleMarkPayload(int containerId, String itemId, boolean lock)
        implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<ToggleMarkPayload> TYPE = new Type<>(ModIds.id("toggle_mark"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleMarkPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    ToggleMarkPayload::containerId,
                    ByteBufCodecs.STRING_UTF8,
                    ToggleMarkPayload::itemId,
                    ByteBufCodecs.BOOL,
                    ToggleMarkPayload::lock,
                    ToggleMarkPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
