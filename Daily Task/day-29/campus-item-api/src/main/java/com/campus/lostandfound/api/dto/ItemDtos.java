package com.campus.lostandfound.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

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

    public record PatchLostReportRequest(
            String title,
            String description,
            String locationCode,
            String status
    ) {}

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

    public record PatchFoundItemRequest(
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

    public record CategoryResponse(
            String code,
            String displayName,
            int defaultExpiryDays,
            List<String> verificationQuestions
    ) {}

    public record LocationResponse(
            String code,
            String buildingName,
            String floorOrZone,
            String custodyDeskRef
    ) {}

    public record MatchSuggestionResponse(
            String lostReportId,
            String foundItemId,
            String foundTitle,
            double overallScore,
            String confidenceLevel,
            String rationale
    ) {}

    public record MatchResultsResponse(
            String lostReportId,
            long executionTimeMs,
            List<MatchSuggestionResponse> matches
    ) {}

    public record SubmitClaimRequest(
            String claimantUserId,
            String lostReportId,
            String verificationAnswer,
            String proofDescription
    ) {}

    public record ClaimResponse(
            String claimId,
            String foundItemId,
            String lostReportId,
            String claimantUserId,
            String status,
            Instant submittedAt
    ) {}
}
