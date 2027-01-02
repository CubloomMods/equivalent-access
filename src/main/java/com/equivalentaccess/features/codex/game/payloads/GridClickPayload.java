package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: the grid was clicked with something held.
 *
 * @param containerId the open menu the click was made in
 * @param itemId the item of the cell clicked, empty over a free cell
 * @param one the right button: sell one instead of all
 * @param wholeStack shift was held, for a purchase
 */
public record GridClickPayload(int containerId, String itemId, boolean one, boolean wholeStack)
        implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<GridClickPayload> TYPE = new Type<>(ModIdFormatter.id("grid_click"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, GridClickPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    GridClickPayload::containerId,
                    ByteBufCodecs.STRING_UTF8,
                    GridClickPayload::itemId,
                    ByteBufCodecs.BOOL,
                    GridClickPayload::one,
                    ByteBufCodecs.BOOL,
                    GridClickPayload::wholeStack,
                    GridClickPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
