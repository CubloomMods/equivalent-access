package com.equivalentaccess.features.skills.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "send the schools". */
public record SkillsRequestPayload() implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<SkillsRequestPayload> TYPE =
            new Type<>(ModIdFormatter.id("skills_request"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, SkillsRequestPayload> CODEC =
            StreamCodec.unit(new SkillsRequestPayload());

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
