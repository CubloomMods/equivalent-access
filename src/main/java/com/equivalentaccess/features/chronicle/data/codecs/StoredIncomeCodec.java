package com.equivalentaccess.features.chronicle.data.codecs;

import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;

/** How what each story holds is saved with the player. */
public final class StoredIncomeCodec {
    /** One story's store. */
    private static final Codec<StoredIncomeEntity> ONE =
            RecordCodecBuilder.create(i ->
                    i.group(
                                    Codec.LONG
                                            .fieldOf("copper_ticks")
                                            .forGetter(StoredIncomeEntity::amountTicks),
                                    Codec.LONG
                                            .fieldOf("settled_at")
                                            .forGetter(StoredIncomeEntity::settledAt),
                                    Codec.INT
                                            .optionalFieldOf("cap_minutes", 0)
                                            .forGetter(StoredIncomeEntity::capMinutes))
                            .apply(i, StoredIncomeEntity::new));

    /** Every store by story id, read into a map that can be copied from. */
    public static final Codec<Map<String, StoredIncomeEntity>> INSTANCE =
            Codec.unboundedMap(Codec.STRING, ONE)
                    .xmap(m -> (Map<String, StoredIncomeEntity>) new HashMap<>(m), m -> m);

    /** Only the codec is used. */
    private StoredIncomeCodec() {}
}
