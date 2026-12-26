package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: the player's answer to the question before a sale. */
public record ConfirmAnswerPayload(int containerId, int question, boolean sell)
        implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<ConfirmAnswerPayload> TYPE =
            new Type<>(ModIdFormatter.id("confirm_answer"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfirmAnswerPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    ConfirmAnswerPayload::containerId,
                    ByteBufCodecs.VAR_INT,
                    ConfirmAnswerPayload::question,
                    ByteBufCodecs.BOOL,
                    ConfirmAnswerPayload::sell,
                    ConfirmAnswerPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
