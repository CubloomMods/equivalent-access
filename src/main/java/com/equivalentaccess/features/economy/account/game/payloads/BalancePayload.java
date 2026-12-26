package com.equivalentaccess.features.economy.account.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: the copper the player holds. */
public record BalancePayload(long balance) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<BalancePayload> TYPE = new Type<>(ModIdFormatter.id("balance"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, BalancePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_LONG, BalancePayload::balance, BalancePayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
