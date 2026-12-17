package com.campus.lostandfound.claim.client;

import java.util.Optional;

/**
 * Declarative Feign-style client contract: claim-service -> item-service.
 */
public interface ItemServiceClient {

    record ItemSummary(String foundId, String title, String status, String custodyLockerId) {}

    Optional<ItemSummary> getFoundItemSummary(String foundId);

    void updateItemStatus(String foundId, String newStatus);

    long countTotalFoundItems();
}
