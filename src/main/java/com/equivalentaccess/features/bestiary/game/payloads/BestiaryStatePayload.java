package com.equivalentaccess.features.bestiary.game.payloads;

import com.equivalentaccess.features.bestiary.domain.entities.JournalEntity;
import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.features.bestiary.game.codecs.BestiaryRowCodec;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: what this player may see of the Bestiary. */
public record BestiaryStatePayload(List<JournalRowEntity> known, int unknown)
        implements CustomPacketPayload {
    /** Keeps its own copy of the rows. */
    public BestiaryStatePayload {
        known = List.copyOf(known);
    }

    /** The message's registry name. */
    public static final Type<BestiaryStatePayload> TYPE =
            new Type<>(ModIdFormatter.id("bestiary_state"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, BestiaryStatePayload> CODEC =
            StreamCodec.composite(
                    BestiaryRowCodec.CODEC.apply(ByteBufCodecs.list()),
                    BestiaryStatePayload::known,
                    ByteBufCodecs.VAR_INT,
                    BestiaryStatePayload::unknown,
                    BestiaryStatePayload::new);

    /** The message for a journal. */
    public static BestiaryStatePayload of(JournalEntity journal) {
        return new BestiaryStatePayload(journal.known(), journal.unknown());
    }

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
