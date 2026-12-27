package com.equivalentaccess.shared.platform.codecs;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;

/** How a map of counts is saved. */
public final class CountCodec {
    /** Reads into a map that can be changed. */
    public static final Codec<Map<String, Integer>> INSTANCE =
            Codec.unboundedMap(Codec.STRING, Codec.INT)
                    .xmap(m -> (Map<String, Integer>) new HashMap<>(m), m -> m);

    /** Holds functions only: never made. */
    private CountCodec() {}
}
