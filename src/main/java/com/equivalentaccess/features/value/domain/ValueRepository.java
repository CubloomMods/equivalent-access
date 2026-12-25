package com.equivalentaccess.features.value.domain;

import com.equivalentaccess.shared.money.Copper;
import java.util.Map;

/** Where item values come from. */
public interface ValueRepository {
    /** Item id to value, each above nothing. */
    Map<String, Copper> all();
}
