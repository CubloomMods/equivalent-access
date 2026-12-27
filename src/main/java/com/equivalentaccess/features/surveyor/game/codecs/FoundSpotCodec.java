package com.equivalentaccess.features.surveyor.game.codecs;

import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;

/** How what the compasses found is saved. */
public final class FoundSpotCodec {
    /** One spot. */
    private static final Codec<FoundSpotEntity> SPOT =
            RecordCodecBuilder.create(spot ->
                    spot.group(
                                    Codec.STRING
                                            .fieldOf("dimension")
                                            .forGetter(FoundSpotEntity::dimension),
                                    Codec.INT.fieldOf("x").forGetter(FoundSpotEntity::x),
                                    Codec.INT.fieldOf("z").forGetter(FoundSpotEntity::z))
                            .apply(spot, FoundSpotEntity::new));

    /** Spots by place, read into a map that can be changed. */
    public static final Codec<Map<String, FoundSpotEntity>> BY_PLACE =
            Codec.unboundedMap(Codec.STRING, SPOT)
                    .xmap(m -> (Map<String, FoundSpotEntity>) new HashMap<>(m), m -> m);

    /** Holds codecs only: never made. */
    private FoundSpotCodec() {}
}
