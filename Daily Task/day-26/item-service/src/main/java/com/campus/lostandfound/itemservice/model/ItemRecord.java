package com.campus.lostandfound.itemservice.model;

import java.time.LocalDate;

public record ItemRecord(
        String id,
        String title,
        String categoryCode,
        String locationCode,
        String custodyLockerId,
        String status,
        LocalDate foundDate
) {}
