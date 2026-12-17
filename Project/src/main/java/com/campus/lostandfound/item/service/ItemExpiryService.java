package com.campus.lostandfound.item.service;

import com.campus.lostandfound.common.status.ItemStatus;
import com.campus.lostandfound.item.model.FoundItem;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Service enforcing FR7: Unclaimed items flagged after 60 days for donation/disposal.
 * Day 14 & 15: Uses Java Streams + Collectors (no external mutation) and java.time.
 */
public class ItemExpiryService {

    public static final int EXPIRY_THRESHOLD_DAYS = 60;

    public record ExpiryScanResult(
            int totalEvaluated,
            int newlyFlaggedForDonation,
            int alreadyExpired,
            int stillActive,
            List<FoundItem> expiredItems,
            String donationBatchManifestId,
            LocalDate scanDate
    ) {}

    private enum ExpiryBucket {
        ALREADY_EXPIRED,
        TERMINAL_CLOSED,
        NEWLY_EXPIRED,
        ACTIVE
    }

    private final AtomicInteger batchCounter = new AtomicInteger(100);

    public ExpiryScanResult processExpiringItems(List<FoundItem> items, LocalDate currentDate) {
        LocalDate effectiveDate = currentDate != null ? currentDate : LocalDate.now();
        if (items == null || items.isEmpty()) {
            return new ExpiryScanResult(0, 0, 0, 0, List.of(), "NONE", effectiveDate);
        }

        String batchId = "DONATION-BATCH-" + batchCounter.incrementAndGet();

        Map<ExpiryBucket, List<FoundItem>> grouped = items.stream()
                .collect(Collectors.groupingBy(item -> classifyItem(item, effectiveDate)));

        List<FoundItem> flaggedList = grouped.getOrDefault(ExpiryBucket.NEWLY_EXPIRED, List.of()).stream()
                .map(item -> {
                    long daysHeld = ChronoUnit.DAYS.between(item.foundDate(), effectiveDate);
                    return item.withStatus(new ItemStatus.ExpiredForDonation(daysHeld, batchId));
                })
                .toList();

        int alreadyExpired = grouped.getOrDefault(ExpiryBucket.ALREADY_EXPIRED, List.of()).size();
        int active = grouped.getOrDefault(ExpiryBucket.ACTIVE, List.of()).size();

        return new ExpiryScanResult(
                items.size(),
                flaggedList.size(),
                alreadyExpired,
                active,
                flaggedList,
                batchId,
                effectiveDate
        );
    }

    public long daysUntilExpiry(FoundItem item, LocalDate referenceDate) {
        Objects.requireNonNull(item, "FoundItem must not be null");
        LocalDate effectiveDate = referenceDate != null ? referenceDate : LocalDate.now();
        LocalDate expiryDate = item.expiryDate() != null
                ? item.expiryDate()
                : item.foundDate().plusDays(EXPIRY_THRESHOLD_DAYS);
        return ChronoUnit.DAYS.between(effectiveDate, expiryDate);
    }

    private ExpiryBucket classifyItem(FoundItem item, LocalDate currentDate) {
        if (item.status() instanceof ItemStatus.ExpiredForDonation) {
            return ExpiryBucket.ALREADY_EXPIRED;
        }
        if (item.status() instanceof ItemStatus.HandedOver || item.status() instanceof ItemStatus.Rejected) {
            return ExpiryBucket.TERMINAL_CLOSED;
        }
        long daysHeld = ChronoUnit.DAYS.between(item.foundDate(), currentDate);
        return daysHeld >= EXPIRY_THRESHOLD_DAYS ? ExpiryBucket.NEWLY_EXPIRED : ExpiryBucket.ACTIVE;
    }
}
