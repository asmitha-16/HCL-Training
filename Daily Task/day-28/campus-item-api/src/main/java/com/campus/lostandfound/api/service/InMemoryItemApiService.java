package com.campus.lostandfound.api.service;

import com.campus.lostandfound.api.dto.ItemDtos.*;
import com.campus.lostandfound.api.mapper.ItemDtoMapper;
import com.campus.lostandfound.api.model.FoundItemEntity;
import com.campus.lostandfound.api.model.LostReportEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class InMemoryItemApiService {

    private static final Set<String> VALID_LOST_STATUSES = Set.of(
            "REPORTED", "MATCHED", "CLAIM_PENDING", "HANDED_OVER", "CLOSED", "EXPIRED"
    );
    private static final Set<String> VALID_FOUND_STATUSES = Set.of(
            "IN_CUSTODY", "CLAIM_PENDING", "CLAIM_APPROVED", "HANDED_OVER", "EXPIRED_FOR_DONATION"
    );

    private final Map<String, LostReportEntity> lostStore = new ConcurrentHashMap<>();
    private final Map<String, FoundItemEntity> foundStore = new ConcurrentHashMap<>();
    private final AtomicInteger lostSeq = new AtomicInteger(1025);
    private final AtomicInteger foundSeq = new AtomicInteger(2033);
    private final ItemDtoMapper mapper;

    public InMemoryItemApiService(ItemDtoMapper mapper) {
        this.mapper = mapper;
        seedDefaults();
    }

    private void seedDefaults() {
        lostStore.put("LOST-1001", new LostReportEntity(
                "LOST-1001", "USR-001", "ELECTRONICS", "LOC-LIB-01",
                "MacBook Air M2 13-inch", "Left on quiet reading desk",
                LocalDate.of(2026, 11, 28), "Apple", "Space Gray",
                new BigDecimal("1199.00"), "MATCHED", Instant.now()
        ));
        lostStore.put("LOST-1007", new LostReportEntity(
                "LOST-1007", "USR-009", "SPORTS_EQUIPMENT", "LOC-SPT-01",
                "Yonex Astrox 88D Badminton Racket", "Left on court 2 bench",
                LocalDate.of(2026, 12, 2), "Yonex", "Ruby Red",
                new BigDecimal("180.00"), "REPORTED", Instant.now()
        ));

        foundStore.put("FOUND-2024", new FoundItemEntity(
                "FOUND-2024", "USR-021", "SPORTS_EQUIPMENT", "LOC-SPT-01",
                "Red/Black Yonex Badminton Racket", "Found at court 2 seating",
                LocalDate.of(2026, 12, 2), LocalDate.of(2027, 1, 31),
                "LOCKER-SEC-D03", "Yellow overgrip + BG65 string",
                "/photos/original/2024.png", "/photos/masked/2024.png",
                "CLAIM_PENDING", Instant.now()
        ));
        foundStore.put("FOUND-2028", new FoundItemEntity(
                "FOUND-2028", "USR-022", "ELECTRONICS", "LOC-LIB-01",
                "TP-Link Nano Wi-Fi USB Adapter", "Found at library workstation 3",
                LocalDate.of(2026, 12, 5), LocalDate.of(2027, 2, 3),
                "LOCKER-SEC-A09", "Tiny blue LED cap intact",
                "/photos/original/2028.png", "/photos/masked/2028.png",
                "IN_CUSTODY", Instant.now()
        ));
    }

    // --- Lost Reports (FR1) ---

    public List<LostReportResponse> searchLost(String category, String status, String location, String keyword) {
        return lostStore.values().stream()
                .filter(r -> category == null || category.isBlank() || r.getCategoryCode().equalsIgnoreCase(category))
                .filter(r -> status == null || status.isBlank() || r.getStatus().equalsIgnoreCase(status))
                .filter(r -> location == null || location.isBlank() || r.getLocationCode().equalsIgnoreCase(location))
                .filter(r -> keyword == null || keyword.isBlank()
                        || r.getTitle().toLowerCase().contains(keyword.toLowerCase())
                        || r.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .sorted(Comparator.comparing(LostReportEntity::getId))
                .map(mapper::toLostResponse)
                .toList();
    }

    public LostReportResponse getLostById(String id) {
        LostReportEntity e = lostStore.get(id);
        if (e == null) throw new NoSuchElementException("Lost report not found: " + id);
        return mapper.toLostResponse(e);
    }

    public LostReportResponse createLost(CreateLostReportRequest req) {
        if (req.title() == null || req.title().isBlank() || req.categoryCode() == null || req.categoryCode().isBlank()
                || req.locationCode() == null || req.locationCode().isBlank()) {
            throw new IllegalArgumentException("title, categoryCode, and locationCode are required");
        }
        if (req.estimatedValue() != null && req.estimatedValue().compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainValidationException("estimatedValue must be >= 0");
        }
        String id = "LOST-" + lostSeq.incrementAndGet();
        LostReportEntity e = mapper.toLostEntity(id, req);
        lostStore.put(id, e);
        return mapper.toLostResponse(e);
    }

    public LostReportResponse replaceLost(String id, UpdateLostReportRequest req) {
        LostReportEntity e = lostStore.get(id);
        if (e == null) throw new NoSuchElementException("Lost report not found: " + id);
        if (req.title() == null || req.title().isBlank() || req.categoryCode() == null || req.categoryCode().isBlank()
                || req.locationCode() == null || req.locationCode().isBlank()) {
            throw new IllegalArgumentException("title, categoryCode, and locationCode are required");
        }
        if (req.estimatedValue() != null && req.estimatedValue().compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainValidationException("estimatedValue must be >= 0");
        }
        e.setCategoryCode(req.categoryCode().trim().toUpperCase());
        e.setLocationCode(req.locationCode().trim().toUpperCase());
        e.setTitle(req.title().trim());
        e.setDescription(req.description() != null ? req.description().trim() : "");
        if (req.lostDate() != null) e.setLostDate(req.lostDate());
        e.setBrand(req.brand() != null ? req.brand().trim() : "");
        e.setColor(req.color() != null ? req.color().trim() : "");
        if (req.estimatedValue() != null) e.setEstimatedValue(req.estimatedValue());
        return mapper.toLostResponse(e);
    }

    public LostReportResponse patchLostStatus(String id, PatchLostStatusRequest req) {
        LostReportEntity e = lostStore.get(id);
        if (e == null) throw new NoSuchElementException("Lost report not found: " + id);
        if (req.status() == null || !VALID_LOST_STATUSES.contains(req.status().trim().toUpperCase())) {
            throw new DomainValidationException("Invalid lost report status: " + req.status());
        }
        if ("HANDED_OVER".equals(e.getStatus())) {
            throw new IllegalStateException("Cannot modify terminal HANDED_OVER report: " + id);
        }
        e.setStatus(req.status().trim().toUpperCase());
        return mapper.toLostResponse(e);
    }

    public void deleteLost(String id) {
        LostReportEntity existing = lostStore.get(id);
        if (existing == null) throw new NoSuchElementException("Lost report not found: " + id);
        if ("HANDED_OVER".equals(existing.getStatus()) || "CLAIM_PENDING".equals(existing.getStatus())) {
            throw new IllegalStateException("Cannot delete lost report in active/terminal custody state: " + existing.getStatus());
        }
        lostStore.remove(id);
    }

    // --- Found Items (FR2 & NFR-P1) ---

    public List<FoundItemResponse> searchFound(String category, String status, String location, String keyword, boolean isSecurity) {
        return foundStore.values().stream()
                .filter(f -> category == null || category.isBlank() || f.getCategoryCode().equalsIgnoreCase(category))
                .filter(f -> status == null || status.isBlank() || f.getStatus().equalsIgnoreCase(status))
                .filter(f -> location == null || location.isBlank() || f.getLocationCode().equalsIgnoreCase(location))
                .filter(f -> keyword == null || keyword.isBlank()
                        || f.getTitle().toLowerCase().contains(keyword.toLowerCase())
                        || f.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .sorted(Comparator.comparing(FoundItemEntity::getId))
                .map(f -> mapper.toFoundResponse(f, isSecurity))
                .toList();
    }

    public FoundItemResponse getFoundById(String id, boolean isSecurity) {
        FoundItemEntity e = foundStore.get(id);
        if (e == null) throw new NoSuchElementException("Found item not found: " + id);
        return mapper.toFoundResponse(e, isSecurity);
    }

    public FoundItemResponse createFound(CreateFoundItemRequest req, boolean isSecurity) {
        if (req.title() == null || req.title().isBlank() || req.categoryCode() == null || req.categoryCode().isBlank()
                || req.locationCode() == null || req.locationCode().isBlank()
                || req.custodyLockerId() == null || req.custodyLockerId().isBlank()) {
            throw new IllegalArgumentException("title, categoryCode, locationCode, and custodyLockerId are required");
        }
        String id = "FOUND-" + foundSeq.incrementAndGet();
        FoundItemEntity e = mapper.toFoundEntity(id, req);
        foundStore.put(id, e);
        return mapper.toFoundResponse(e, isSecurity);
    }

    public FoundItemResponse replaceFound(String id, UpdateFoundItemRequest req, boolean isSecurity) {
        FoundItemEntity e = foundStore.get(id);
        if (e == null) throw new NoSuchElementException("Found item not found: " + id);
        if (req.title() == null || req.title().isBlank() || req.categoryCode() == null || req.categoryCode().isBlank()) {
            throw new IllegalArgumentException("title and categoryCode are required");
        }
        if (req.status() != null && !VALID_FOUND_STATUSES.contains(req.status().trim().toUpperCase())) {
            throw new DomainValidationException("Invalid found item status: " + req.status());
        }
        e.setCategoryCode(req.categoryCode().trim().toUpperCase());
        if (req.locationCode() != null && !req.locationCode().isBlank()) e.setLocationCode(req.locationCode().trim().toUpperCase());
        e.setTitle(req.title().trim());
        e.setDescription(req.description() != null ? req.description().trim() : "");
        if (req.custodyLockerId() != null && !req.custodyLockerId().isBlank()) e.setCustodyLockerId(req.custodyLockerId().trim().toUpperCase());
        if (req.status() != null) e.setStatus(req.status().trim().toUpperCase());
        return mapper.toFoundResponse(e, isSecurity);
    }

    public void deleteFound(String id) {
        FoundItemEntity existing = foundStore.get(id);
        if (existing == null) throw new NoSuchElementException("Found item not found: " + id);
        if (!"IN_CUSTODY".equals(existing.getStatus())) {
            throw new IllegalStateException("Cannot delete found item while status is " + existing.getStatus());
        }
        foundStore.remove(id);
    }

    public static class DomainValidationException extends RuntimeException {
        public DomainValidationException(String message) {
            super(message);
        }
    }
}
