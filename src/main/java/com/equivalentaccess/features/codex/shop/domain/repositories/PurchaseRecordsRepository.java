package com.equivalentaccess.features.codex.shop.domain.repositories;

/** How often the buyer has bought entries that have a limit. */
public interface PurchaseRecordsRepository {
    /** Times this entry was bought. */
    int bought(String shopId, String entryId);

    /** Counts one more purchase. */
    void record(String shopId, String entryId);
}
