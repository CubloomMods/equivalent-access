package com.equivalentaccess.features.value;

import java.util.Map;

/** Where item values come from. */
public interface ValueRepository {
    /** Item id to value in copper, each at least 1. */
    Map<String, Long> all();
}
