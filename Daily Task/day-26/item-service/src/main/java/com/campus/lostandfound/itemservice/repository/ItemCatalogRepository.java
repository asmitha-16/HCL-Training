package com.campus.lostandfound.itemservice.repository;

import com.campus.lostandfound.itemservice.model.ItemRecord;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class ItemCatalogRepository {

    private final List<ItemRecord> seedItems = List.of(
            new ItemRecord("FOUND-2001", "Apple MacBook Air 13-inch", "ELECTRONICS", "LOC-LIB-01", "LOCKER-SEC-A01", "HANDED_OVER", LocalDate.of(2026, 11, 28)),
            new ItemRecord("FOUND-2024", "Red/Black Yonex Badminton Racket", "SPORTS_EQUIPMENT", "LOC-SPT-01", "LOCKER-SEC-D03", "CLAIM_PENDING", LocalDate.of(2026, 12, 2)),
            new ItemRecord("FOUND-2028", "TP-Link Nano Wi-Fi USB Adapter", "ELECTRONICS", "LOC-LIB-01", "LOCKER-SEC-A09", "IN_CUSTODY", LocalDate.of(2026, 12, 5))
    );

    public List<ItemRecord> findAll() {
        return seedItems;
    }
}
