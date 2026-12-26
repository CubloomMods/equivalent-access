package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: a sale happened and paid this much copper. */
public record SoldPayload(long total) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<SoldPayload> TYPE = new Type<>(ModIdFormatter.id("sold"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, SoldPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_LONG, SoldPayload::total, SoldPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
