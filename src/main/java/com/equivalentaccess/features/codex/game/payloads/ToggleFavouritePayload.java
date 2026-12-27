package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: flip the favourite mark of an item.
 *
 * @param containerId the open menu
 * @param itemId the item
 */
public record ToggleFavouritePayload(int containerId, String itemId)
        implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<ToggleFavouritePayload> TYPE =
            new Type<>(ModIdFormatter.id("toggle_favourite"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleFavouritePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    ToggleFavouritePayload::containerId,
                    ByteBufCodecs.STRING_UTF8,
                    ToggleFavouritePayload::itemId,
                    ToggleFavouritePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
