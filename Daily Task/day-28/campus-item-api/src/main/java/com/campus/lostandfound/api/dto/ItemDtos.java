package com.campus.lostandfound.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class ItemDtos {
    private ItemDtos() {}

    public record CreateLostReportRequest(
            String reporterUserId,
            String categoryCode,
            String locationCode,
            String title,
            String description,
            LocalDate lostDate,
            String brand,
            String color,
            BigDecimal estimatedValue
    ) {}

    public record UpdateLostReportRequest(
            String categoryCode,
            String locationCode,
            String title,
            String description,
            LocalDate lostDate,
            String brand,
            String color,
            BigDecimal estimatedValue
    ) {}

    public record PatchLostStatusRequest(String status) {}

    public record LostReportResponse(
            String id,
            String reporterUserId,
            String categoryCode,
            String locationCode,
            String title,
            String description,
            LocalDate lostDate,
            String brand,
            String color,
            BigDecimal estimatedValue,
            String status,
            Instant createdAt
    ) {}

    public record CreateFoundItemRequest(
            String finderUserId,
            String categoryCode,
            String locationCode,
            String title,
            String description,
            LocalDate foundDate,
            String custodyLockerId,
            String secretVerificationHint,
            String originalPhotoUrl
    ) {}

    public record UpdateFoundItemRequest(
            String categoryCode,
            String locationCode,
            String title,
            String description,
            String custodyLockerId,
            String status
    ) {}

    public record FoundItemResponse(
            String id,
            String categoryCode,
            String locationCode,
            String title,
            String description,
            LocalDate foundDate,
            LocalDate expiryDate,
            String custodyLockerId,
            String photoUrl,
            boolean photoMasked,
            String status,
            Instant createdAt
    ) {}
}
