package com.equivalentaccess.core.constants;

import java.util.List;
import java.util.Map;

/** The voucher tiers. */
public final class VoucherConstants {
    /** Tier name to the copper a fresh voucher of that tier holds, lowest first. */
    public static final List<Map.Entry<String, Long>> TIERS =
            List.of(
                    Map.entry("bronze", 100L),
                    Map.entry("silver", 1_000L),
                    Map.entry("gold", 10_000L),
                    Map.entry("platinum", 100_000L),
                    Map.entry("diamond", 1_000_000L));

    /** Holds constants only: never made. */
    private VoucherConstants() {}
}
