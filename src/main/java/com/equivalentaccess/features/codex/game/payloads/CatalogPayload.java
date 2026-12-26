package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.features.codex.game.dtos.CatalogEntryDto;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: every item the player can buy. */
public record CatalogPayload(List<CatalogEntryDto> entries) implements CustomPacketPayload {
    /** Keeps its own copy. */
    public CatalogPayload {
        entries = List.copyOf(entries);
    }

    /** The message's registry name. */
    public static final Type<CatalogPayload> TYPE = new Type<>(ModIdFormatter.id("catalog"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, CatalogPayload> CODEC =
            StreamCodec.composite(
                    CatalogEntryDto.CODEC.apply(ByteBufCodecs.list()),
                    CatalogPayload::entries,
                    CatalogPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
