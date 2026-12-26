package com.equivalentaccess.features.income.data;

import com.equivalentaccess.features.income.domain.StoredIncome;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;

/** How what each generator holds is saved with the player. */
public final class StoredIncomeCodec {
    /** One generator's store. */
    private static final Codec<StoredIncome> ONE =
            RecordCodecBuilder.create(i ->
                    i.group(
                                    Codec.LONG
                                            .fieldOf("copper_ticks")
                                            .forGetter(StoredIncome::copperTicks),
                                    Codec.LONG
                                            .fieldOf("settled_at")
                                            .forGetter(StoredIncome::settledAt))
                            .apply(i, StoredIncome::new));

    /** Every store by generator id, read into a map that can be copied from. */
    public static final Codec<Map<String, StoredIncome>> INSTANCE =
            Codec.unboundedMap(Codec.STRING, ONE)
                    .xmap(m -> (Map<String, StoredIncome>) new HashMap<>(m), m -> m);

    /** Only the codec is used. */
    private StoredIncomeCodec() {}
}
