package com.campus.lostandfound.claim.client;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Profile("!mysql")
public class InMemoryItemServiceClient implements ItemServiceClient {

    private final Map<String, ItemSummary> items = new ConcurrentHashMap<>();

    public InMemoryItemServiceClient() {
        items.put("FND-201", new ItemSummary("FND-201", "Apple MacBook Air 13", "IN_CUSTODY", "LOCKER-E10"));
        items.put("FND-202", new ItemSummary("FND-202", "Brown Leather Wallet", "IN_CUSTODY", "LOCKER-W04"));
    }

    @Override
    public Optional<ItemSummary> getFoundItemSummary(String foundId) {
        return Optional.ofNullable(items.get(foundId));
    }

    @Override
    public void updateItemStatus(String foundId, String newStatus) {
        items.computeIfPresent(foundId, (id, cur) ->
                new ItemSummary(cur.foundId(), cur.title(), newStatus, cur.custodyLockerId()));
    }

    @Override
    public long countTotalFoundItems() {
        return items.size();
    }
}
