package com.equivalentaccess.features.skills.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "buy this skill, or this seal". */
public record SkillsBuyPayload(String schoolId, String target) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<SkillsBuyPayload> TYPE = new Type<>(ModIdFormatter.id("skills_buy"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, SkillsBuyPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    SkillsBuyPayload::schoolId,
                    ByteBufCodecs.STRING_UTF8,
                    SkillsBuyPayload::target,
                    SkillsBuyPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
