package com.campus.lostandfound.claim.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class ClaimDtos {
    private ClaimDtos() {}

    public record SubmitClaimRequest(
            @NotBlank(message = "claimantUserId is required") String claimantUserId,
            String lostReportId,
            @NotBlank(message = "verificationAnswer is required (FR4)") @Size(min = 5, max = 500) String verificationAnswer
    ) {}

    public record ReviewClaimRequest(
            @NotBlank @Pattern(regexp = "APPROVED|REJECTED", message = "status must be APPROVED or REJECTED") String status,
            @NotBlank(message = "officerId is required") String officerId,
            @Size(max = 255) String reviewRemarks
    ) {}

    public record ClaimResponse(
            String claimId,
            String foundId,
            String lostId,
            String claimantUserId,
            String status,
            String reviewRemarks,
            Instant submittedAt
    ) {}

    public record RecordHandoverRequest(
            @NotBlank(message = "claimId is required") String claimId,
            @NotBlank(message = "officerUserId is required") String officerUserId,
            String recipientName,
            @NotBlank(message = "recipientGovIdNo is required") @Size(min = 4, max = 50) String recipientGovIdNo,
            String signatureHash,
            @NotBlank(message = "lockerReleased is required") String lockerReleased
    ) {}

    public record HandoverResponse(
            String handoverId,
            String claimId,
            String foundId,
            String officerUserId,
            String lockerReleased,
            Instant handoverTimestamp
    ) {}

    public record RecoveryMetricsResponse(
            long totalFoundItems,
            long totalClaims,
            long approvedClaims,
            long totalHandovers,
            double recoveryRatePercentage
    ) {}
}
