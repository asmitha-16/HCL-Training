package com.campus.lostandfound.item.dto;

import com.campus.lostandfound.item.validation.ValidCustodyLocker;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class ItemServiceDtos {
    private ItemServiceDtos() {}

    public record CreateLostReportRequest(
            @Schema(example = "USR-STU-01") @NotBlank String reporterUserId,
            @Schema(example = "ELECTRONICS") @NotBlank String categoryCode,
            @Schema(example = "LOC-LIB-01") @NotBlank String locationCode,
            @Schema(example = "MacBook Air 13") @NotBlank @Size(min = 3, max = 140) String title,
            @Schema(example = "Space gray laptop left on 2nd floor reading table") @NotBlank @Size(min = 10, max = 1000) String description,
            @Schema(example = "2026-12-13") @NotNull @PastOrPresent LocalDate lostDate,
            @Schema(example = "999.00") @NotNull @PositiveOrZero BigDecimal estimatedValue
    ) {}

    public record PatchLostReportRequest(
            String title,
            String description,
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
            BigDecimal estimatedValue,
            String status,
            Instant createdAt
    ) {}

    public record CreateFoundItemRequest(
            @Schema(example = "USR-SEC-01") @NotBlank String finderUserId,
            @Schema(example = "ELECTRONICS") @NotBlank String categoryCode,
            @Schema(example = "LOC-LIB-01") @NotBlank String locationCode,
            @Schema(example = "Apple MacBook Air 13") @NotBlank @Size(min = 3, max = 140) String title,
            @Schema(example = "Found on 2nd floor reading carrel #14") @NotBlank @Size(min = 10, max = 1000) String description,
            @Schema(example = "2026-12-14") @NotNull @PastOrPresent LocalDate foundDate,
            @Schema(example = "LOCKER-E10") @ValidCustodyLocker String custodyLockerId,
            @Schema(example = "GitHub Octocat sticker on lid") @NotBlank @Size(min = 5, max = 255) String secretVerificationHint,
            String originalPhotoUrl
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

    public record MatchSuggestionResponse(
            String lostReportId,
            String foundItemId,
            String foundTitle,
            double overallScore,
            String confidenceLevel,
            String rationale
    ) {}

    public record MatchResultsPayload(
            String lostReportId,
            long executionTimeMs,
            List<MatchSuggestionResponse> matches
    ) {}
}
