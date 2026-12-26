package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.features.bestiary.domain.JournalRow;
import com.equivalentaccess.features.bestiary.domain.Progress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** How a {@link JournalRow} goes over the network. */
final class BestiaryRow {
    static final StreamCodec<RegistryFriendlyByteBuf, JournalRow> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    JournalRow::id,
                    ByteBufCodecs.VAR_INT,
                    row -> row.progress().defeated(),
                    ByteBufCodecs.VAR_INT,
                    row -> row.progress().fromSigils(),
                    ByteBufCodecs.VAR_INT,
                    JournalRow::needed,
                    ByteBufCodecs.BOOL,
                    JournalRow::sigil,
                    (id, defeated, fromSigils, needed, sigil) ->
                            new JournalRow(id, new Progress(defeated, fromSigils), needed, sigil));

    private BestiaryRow() {}
}
