package com.campus.lostandfound.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class CampusOpenApiDtos {
    private CampusOpenApiDtos() {}

    @Schema(description = "FR1 Lost item report intake payload")
    public record CreateLostReportRequest(
            @Schema(example = "USR-STU-01") @NotBlank String reporterUserId,
            @Schema(example = "ELECTRONICS") @NotBlank String categoryCode,
            @Schema(example = "LOC-LIB-01") @NotBlank String locationCode,
            @Schema(example = "MacBook Air 13 Space Gray") @NotBlank String title,
            @Schema(example = "Left near 2nd floor window carrel #14 with GitHub sticker") @NotBlank String description,
            @Schema(example = "2026-12-13") @NotNull LocalDate lostDate,
            @Schema(example = "999.00") @PositiveOrZero BigDecimal estimatedValue
    ) {}

    @Schema(description = "Lost report resource response")
    public record LostReportResponse(
            @Schema(example = "LOST-101") String id,
            @Schema(example = "ELECTRONICS") String categoryCode,
            @Schema(example = "LOC-LIB-01") String locationCode,
            @Schema(example = "MacBook Air 13 Space Gray") String title,
            @Schema(example = "REPORTED") String status,
            Instant createdAt
    ) {}

    @Schema(description = "FR2 Found item custody intake payload")
    public record CreateFoundItemRequest(
            @Schema(example = "USR-SEC-01") @NotBlank String finderUserId,
            @Schema(example = "ELECTRONICS") @NotBlank String categoryCode,
            @Schema(example = "LOC-LIB-01") @NotBlank String locationCode,
            @Schema(example = "Apple MacBook Air 13\"") @NotBlank String title,
            @Schema(example = "2026-12-14") @NotNull LocalDate foundDate,
            @Schema(example = "LOCKER-E10") @NotBlank String custodyLockerId,
            @Schema(example = "GitHub Octocat sticker on lid") @NotBlank String secretVerificationHint
    ) {}

    @Schema(description = "Found item response with NFR-P1 photo masking")
    public record FoundItemResponse(
            @Schema(example = "FND-201") String id,
            @Schema(example = "ELECTRONICS") String categoryCode,
            @Schema(example = "LOCKER-E10") String custodyLockerId,
            @Schema(example = "https://campus.local/photos/masked/fnd-201.png") String photoUrl,
            @Schema(example = "true") boolean photoMasked,
            @Schema(example = "2027-02-12") LocalDate expiryDate,
            @Schema(example = "IN_CUSTODY") String status
    ) {}

    @Schema(description = "FR3 Match suggestion payload")
    public record MatchResultResponse(
            @Schema(example = "FND-201") String foundItemId,
            @Schema(example = "0.94") double overallScore,
            @Schema(example = "HIGH") String confidenceLevel,
            @Schema(example = "Exact category, location, and date match") String rationale
    ) {}

    @Schema(description = "FR4 Ownership claim submission payload")
    public record SubmitClaimRequest(
            @Schema(example = "USR-STU-01") @NotBlank String claimantUserId,
            @Schema(example = "LOST-101") String lostReportId,
            @Schema(example = "GitHub Octocat sticker and scratch on right USB-C") @NotBlank String verificationAnswer
    ) {}

    @Schema(description = "FR6 Claim review action payload")
    public record ReviewClaimRequest(
            @Schema(example = "APPROVED", allowableValues = {"APPROVED", "REJECTED"}) @NotBlank String status,
            @Schema(example = "Verified serial and distinctive sticker") String reviewRemarks
    ) {}

    @Schema(description = "Claim resource response")
    public record ClaimResponse(
            @Schema(example = "CLM-301") String claimId,
            @Schema(example = "FND-201") String foundItemId,
            @Schema(example = "PENDING_VERIFICATION") String status,
            Instant submittedAt
    ) {}

    @Schema(description = "FR5 Security desk handover payload")
    public record CreateHandoverRequest(
            @Schema(example = "CLM-301") @NotBlank String claimId,
            @Schema(example = "STU-2026-0042") @NotBlank String recipientGovIdNo,
            @Schema(example = "LOCKER-E10") @NotBlank String lockerReleased
    ) {}

    @Schema(description = "FR5 Handover confirmation response")
    public record HandoverResponse(
            @Schema(example = "HND-401") String handoverId,
            @Schema(example = "CLM-301") String claimId,
            @Schema(example = "HANDED_OVER") String itemStatus,
            Instant handoverTimestamp
    ) {}

    @Schema(description = "FR7 60-day expiry donation batch manifest")
    public record ExpiryBatchResponse(
            @Schema(example = "BATCH-2026-12-15") String batchId,
            @Schema(example = "3") int flaggedForDonationCount,
            List<String> flaggedItemIds
    ) {}

    @Schema(description = "FR8 Admin recovery rate KPI metrics")
    public record RecoveryRateResponse(
            @Schema(example = "33") long totalFoundItems,
            @Schema(example = "20") long totalHandovers,
            @Schema(example = "60.61") double recoveryRatePercentage
    ) {}
}
