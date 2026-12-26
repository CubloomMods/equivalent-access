package com.equivalentaccess.features.codex.shop.domain;

/** How often the buyer has bought entries that have a limit. */
public interface PurchaseRecords {
    /** Times this entry was bought. */
    int bought(String shopId, String entryId);

    /** Counts one more purchase. */
    void record(String shopId, String entryId);
}
