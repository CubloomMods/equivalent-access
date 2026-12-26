package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.shared.platform.ModIds;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The client asks to collect one generator's store, or with no id all of them. */
public record LedgerCollectPayload(Optional<String> generatorId) implements CustomPacketPayload {
    /** The message id. */
    public static final Type<LedgerCollectPayload> TYPE = new Type<>(ModIds.id("ledger_collect"));

    /** How it travels. */
    public static final StreamCodec<RegistryFriendlyByteBuf, LedgerCollectPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),
                    LedgerCollectPayload::generatorId,
                    LedgerCollectPayload::new);

    /** The message id. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
