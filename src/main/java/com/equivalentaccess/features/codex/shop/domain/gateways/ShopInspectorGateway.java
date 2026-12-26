package com.equivalentaccess.features.codex.shop.domain.gateways;

import java.util.List;
import java.util.Map;

/** What only the running game can say about a shop file. */
public interface ShopInspectorGateway {
    /** True when the stack can be built. */
    boolean stackResolves(String stackJson);

    /** True when the command is one the server understands. */
    boolean commandParses(String command);

    /** The ids of facts whose data path is not valid. */
    List<String> invalidFacts(Map<String, String> facts);
}
